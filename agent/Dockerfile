# ======================================================================
# Jenkins Agent image - CSC418 Assignment 3 (SP23-BCS-007)
# Based on the official inbound agent; adds Python + project deps and git
# so the pipeline can check out the repo and run pytest on the agent.
# ======================================================================
FROM jenkins/inbound-agent:latest-jdk21

USER root

RUN apt-get update \
 && apt-get install -y --no-install-recommends \
        python3 python3-venv python3-pip git ca-certificates \
 && rm -rf /var/lib/apt/lists/*

COPY requirements.txt /tmp/requirements.txt
RUN python3 -m venv /opt/venv \
 && /opt/venv/bin/pip install --no-cache-dir -r /tmp/requirements.txt \
 && chown -R jenkins:jenkins /opt/venv \
 && rm /tmp/requirements.txt

ENV PATH="/opt/venv/bin:${PATH}"

USER jenkins
