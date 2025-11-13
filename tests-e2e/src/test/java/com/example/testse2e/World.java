package com.example.testse2e;

import org.testcontainers.containers.ComposeContainer;

/**
 * @author jabkevich
 */
public class World {
    public static String songBaseUrl;
    public static String resourceBaseUrl;
    public static String processorBaseUrl;

    static void initFrom(ComposeContainer compose) {
        songBaseUrl = "http://" + compose.getServiceHost("song-service", 8010) + ":" + compose.getServicePort("song-service", 8010);
        resourceBaseUrl = "http://" + compose.getServiceHost("resource-service", 8009) + ":" + compose.getServicePort("resource-service", 8009);
        processorBaseUrl = "http://" + compose.getServiceHost("resource-processor-service", 8008) + ":" + compose.getServicePort("resource-processor-service", 8008);
    }
}
