#!/usr/bin/env bash
set -euo pipefail

OLD_DIRS=(
  /opt/container-stacks/city-partner-platform
  /opt/container-stacks/hermes-agent
  /home/ubuntu/redeploy-backups
)

OLD_CONTAINERS=(
  cp-nginx
  cp-frontend
  cp-backend
  cp-mysql
  cp-redis
  cp-rabbitmq
  cp-minio
  portainer
  hermes-agent
)

OLD_NETWORKS=(
  city-partner_default
  hermes-agent_default
)

OLD_VOLUMES=(
  city-partner_mysql
  city-partner_redis
  city-partner_minio
  city-partner_rabbitmq
)

for container in "${OLD_CONTAINERS[@]}"; do
  if docker ps -a --format '{{.Names}}' | grep -Fxq "$container"; then
    docker rm -f "$container"
  fi
done

for network in "${OLD_NETWORKS[@]}"; do
  if docker network ls --format '{{.Name}}' | grep -Fxq "$network"; then
    docker network rm "$network"
  fi
done

for dir in "${OLD_DIRS[@]}"; do
  if [[ -e "$dir" ]]; then
    rm -rf "$dir"
  fi
done

for volume in "${OLD_VOLUMES[@]}"; do
  if docker volume ls --format '{{.Name}}' | grep -Fxq "$volume"; then
    docker volume rm "$volume"
  fi
done

printf 'Old city-partner cleanup completed\n'
