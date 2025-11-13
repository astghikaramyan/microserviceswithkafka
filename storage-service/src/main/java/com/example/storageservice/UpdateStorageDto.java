package com.example.storageservice;

import lombok.Getter;

/**
 * @author jabkevich
 */


public record UpdateStorageDto (
        StorageType storageType,
        String path
){}
