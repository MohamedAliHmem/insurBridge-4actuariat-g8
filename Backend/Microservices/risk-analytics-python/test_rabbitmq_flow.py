
import asyncio
import json
from datetime import datetime, timedelta, timezone

import aio_pika

from app.core.config import settings


async def main():
    connection = await aio_pika.connect_robust(
        settings.RABBITMQ_URL
    )

    try:
        channel = await connection.channel()

        incoming_queue = await channel.get_queue(
            settings.RABBITMQ_INCOMING_QUEUE
        )

        outgoing_queue = await channel.get_queue(
            settings.RABBITMQ_OUTGOING_QUEUE
        )

        now = datetime.now(timezone.utc)
        event_id = "evt-rabbit-test-001"

        claim_event = {
            "eventId": event_id,
            "occurredAt": now.isoformat(),
            "claimId": 9901,
            "customerId": 25,
            "policyId": 310,
            "declarationDate": now.isoformat(),
            "incidentDate": (now - timedelta(days=2)).date().isoformat(),
            "incidentCity": "Tunis",
            "description": "Vehicle accident test",
            "estimatedAmount": 2500,
            "currency": "TND"
        }

        message = aio_pika.Message(
            body=json.dumps(claim_event).encode(),
            content_type="application/json",
            message_id=event_id
        )

        await channel.default_exchange.publish(
            message,
            routing_key=settings.RABBITMQ_INCOMING_QUEUE
        )

        print("Published test ClaimSubmitted event.")
        print("Waiting for RiskAssessmentCompleted...")

        # Wait up to 20 seconds for MS5 to publish the result.
        deadline = asyncio.get_running_loop().time() + 20

        while asyncio.get_running_loop().time() < deadline:
            result = await outgoing_queue.get(
                no_ack=False,
                fail=False
            )

            if result is None:
                await asyncio.sleep(0.5)
                continue

            payload = json.loads(result.body.decode())

            if payload.get("eventId") == event_id:
                await result.ack()

                print("\nSUCCESS: Received RiskAssessmentCompleted!")
                print(json.dumps(payload, indent=4))
                return

            # Preserve messages belonging to other events.
            await result.nack(requeue=True)
            await asyncio.sleep(0.5)

        print("TIMEOUT: No matching risk assessment received.")

    finally:
        await connection.close()


if __name__ == "__main__":
    asyncio.run(main())
