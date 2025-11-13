Feature: Управление песнями через API song-service
  Как клиент API
  Я хочу получать корректные ответы при запросах к песням
  Чтобы поведение API было предсказуемым

  Background:
    Given all services are healthy

  Scenario: Получение несуществующей песни возвращает 404
    When I GET song by non-existing id from song-service
    Then song-service returns 404 Not Found

  Scenario: Удаление существующей песни и последующая проверка 404
    When I upload a valid MP3 file via resource-service
    And I can GET the song metadata by id from song-service
    And I delete that song by id via song-service
    Then song-service returns 200 OK
    And I GET same song id again from song-service
    Then song-service returns 404 Not Found
