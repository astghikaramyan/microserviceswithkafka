package com.example.resource.service.impl;

/**
 * @author jabkevich
 */


import com.amazonaws.SdkClientException;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.model.*;
import com.example.resource.entity.ResourceEntity;
import com.example.resource.entity.StorageType;
import com.example.resource.exception.ApiException;
import com.example.resource.service.S3ClientWrapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;

@Component
public class S3ClientWrapperImpl implements S3ClientWrapper {

    Logger logger = LoggerFactory.getLogger(S3ClientWrapperImpl.class);
    private final AmazonS3 amazonS3;

    public S3ClientWrapperImpl(
            AmazonS3 amazonS3
    ) {
        this.amazonS3 = amazonS3;
    }

    public String uploadFile(byte[] fileData, StorageType storageType) {
        if (fileData == null || fileData.length == 0) {
            throw new ApiException("File is empty", HttpStatus.BAD_REQUEST);
        }
        String key = System.currentTimeMillis() + ".mp3";
        try (InputStream is = new ByteArrayInputStream(fileData)) {
            ObjectMetadata meta = new ObjectMetadata();
            meta.setContentType("audio/mpeg");
            meta.setContentLength(fileData.length);
            amazonS3.putObject(storageType.getBucketName(), key, is, meta);
            return key;
        } catch (AmazonS3Exception e) {
            logger.error(e.getMessage(), e);
            throw new ApiException("Failed to upload file to S3", HttpStatus.INTERNAL_SERVER_ERROR);
        } catch (IOException e) {
            logger.error(e.getMessage(), e);
            throw new ApiException("Failed to upload file to S3", HttpStatus.INTERNAL_SERVER_ERROR);
        } catch (SdkClientException e) {
            logger.error(e.getMessage(), e);
            throw new ApiException("Failed to upload file to S3", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @Override
    @Retryable(
            retryFor = {SdkClientException.class},
            maxAttempts = 2,
            backoff = @Backoff(delay = 500)
    )
    public void deleteFiles(List<ResourceEntity> entities) {
        try {
            List<String> permanentKeys = entities
                    .stream()
                    .filter(el -> el.getStorageType().equals(StorageType.PERMANENT))
                    .map(ResourceEntity::getS3Key)
                    .toList();

            List<String> stagingKeys = entities
                    .stream()
                    .filter(el -> el.getStorageType().equals(StorageType.STAGING))
                    .map(ResourceEntity::getS3Key)
                    .toList();

            if (!permanentKeys.isEmpty()) {
                amazonS3.deleteObjects(
                        new DeleteObjectsRequest(StorageType.PERMANENT.getBucketName())
                                .withKeys(permanentKeys.toArray(new String[0]))
                );
            }
            if(!stagingKeys.isEmpty()) {
                amazonS3.deleteObjects(
                        new DeleteObjectsRequest(StorageType.STAGING.getBucketName())
                                .withKeys(stagingKeys.toArray(new String[0]))
                );
            }
        } catch (SdkClientException ex) {
            throw new ApiException("Failed to delete files from S3", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @Retryable(
            retryFor = {SdkClientException.class, AmazonS3Exception.class},
            maxAttempts = 3,
            backoff = @Backoff(delay = 500, multiplier = 2)
    )
    @Override
    public byte[] downloadFile(String key, StorageType storageType) {
        try {
            S3Object obj = amazonS3.getObject(storageType.getBucketName(), key);
            try (S3ObjectInputStream is = obj.getObjectContent()) {
                return is.readAllBytes();
            }
        } catch (IOException e) {
            throw new ApiException("Failed to read file from S3", HttpStatus.INTERNAL_SERVER_ERROR);
        } catch (Exception e) {
            throw new ApiException("Failed to download file from S3", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @Override
    public String getUrl(String key, StorageType storageType) {
        try {
            return amazonS3.getUrl(storageType.getBucketName(), key).toString();
        } catch (Exception e) {
            throw new ApiException("Failed to build file URL", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @Override
    @Retryable(
            retryFor = {SdkClientException.class, AmazonS3Exception.class},
            maxAttempts = 3,
            backoff = @Backoff(delay = 500, multiplier = 2)
    )
    public String moveFile(String sourceKey, String sourceBucket, String targetKey, String targetBucket) {
        try {
            // 1. Скачать файл из source bucket
            S3Object sourceObject = amazonS3.getObject(sourceBucket, sourceKey);
            byte[] fileData;
            try (S3ObjectInputStream inputStream = sourceObject.getObjectContent()) {
                fileData = inputStream.readAllBytes();
            }

            // 2. Загрузить файл в target bucket
            try (InputStream is = new ByteArrayInputStream(fileData)) {
                ObjectMetadata metadata = sourceObject.getObjectMetadata();
                amazonS3.putObject(targetBucket, targetKey, is, metadata);
            }

            // 3. Удалить файл из source bucket
            amazonS3.deleteObject(sourceBucket, sourceKey);

            logger.info("Successfully moved file from {}/{} to {}/{}", 
                       sourceBucket, sourceKey, targetBucket, targetKey);
            
            return targetKey;
            
        } catch (IOException e) {
            logger.error("Failed to read file during move operation: {}", e.getMessage(), e);
            throw new ApiException("Failed to move file: unable to read source file", HttpStatus.INTERNAL_SERVER_ERROR);
        } catch (AmazonS3Exception e) {
            logger.error("S3 error during move operation: {}", e.getMessage(), e);
            throw new ApiException("Failed to move file: S3 operation failed", HttpStatus.INTERNAL_SERVER_ERROR);
        } catch (SdkClientException e) {
            logger.error("Client error during move operation: {}", e.getMessage(), e);
            throw new ApiException("Failed to move file: client error", HttpStatus.INTERNAL_SERVER_ERROR);
        } catch (Exception e) {
            logger.error("Unexpected error during move operation: {}", e.getMessage(), e);
            throw new ApiException("Failed to move file: unexpected error", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

}
