#!/bin/bash
set -euo pipefail

CONTAINER_NAME=mpk-lodz-db
DB_NAME=mpk_lodz
DB_USER=mpk_lodz_user
DB_PASS=2137
DB_PORT=5432
IMAGE_NAME=postgres:17-alpine
READY_TIMEOUT=30

if ! docker info >/dev/null 2>&1; then
  echo "Docker daemon is not running. Please start Docker and try again."
  exit 1
fi

wait_for_ready() {
  local elapsed=0
  echo "Waiting for database to be ready..."
  until docker exec "$CONTAINER_NAME" pg_isready -U "$DB_USER" >/dev/null 2>&1; do
    if [ "$elapsed" -ge "$READY_TIMEOUT" ]; then
      echo -e "\nTimed out waiting for database after ${READY_TIMEOUT}s."
      exit 1
    fi
    echo -n "."
    sleep 2
    elapsed=$((elapsed + 2))
  done
  echo -e "\nDatabase is ready."
}

if [ "$(docker ps -aq -f name=^/${CONTAINER_NAME}$)" ]; then
  echo "$CONTAINER_NAME container already exists."

  if [ ! "$(docker ps -q -f name=^/${CONTAINER_NAME}$)" ]; then
    echo "Starting stopped container $CONTAINER_NAME..."
    docker start "$CONTAINER_NAME"
  else
    echo "Container $CONTAINER_NAME is already running."
  fi
else
  echo "Creating and starting new container $CONTAINER_NAME..."
  docker run --name "$CONTAINER_NAME" \
    -e POSTGRES_DB="$DB_NAME" \
    -e POSTGRES_USER="$DB_USER" \
    -e POSTGRES_PASSWORD="$DB_PASS" \
    -p "$DB_PORT":5432 \
    -d "$IMAGE_NAME"
fi

wait_for_ready
echo "Script finished. Container is running in the background."
