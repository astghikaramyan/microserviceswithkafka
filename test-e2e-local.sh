#!/bin/bash

# Скрипт для быстрого запуска E2E тестов с локальными Dockerfile
# Автоматически собирает проекты и запускает тесты

set -e

echo "🚀 Запуск E2E тестов в быстром режиме"
echo ""

# Цвета для вывода
GREEN='\033[0;32m'
BLUE='\033[0;34m'
YELLOW='\033[1;33m'
NC='\033[0m'

# Шаг 1: Сборка всех сервисов
echo -e "${BLUE}📦 Шаг 1: Сборка всех сервисов${NC}"
./build-local-fast.sh

echo ""
echo -e "${BLUE}🔧 Шаг 2: Подготовка Docker context (временно отключаем .dockerignore)${NC}"

# Временно переименовываем .dockerignore файлы
services=("song-service" "resource-service" "resource-processor" "storage-service" "api-gateway" "eureka-server")
for service in "${services[@]}"; do
    if [ -f "$service/.dockerignore" ]; then
        mv "$service/.dockerignore" "$service/.dockerignore.backup"
    fi
done

echo ""
echo -e "${BLUE}🧪 Шаг 3: Запуск E2E тестов${NC}"
echo -e "${YELLOW}💡 Для сохранения контейнеров после тестов используйте: ./test-e2e-keep-containers.sh${NC}"
echo ""

# Шаг 2: Запуск тестов с флагом для использования локальных Dockerfile
cd tests-e2e
mvn clean test -DE2E_USE_LOCAL=true

# Восстанавливаем .dockerignore файлы
cd ..
echo ""
echo -e "${BLUE}🔄 Шаг 4: Восстановление .dockerignore файлов${NC}"
for service in "${services[@]}"; do
    if [ -f "$service/.dockerignore.backup" ]; then
        mv "$service/.dockerignore.backup" "$service/.dockerignore"
    fi
done

echo ""
echo -e "${GREEN}✅ E2E тесты завершены!${NC}"

