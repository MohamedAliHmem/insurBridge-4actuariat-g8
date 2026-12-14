
import aio_pika
from aio_pika import RobustConnection, RobustChannel

from app.core.config import settings


connection: RobustConnection | None = None
channel: RobustChannel | None = None


async def connect_to_rabbitmq():
    global connection, channel

    connection = await aio_pika.connect_robust(
        settings.RABBITMQ_URL
    )

    channel = await connection.channel()
    await channel.set_qos(prefetch_count=10)

    await channel.declare_queue(
        settings.RABBITMQ_INCOMING_QUEUE,
        durable=True
    )

    await channel.declare_queue(
        settings.RABBITMQ_OUTGOING_QUEUE,
        durable=True
    )

    print("RabbitMQ connected successfully!")


async def close_rabbitmq_connection():
    global connection, channel

    if channel and not channel.is_closed:
        await channel.close()

    if connection and not connection.is_closed:
        await connection.close()

    channel = None
    connection = None

    print("RabbitMQ disconnected.")


def get_channel():
    if channel is None or channel.is_closed:
        raise RuntimeError("RabbitMQ channel is not available")

    return channel
