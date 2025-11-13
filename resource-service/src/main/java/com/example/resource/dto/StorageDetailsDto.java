package com.example.resource.dto;

/**
 * @author jabkevich
 */
public record StorageDetailsDto(
        Long id,
        String storageType,
        String bucket,
        String path
) {}
