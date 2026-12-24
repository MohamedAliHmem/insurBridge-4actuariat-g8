
import asyncio

from app.messaging.rabbitmq import (
    connect_to_rabbitmq,
    close_rabbitmq_connection
)


async def main():
    try:
        await connect_to_rabbitmq()
        print("RabbitMQ connection test PASSED")
    finally:
        await close_rabbitmq_connection()


if __name__ == "__main__":
    asyncio.run(main())
