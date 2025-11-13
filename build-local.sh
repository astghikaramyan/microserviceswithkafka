#!/bin/bash

# Скрипт для быстрой локальной сборки всех сервисов
# После сборки используйте: docker-compose -f docker-compose.local.yaml up

set -e

echo "🚀 Начинаем локальную сборку всех сервисов..."
echo ""

GREEN='\033[0;32m'
BLUE='\033[0;34m'
RED='\033[0;31m'
NC='\033[0m' # No Color

build_service() {
    local service_name=$1
    echo -e "${BLUE}📦 Собираем ${service_name}...${NC}"
    cd "${service_name}"
    
    if mvn clean package -DskipTests -q; then
        echo -e "${GREEN}✅ ${service_name} собран успешно${NC}"
    else
        echo -e "${RED}❌ Ошибка при сборке ${service_name}${NC}"
        exit 1
    fi
    
    cd ..
    echo ""
}

start_time=$(date +%s)

build_service "eureka-server"
build_service "api-gateway"
build_service "song-service"
build_service "storage-service"
build_service "resource-service"
build_service "resource-processor"

end_time=$(date +%s)
duration=$((end_time - start_time))

echo -e "${GREEN}🎉 Все сервисы собраны успешно за ${duration} секунд!${NC}"
echo ""
echo "⚠️  ВАЖНО: Для Docker сборки используйте ./start-local.sh"
echo "   (он автоматически обрабатывает .dockerignore)"
echo ""
echo "Или вручную:"
echo -e "${BLUE}  # Временно отключить .dockerignore"
echo -e "  for s in */; do [ -f \$s.dockerignore ] && mv \$s.dockerignore \$s.dockerignore.backup; done"
echo -e "  # Собрать образы"
echo -e "  docker-compose -f docker-compose.local.yaml up --build -d"
echo -e "  # Восстановить .dockerignore"
echo -e "  for s in */; do [ -f \$s.dockerignore.backup ] && mv \$s.dockerignore.backup \$s.dockerignore; done${NC}"

