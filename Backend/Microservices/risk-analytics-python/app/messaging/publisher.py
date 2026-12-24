
import aio_pika
from aio_pika import DeliveryMode, Message

from app.core.config import settings
from app.messaging.rabbitmq import get_channel
from app.models.risk_assessment import RiskAssessmentCompleted


async def publish_risk_assessment(
        event: RiskAssessmentCompleted
) -> None:
    channel = get_channel()

    message = Message(
        body=event.model_dump_json().encode("utf-8"),
        content_type="application/json",
        delivery_mode=DeliveryMode.PERSISTENT,
        message_id=event.eventId
    )

    await channel.default_exchange.publish(
        message,
        routing_key=settings.RABBITMQ_OUTGOING_QUEUE
    )

    print(
        f"Published RiskAssessmentCompleted: "
        f"{event.assessmentId}"
    )
