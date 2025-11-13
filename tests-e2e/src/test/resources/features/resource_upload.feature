Feature: Загрузка ресурса (негативные сценарии)
  Как клиент API
  Я хочу получать понятные ошибки при неверных запросах
  Чтобы система валидации на уровне API была корректной

  Background:
    Given all services are healthy

  Scenario: Невалидный Content-Type при загрузке
    When I upload invalid content-type to resource-service
    Then resource-service returns 400 Bad Request


  Scenario: Повторная загрузка того же файла
    When I upload a valid MP3 file via resource-service
    And I upload the same valid MP3 file via resource-service again
    Then resource-service duplicate policy is applied
