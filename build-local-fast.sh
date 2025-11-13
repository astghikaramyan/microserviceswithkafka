#!/bin/bash

# Использует параллельную сборку Maven
# После сборки используйте: docker-compose -f docker-compose.local.yaml up

set -e

echo "🚀 Начинаем ПАРАЛЛЕЛЬНУЮ локальную сборку всех сервисов..."
echo ""

GREEN='\033[0;32m'
BLUE='\033[0;34m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

start_time=$(date +%s)

services=(
    "eureka-server"
    "api-gateway"
    "song-service"
    "storage-service"
    "resource-service"
    "resource-processor"
)

echo -e "${YELLOW}⚡ Собираем все сервисы параллельно...${NC}"
echo ""

build_service_parallel() {
    local service_name=$1
    cd "${service_name}"
    
    if mvn clean package -DskipTests -T 1C -q > "../build-${service_name}.log" 2>&1; then
        echo -e "${GREEN}✅ ${service_name}${NC}"
        rm "../build-${service_name}.log"
        return 0
    else
        echo -e "${RED}❌ ${service_name} (см. build-${service_name}.log)${NC}"
        return 1
    fi
    
    cd ..
}

pids=()
failed=0

for service in "${services[@]}"; do
    build_service_parallel "$service" &
    pids+=($!)
done

for pid in "${pids[@]}"; do
    if ! wait "$pid"; then
        failed=1
    fi
done

end_time=$(date +%s)
duration=$((end_time - start_time))

echo ""
if [ $failed -eq 0 ]; then
    echo -e "${GREEN}🎉 Все сервисы собраны успешно за ${duration} секунд!${NC}"
    echo ""
    echo "Теперь вы можете запустить контейнеры:"
    echo -e "${BLUE}  docker-compose -f docker-compose.local.yaml up${NC}"
    echo ""
    echo "Или с пересборкой образов:"
    echo -e "${BLUE}  docker-compose -f docker-compose.local.yaml up --build${NC}"
else
    echo -e "${RED}❌ Некоторые сервисы не удалось собрать. Проверьте логи.${NC}"
    exit 1
fi

