FROM python:3.12.12-slim-bookworm@sha256:593bd06efe90efa80dc4eee3948be7c0fde4134606dd40d8dd8dbcade98e669c
COPY requirements.txt /opt/tradinglab/requirements.txt
RUN pip install --no-cache-dir -r /opt/tradinglab/requirements.txt \
    && useradd --uid 10001 --no-create-home moto
USER 10001
EXPOSE 5000
ENTRYPOINT ["moto_server","-H","0.0.0.0","-p","5000"]
