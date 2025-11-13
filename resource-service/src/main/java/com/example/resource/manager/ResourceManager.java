package com.example.resource.manager;

import com.example.resource.dto.ResourceDto;
import com.example.resource.request.DeleteResourcesRequest;
import com.example.resource.response.CreateResourceResponse;
import com.example.resource.response.DeleteResourcesResponse;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

/**
 * @author jabkevich
 */
public interface ResourceManager {
    void updateToPermanent(Long id);

    CreateResourceResponse upload(byte[] file);

    ResourceDto getById(Long id);

    @Transactional
    DeleteResourcesResponse delete(String csv);

    byte[] downloadFile(Long id);
}
