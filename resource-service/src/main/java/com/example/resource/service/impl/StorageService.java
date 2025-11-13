package com.example.resource.service.impl;

import com.example.resource.dto.UpdateStorageDto;
import com.example.resource.entity.StorageType;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

/**
 * @author jabkevich
 */

@Service
public class StorageService {

    private static final String CIRCUIT_BREAKER_NAME = "storageService";
    
    private final Logger log = LoggerFactory.getLogger(StorageService.class);

    private final RestTemplate restTemplate;
    private  final String storageUrl;

    private final String ID = "/%s";
    private final String STORAGE_TYPE = "/storage-type";

    public StorageService(
            RestTemplate template,
            @Value("${eureka.storage_service_url}") String resourceServiceUrl
    ) {
        this.restTemplate = template;
        this.storageUrl = resourceServiceUrl;
    }

    @CircuitBreaker(name = CIRCUIT_BREAKER_NAME, fallbackMethod = "storeFallback")
    @Retry(name = CIRCUIT_BREAKER_NAME)
    public Long store(StorageDto  storageDto) {
        log.info("trying store storageDto {}", storageDto);
        return restTemplate.postForObject(storageUrl, storageDto, Long.class);
    }

    @CircuitBreaker(name = CIRCUIT_BREAKER_NAME, fallbackMethod = "updateStorageTypeByIdFallback")
    @Retry(name = CIRCUIT_BREAKER_NAME)
    public void updateStorageTypeById(Long id, UpdateStorageDto storageDto) {
        String url = String.format(storageUrl + ID + STORAGE_TYPE,id);
        restTemplate.put(url, storageDto);
    }

    public Long storeFallback(StorageDto storageDto, Exception ex) {
        log.warn("Storage Service is unavailable, using fallback for store operation. Error: {}", ex.getMessage());

        if (storageDto.getStorageType() == StorageType.STAGING) {
            return 999L;
        } else {
            return 998L;
        }
    }

    public void updateStorageTypeByIdFallback(Long id, UpdateStorageDto storageDto, Exception ex) {
        log.warn("Storage Service is unavailable, using fallback for update operation. ID: {}, Error: {}", 
                id, ex.getMessage());
    }

    @Getter
    @Setter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class StorageDto {
        private Long id;

        private StorageType storageType;

        private String bucketName;

        private String path;

    }
}
