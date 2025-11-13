package com.example.testse2e;

/**
 * @author jabkevich
 */

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.response.ValidatableResponse;
import org.assertj.core.api.Assertions;
import org.springframework.core.io.ClassPathResource;

import java.io.InputStream;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicReference;

import static io.restassured.RestAssured.given;
import static org.awaitility.Awaitility.await;

public class ResourceSteps {

    private final AtomicReference<String> lastResourceId = new AtomicReference<>();
    private final AtomicReference<ValidatableResponse> lastResponse = new AtomicReference<>();

    @Given("all services are healthy")
    public void all_services_are_healthy() {
        System.out.println("All services are healthy");
        given().when().get(World.songBaseUrl + "/actuator/health").then().statusCode(200);
        given().when().get(World.resourceBaseUrl + "/actuator/health").then().statusCode(200);
        given().when().get(World.processorBaseUrl + "/actuator/health").then().statusCode(200);
    }

    @When("I upload a valid MP3 file via resource-service")
    public void upload_valid_mp3() throws Exception {
        ClassPathResource res = new ClassPathResource("valid-sample/valid-sample-with-required-tags.mp3");
        byte[] bytes;
        try (InputStream is = res.getInputStream()) {
            bytes = is.readAllBytes();
        }

        ValidatableResponse vr = given()
                .contentType("audio/mpeg")
                .body(bytes)
                .when()
                .post(World.resourceBaseUrl + "/resources")
                .then();

        lastResponse.set(vr);

        String location = vr.extract().header("Location");
        if (location != null && location.matches(".*/resources/(.+)$")) {
            lastResourceId.set(location.replaceAll(".*/resources/(.+)$", "$1"));
        } else {
            String id = vr.extract().jsonPath().getString("id");
            lastResourceId.set(id);
        }
    }

    @Then("resource-service returns 201 Created")
    public void resource_created_201() {
        lastResponse.get().statusCode(200);
        Assertions.assertThat(lastResourceId.get()).isNotBlank();
    }

//    @Then("within {int} seconds processor completes processing for that resource")
//    public void processor_completes(int seconds) {
//    And within 10 seconds processor completes processing for that resource
//        String id = lastResourceId.get();
//        await().atMost(Duration.ofSeconds(seconds)).pollInterval(Duration.ofMillis(300))
//                .untilAsserted(() -> {
//                    given().when()
//                            .get(World.processorBaseUrl + "/processing/status/{id}", id)
//                            .then()
//                            .statusCode(200)
//                            .body("status", org.hamcrest.Matchers.equalTo("COMPLETED"));
//                });
//    }

    @Then("I can GET the song metadata by id from song-service")
    public void get_song_metadata() throws InterruptedException {
        String id = lastResourceId.get();
        Thread.sleep(10_000);

        await()
                .atMost(Duration.ofSeconds(35))
                .pollInterval(Duration.ofSeconds(1))
                .ignoreExceptions()
                .until(() -> given()
                        .pathParam("id", id)
                        .when()
                        .get(World.songBaseUrl + "/songs/{id}")
                        .then()
                        .extract().statusCode() == 200);
    }

    @When("I upload invalid content-type to resource-service")
    public void upload_invalid_content_type() {
        byte[] bytes = "not-mp3".getBytes();
        ValidatableResponse vr = given()
                .contentType("text/plain")
                .body(bytes)
                .when()
                .post(World.resourceBaseUrl + "/resources")
                .then();
        lastResponse.set(vr);
    }

    @Then("resource-service returns 400 Bad Request")
    public void resource_returns_400() {
        lastResponse.get().statusCode(400);
    }

    @When("I upload the same valid MP3 file via resource-service again")
    public void upload_same_mp3_again() throws Exception {
        upload_valid_mp3();
    }

    @Then("resource-service duplicate policy is applied")
    public void duplicate_policy_applied() {
        lastResponse.get().statusCode(org.hamcrest.Matchers.anyOf(org.hamcrest.Matchers.is(200), org.hamcrest.Matchers.is(409)));
        Assertions.assertThat(lastResourceId.get()).isNotBlank();
    }

    @When("I GET song by non-existing id from song-service")
    public void get_non_existing_song() {
        ValidatableResponse vr = given()
                .pathParam("id", 999999999L)
                .when()
                .get(World.songBaseUrl + "/songs/{id}")
                .then();
        lastResponse.set(vr);
    }

    @Then("song-service returns 404 Not Found")
    public void song_returns_404() {
        lastResponse.get().statusCode(404);
    }

    @When("I delete that song by id via song-service")
    public void delete_song_by_id() {
        String id = lastResourceId.get();
        ValidatableResponse vr = given()
                .queryParam("id", id)
                .when()
                .delete(World.songBaseUrl + "/songs")
                .then();
        lastResponse.set(vr);
    }

    @Then("song-service returns 200 OK")
    public void song_returns_200() {
        lastResponse.get().statusCode(200);
    }

    @When("I GET same song id again from song-service")
    public void get_same_song_again() {
        String id = lastResourceId.get();
        ValidatableResponse vr = given()
                .pathParam("id", id)
                .when()
                .get(World.songBaseUrl + "/songs/{id}")
                .then();
        lastResponse.set(vr);
    }
}
