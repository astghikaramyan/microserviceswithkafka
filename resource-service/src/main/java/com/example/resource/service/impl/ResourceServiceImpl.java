package com.example.resource.service.impl;

/**
 * @author jabkevich
 */

import com.example.resource.dto.ResourceDto;
import com.example.resource.dto.UpdateStorageDto;
import com.example.resource.entity.ResourceEntity;
import com.example.resource.entity.StorageType;
import com.example.resource.exception.ApiException;
import com.example.resource.repository.ResourceRepository;
import com.example.resource.service.ResourceService;
import com.example.resource.service.S3ClientWrapper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;


@Service
public class ResourceServiceImpl implements ResourceService {

    private final ResourceRepository resourceRepository;
    private final StorageService storageService;

    private final S3ClientWrapper s3;


    public ResourceServiceImpl(
            S3ClientWrapper s3,
            ResourceRepository resourceRepository,
            StorageService storageService
    ) {
        this.s3 = s3;
        this.resourceRepository = resourceRepository;
        this.storageService = storageService;
    }


    @Override
    public Long storeToS3AndSaveMetadata(byte[] file) {
        String key = s3.uploadFile(file, StorageType.STAGING);
        ResourceEntity e = new ResourceEntity();
        e.setS3Key(key);
        e.setUploadedAt(LocalDateTime.now());
        e.setStorageType(StorageType.STAGING);
        e.setPath(e.buildPath());
        Long storageId = storageService.store(StorageService.StorageDto.builder()
                        .path(e.buildPath())
                        .storageType(StorageType.STAGING)
                        .bucketName(StorageType.STAGING.getBucketName())
                .build());
        e.setStorageId(storageId);
        resourceRepository.save(e);
        return e.getId();
    }


    @Override
    public void updateToPermanent(Long id) {
        ResourceEntity resource = resourceRepository.findById(id).orElseThrow(() -> new ApiException(String.format("Resource with ID=%s not found", id), HttpStatus.NOT_FOUND));


        resource.setUploadedAt(LocalDateTime.now());
        resource.setStorageType(StorageType.PERMANENT);
        resource.setPath(resource.buildPath());
        storageService.updateStorageTypeById(
                resource.getStorageId(),
                new UpdateStorageDto(resource.getStorageType(), resource.getPath())
        );
        resourceRepository.save(resource);
        s3.moveFile(resource.getS3Key(), StorageType.STAGING.getBucketName(), resource.getS3Key(), StorageType.PERMANENT.getBucketName());
    }

    @Override
    public ResourceDto loadResourceDto(Long id) {
        ResourceEntity e = resourceRepository.findById(id)
                .orElseThrow(() -> new ApiException("Not found", HttpStatus.NOT_FOUND));
        String url = s3.getUrl(e.getS3Key(), e.getStorageType());
        return new ResourceDto(e.getId(), url, e.getUploadedAt().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
    }

    @Override
    public List<Long> deleteResources(Collection<Long> ids) {
        List<ResourceEntity> executedIds = new ArrayList<>();
        List<Long> deleted = resourceRepository.findAllById(ids)
                .stream()
                .peek(executedIds::add)
                .map(ResourceEntity::getId)
                .toList();

        if (deleted.isEmpty()){
            return List.of();
        }

        resourceRepository.deleteAllById(deleted);
        s3.deleteFiles(executedIds);

        return deleted;
    }

    @Override
    public byte[] downloadFile(Long id) {
        ResourceEntity e = resourceRepository.findById(id)
                .orElseThrow(
                        () -> new ApiException(String.format("Resource with ID=%s not found", id), HttpStatus.NOT_FOUND)
                );
        return s3.downloadFile(e.getS3Key(), e.getStorageType());
    }
}
