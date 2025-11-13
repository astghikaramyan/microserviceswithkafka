package com.example.resourceprocessor.service.impl;

import com.example.resourceprocessor.service.ResourceClientService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

/**
 * @author jabkevich
 */
@Service
public class ResourceClientServiceImpl implements ResourceClientService {
    
    private final RestTemplate rest;
    private final String resourceServiceUrl;

    private final Logger log = LoggerFactory.getLogger(ResourceClientServiceImpl.class);
    
    
    private final String RESOURCE_ID = "resources/%s";
    

    public ResourceClientServiceImpl(
            RestTemplate template,
            @Value("${eureka-server.resource-url}") String resourceServiceUrl
    ) {
        this.rest    = template;
        this.resourceServiceUrl = resourceServiceUrl;
    }


    @Retryable(
            retryFor = {
                    IllegalArgumentException.class,
                    RestClientException.class,
                    RuntimeException.class
            },
            maxAttempts = 6,
            backoff = @Backoff(delay = 1000, multiplier = 2) // 1s, 2s, 4s, 8s, 16s, 32s
    )
    @Override
    public byte[] downloadFile(Long id) {
        String url = resourceServiceUrl + "/" + String.format(RESOURCE_ID, id);

        log.info("Downloading file from Resource Service: {} with ID={}", url, id);
        try {
            return rest.getForObject(url, byte[].class, id);
        } catch (Exception ex) {
            log.error("Error downloading file with ID={}", id, ex);
            throw new RuntimeException("Failed to download file from Resource Service", ex);
        }
    }

    @Retryable(
            retryFor = {
                    IllegalArgumentException.class,
                    RestClientException.class,
                    RuntimeException.class
            },
            maxAttempts = 6,
            backoff = @Backoff(delay = 1000, multiplier = 2) // 1s, 2s, 4s, 8s, 16s, 32s
    )
    @Override
    public void notifyProcessedResource(Long id){
        String url = resourceServiceUrl + "/" + String.format(RESOURCE_ID, id) + "/set-permanent";
        try {
            rest.put(url, Void.class);
        } catch (Exception ex) {
            log.error("Error notifying resource service: {} with ID={}", url, id, ex);
            throw ex;
        }
    }
}
