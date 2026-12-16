"""Exercise disposable S3 behavior using a loopback Moto server."""
import hashlib
import secrets
import boto3
from botocore.config import Config

def roundtrip(port=5000):
    if type(port) is not int or not 1 <= port <= 65535:
        raise ValueError("supply a loopback port number")
    s3 = boto3.client(
        "s3", endpoint_url=f"http://127.0.0.1:{port}", region_name="us-east-1",
        aws_access_key_id="synthetic-moto", aws_secret_access_key="synthetic-moto",
        config=Config(connect_timeout=2, read_timeout=4, retries={"max_attempts": 0}, proxies={}),
    )
    bucket = "tradinglab-moto-" + secrets.token_hex(8)
    key = "verified/sample.txt"
    synthetic = b"EUR/USD,110025,100\n"
    s3.create_bucket(Bucket=bucket)
    try:
        s3.put_object(Bucket=bucket, Key=key, Body=synthetic)
        with s3.get_object(Bucket=bucket, Key=key)["Body"] as response:
            received = response.read()
        if received != synthetic:
            raise RuntimeError("byte mismatch")
        return hashlib.sha256(received).hexdigest()
    finally:
        s3.delete_object(Bucket=bucket, Key=key)
        s3.delete_bucket(Bucket=bucket)

if __name__ == "__main__":
    print("Moto S3 verified SHA-256", roundtrip())
