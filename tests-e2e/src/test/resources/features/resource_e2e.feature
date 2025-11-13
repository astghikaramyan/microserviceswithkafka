Feature: Resource ingestion and processing
  As a client uploading media
  I want the system to accept an MP3 and publish a processed song
  So that I can later retrieve song metadata from song-service

  Background:
    Given all services are healthy

  Scenario: Upload valid MP3 -> resource-service stores it -> processor handles -> song-service exposes metadata
    When I upload a valid MP3 file via resource-service
    Then resource-service returns 201 Created
    And I can GET the song metadata by id from song-service
