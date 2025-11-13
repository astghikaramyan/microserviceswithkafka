#!/bin/bash

# Полный цикл: сборка + запуск для локальной разработки
# Этот скрипт делает всё за вас

set -e

echo "🚀 Полный цикл локальной разработки"
echo ""

# Цвета для вывода
GREEN='\033[0;32m'
BLUE='\033[0;34m'
YELLOW='\033[1;33m'
NC='\033[0m'

# Шаг 1: Сборка
echo -e "${BLUE}📦 Шаг 1: Сборка всех сервисов${NC}"
./build-local-fast.sh

echo ""
echo -e "${BLUE}🔧 Шаг 2: Подготовка Docker context (временно отключаем .dockerignore для target/)${NC}"

# Временно переименовываем .dockerignore файлы для локальной сборки
services=("song-service" "resource-service" "resource-processor" "storage-service" "api-gateway" "eureka-server")
for service in "${services[@]}"; do
    if [ -f "$service/.dockerignore" ]; then
        mv "$service/.dockerignore" "$service/.dockerignore.backup"
    fi
done

echo ""
echo -e "${BLUE}🐳 Шаг 3: Запуск Docker Compose${NC}"
echo ""

# Шаг 2: Запуск Docker Compose
docker-compose -f docker-compose.local.yaml up --build -d

# Восстанавливаем .dockerignore файлы
echo ""
echo -e "${BLUE}🔄 Шаг 4: Восстановление .dockerignore файлов${NC}"
for service in "${services[@]}"; do
    if [ -f "$service/.dockerignore.backup" ]; then
        mv "$service/.dockerignore.backup" "$service/.dockerignore"
    fi
done

echo ""
echo -e "${GREEN}✅ Все сервисы запущены!${NC}"
echo ""
echo "Полезные команды:"
echo -e "${BLUE}  docker-compose -f docker-compose.local.yaml logs -f${NC}          # Смотреть логи"
echo -e "${BLUE}  docker-compose -f docker-compose.local.yaml ps${NC}                # Статус сервисов"
echo -e "${BLUE}  docker-compose -f docker-compose.local.yaml down${NC}              # Остановить все"
echo -e "${BLUE}  docker-compose -f docker-compose.local.yaml restart <service>${NC} # Перезапустить один сервис"

