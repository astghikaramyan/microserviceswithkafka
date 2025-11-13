package com.example.resource.service;

import com.amazonaws.SdkClientException;
import com.amazonaws.services.s3.model.AmazonS3Exception;
import com.example.resource.entity.ResourceEntity;
import com.example.resource.entity.StorageType;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;

import java.util.List;

/**
 * @author jabkevich
 */
public interface S3ClientWrapper {
    String uploadFile(byte[]  file, StorageType storageType);

    @Retryable(
            retryFor = {SdkClientException.class, AmazonS3Exception.class},
            maxAttempts = 3,
            backoff = @Backoff(delay = 500, multiplier = 2)
    )
    byte[] downloadFile(String key, StorageType storageType);


    void deleteFiles(List<ResourceEntity> keys);


    String getUrl(String key, StorageType storageType);

    String moveFile(String sourceKey, String sourceBucket, String targetKey, String targetBucket);
}
