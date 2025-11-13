package com.example.testse2e;

/**
 * @author jabkevich
 */
import io.cucumber.java.AfterAll;
import io.cucumber.java.BeforeAll;
import org.testcontainers.containers.ComposeContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import io.restassured.path.json.JsonPath;

import java.io.File;
import java.time.Duration;
import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.equalTo;


public class E2EEnvironment {

    private static final boolean USE_LOCAL_DOCKERFILES = Boolean.getBoolean("E2E_USE_LOCAL");
    private static final String DOCKER_COMPOSE_E2E_FILE_PATH = USE_LOCAL_DOCKERFILES
            ? "src/test/resources/e2e/compose-e2e-test.local.yaml"
            : "src/test/resources/e2e/compose-e2e-test.yaml";

    public static ComposeContainer compose =
            new ComposeContainer(new File(DOCKER_COMPOSE_E2E_FILE_PATH))
                    .withLocalCompose(true)
                    .withRemoveImages(ComposeContainer.RemoveImages.ALL)
                    .withExposedService("resource-processor-service", 8008, Wait.forListeningPort())
                    .withExposedService("resource-service", 8009, Wait.forListeningPort())
                    .withExposedService("song-service", 8010, Wait.forListeningPort())
                    .withExposedService("eureka-server", 8761, Wait.forListeningPort())
            ;

    @BeforeAll
    public static void beforeAll() {
        compose.start();
        World.initFrom(compose);

    }

    @AfterAll
    public static void afterAll() {
        compose.stop();
    }
}