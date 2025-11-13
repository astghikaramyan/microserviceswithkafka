# Prometheus Configuration

Две конфигурации Prometheus для разных сценариев развертывания.

## Архитектура мониторинга

```
Prometheus → API Gateway → [Resource Service, Song Service, Resource Processor, Storage Service]
           ↓
           Eureka Server (прямой доступ - discovery сервис)
```

**Принцип:** 
- **Микросервисы** - метрики собираются через API Gateway
- **Eureka Server** - прямой доступ (discovery сервис, не микросервис)
- **API Gateway** - собственные метрики + проксирование к микросервисам

**Преимущества:**
- ✅ Единая точка входа для микросервисов
- ✅ Централизованное управление доступом
- ✅ Логирование всех запросов к метрикам
- ✅ Избежание циклических зависимостей

## Файлы конфигурации

### `prometheus-local.yml`
**Для локального запуска приложений (по умолчанию)**
- Prometheus и Grafana в Docker
- Микросервисы локально на хосте
- Использует `host.docker.internal:8080`

### `prometheus-docker.yml`
**Для запуска всех сервисов в Docker**
- Все сервисы в Docker
- Использует `api-gateway:8080`

## Переключение конфигурации

В файле `docker-compose.infrastructure.yaml` измените строку:

### Для локального запуска (по умолчанию):
```yaml
- ./prometheus/prometheus-local.yml:/etc/prometheus/prometheus.yml:ro
```

### Для Docker запуска:
```yaml
- ./prometheus/prometheus-docker.yml:/etc/prometheus/prometheus.yml:ro
```

## Запуск

```bash
docker-compose -f docker-compose.infrastructure.yaml up -d
```

## Порты сервисов

| Сервис | Порт | Описание |
|--------|------|----------|
| api-gateway | 8080 | API Gateway |
| resource-service | 8009 | Resource Service |
| song-service | 8010 | Song Service |
| resource-processor | 8008 | Resource Processor |
| storage-service | 8007 | Storage Service |
| eureka-server | 8761 | Eureka Server |

## Проверка работы

После запуска Prometheus доступен по адресу: http://localhost:9090

В разделе "Status" → "Targets" вы можете проверить, что все сервисы доступны для сбора метрик.

Grafana доступен по адресу: http://localhost:3000 (admin/admin)

**Примечание:** Дашборды для визуализации метрик будут созданы в рамках второго пункта Sub-task 2.
