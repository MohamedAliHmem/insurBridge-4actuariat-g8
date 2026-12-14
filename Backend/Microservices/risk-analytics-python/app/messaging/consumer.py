
import json

from aio_pika import IncomingMessage
from pydantic import ValidationError

from app.core.config import settings
from app.messaging.rabbitmq import get_channel
from app.messaging.publisher import publish_risk_assessment
from app.models.claim_event import ClaimSubmitted
from app.services.assessment_service import (
    create_assessment,
    build_assessment_event
)


async def process_claim_message(message: IncomingMessage):
    try:
        payload = json.loads(message.body.decode("utf-8"))
        claim = ClaimSubmitted.model_validate(payload)

    except (json.JSONDecodeError, UnicodeDecodeError, ValidationError) as exc:
        print(f"Invalid ClaimSubmitted event: {exc}")
        await message.reject(requeue=False)
        return

    try:
        print(f"Received ClaimSubmitted: {claim.claimId}")

        assessment, inserted = create_assessment(claim)

        print(
            f"Assessment processed: {assessment.assessmentId}, "
            f"inserted={inserted}"
        )

        completed_event = build_assessment_event(claim, assessment)

        await publish_risk_assessment(completed_event)

        await message.ack()

    except Exception as exc:
        print(f"Error processing claim event: {exc}")
        await message.nack(requeue=True)


async def start_claim_consumer():
    channel = get_channel()

    queue = await channel.get_queue(
        settings.RABBITMQ_INCOMING_QUEUE
    )

    await queue.consume(process_claim_message)

    print(
        f"Listening for messages on "
        f"'{settings.RABBITMQ_INCOMING_QUEUE}'"
    )
