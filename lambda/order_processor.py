import json

def lambda_handler(event, context):
    for record in event["Records"]:
        body = json.loads(record["body"])
        print("Orden recibida:", body)
    return {"statusCode": 200}
