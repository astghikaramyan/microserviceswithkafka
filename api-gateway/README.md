# API Gateway

API Gateway служит единой точкой входа для всех внешних запросов к микросервисам в системе.

## Функциональность

- **Маршрутизация**: Перенаправление запросов к соответствующим микросервисам
- **Service Discovery**: Автоматическое обнаружение сервисов через Eureka
- **Load Balancing**: Балансировка нагрузки между экземплярами сервисов
- **Rate Limiting**: Ограничение количества запросов от клиентов
- **Error Handling**: Централизованная обработка ошибок
- **Logging**: Детальное логирование всех запросов и ответов

## Маршруты

| Путь | Назначение | Сервис |
|------|------------|--------|
| `/api/resources/**` | Управление ресурсами | resource-service |
| `/api/songs/**` | Управление песнями | song-service |
| `/api/processor/**` | Обработка ресурсов | resource-processor-service |
| `/eureka/**` | Eureka Dashboard | eureka-server |

## Конфигурация

### Переменные окружения

```bash
# Порт API Gateway
GATEWAY_PORT=8080

# URL Eureka Server
EUREKA_SERVER_URL=http://localhost:8761/eureka
```

### Rate Limiting

- **Replenish Rate**: 10 запросов в секунду
- **Burst Capacity**: 20 запросов
- **Key Resolver**: По IP адресу клиента

## Запуск

### Локально

```bash
cd api-gateway
./mvnw spring-boot:run
```

### В Docker

```bash
docker-compose up api-gateway
```

## Мониторинг

- **Health Check**: `GET /actuator/health`
- **Gateway Routes**: `GET /actuator/gateway/routes`
- **Gateway Filters**: `GET /actuator/gateway/filters`

## Примеры использования

### Получение списка ресурсов
```bash
curl http://localhost:8080/api/resources
```

### Получение списка песен
```bash
curl http://localhost:8080/api/songs
```

### Загрузка ресурса
```bash
curl -X POST http://localhost:8080/api/resources \
  -F "file=@example.mp3"
```

## Обработка ошибок

API Gateway возвращает структурированные ошибки в формате JSON:

```json
{
  "timestamp": "2024-01-15T10:30:00",
  "status": 503,
  "error": "Service Unavailable",
  "message": "Service unavailable - unable to connect to the service",
  "path": "API Gateway"
}
```

## Логирование

Все запросы логируются с информацией о:
- Методе и URL
- Заголовках
- Времени выполнения
- Статусе ответа
