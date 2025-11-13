package com.example.resource.entity;

/**
 * @author jabkevich
 */
public enum StorageType {
    STAGING("staging-bucket"),
    PERMANENT("permanent-bucket");

    private final String bucketName;

    StorageType(String bucketName) {
        this.bucketName = bucketName;
    }

    public String getBucketName() {
        return bucketName;
    }
}