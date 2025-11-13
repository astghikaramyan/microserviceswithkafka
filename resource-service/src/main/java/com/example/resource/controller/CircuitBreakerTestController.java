package com.example.resource.controller;

import com.example.resource.entity.StorageType;
import com.example.resource.service.impl.StorageService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * @author jabkevich
 */
@RestController
@RequestMapping("/test/circuit-breaker")
public class CircuitBreakerTestController {

    private final StorageService storageService;

    public CircuitBreakerTestController(StorageService storageService) {
        this.storageService = storageService;
    }

    @PostMapping("/storage/staging")
    public ResponseEntity<Long> testStoreStaging() {
        StorageService.StorageDto stagingDto = StorageService.StorageDto.builder()
                .storageType(StorageType.STAGING)
                .bucketName(StorageType.STAGING.getBucketName())
                .path("/test/staging/")
                .build();
        
        Long storageId = storageService.store(stagingDto);
        return ResponseEntity.ok(storageId);
    }

    @PostMapping("/storage/permanent")
    public ResponseEntity<Long> testStorePermanent() {
        StorageService.StorageDto permanentDto = StorageService.StorageDto.builder()
                .storageType(StorageType.PERMANENT)
                .bucketName(StorageType.PERMANENT.getBucketName())
                .path("/test/permanent/")
                .build();
        
        Long storageId = storageService.store(permanentDto);
        return ResponseEntity.ok(storageId);
    }

    @PutMapping("/storage/{id}/update")
    public ResponseEntity<String> testUpdateStorage(@PathVariable Long id) {
        try {
            storageService.updateStorageTypeById(id, 
                new com.example.resource.dto.UpdateStorageDto(StorageType.PERMANENT, "/updated/path/"));
            return ResponseEntity.ok("Update successful");
        } catch (Exception e) {
            return ResponseEntity.ok("Update failed (fallback used): " + e.getMessage());
        }
    }
}
