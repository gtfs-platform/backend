#!/bin/bash
set -euo pipefail

CONTAINER_NAME=gtfs-api-db

if ! docker info >/dev/null 2>&1; then
  echo "Docker daemon is not running."
  exit 1
fi

if docker ps --format '{{.Names}}' | grep -q "^${CONTAINER_NAME}$"; then
  echo "Stopping container $CONTAINER_NAME..."
  docker stop "$CONTAINER_NAME"
  echo "Container stopped."
else
  echo "Container $CONTAINER_NAME is not running."
fi
