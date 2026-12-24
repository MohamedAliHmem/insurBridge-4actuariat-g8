print("Risk Analytics MS5 - Python 3.12 is working!")


from app.database.mongodb import connect_to_mongodb, close_mongodb_connection

try:
    connect_to_mongodb()
finally:
    close_mongodb_connection()
