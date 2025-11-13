package com.example.resource.dto;

import com.example.resource.entity.StorageType;

/**
 * @author jabkevich
 */


public record UpdateStorageDto(
        StorageType storageType,
        String path
){}
