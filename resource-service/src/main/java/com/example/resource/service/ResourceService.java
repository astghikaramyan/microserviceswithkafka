package com.example.resource.service;

import com.example.resource.dto.ResourceDto;

import java.util.Collection;
import java.util.List;

/**
 * @author jabkevich
 */
public interface ResourceService {
    Long storeToS3AndSaveMetadata(byte[]  file);

    void updateToPermanent(Long id);

    ResourceDto loadResourceDto(Long id);
    List<Long> deleteResources(Collection<Long> ids);
    byte[] downloadFile(Long id);
}