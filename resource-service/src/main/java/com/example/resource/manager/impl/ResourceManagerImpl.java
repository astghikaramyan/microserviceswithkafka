package com.example.resource.manager.impl;

/**
 * @author jabkevich
 */

import com.example.resource.dto.ResourceDto;
import com.example.resource.exception.ApiException;
import com.example.resource.manager.ResourceManager;
import com.example.resource.response.CreateResourceResponse;
import com.example.resource.response.DeleteResourcesResponse;
import com.example.resource.service.ResourceService;
import com.example.resource.service.impl.MessageService;
import com.example.resource.utils.SongDtoValidator;
import jakarta.validation.ValidationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class ResourceManagerImpl implements ResourceManager {


    private final ResourceService resourceService;
    private final SongDtoValidator songDtoValidator;
    private final MessageService messageService;

    public ResourceManagerImpl(ResourceService resourceService,
                               SongDtoValidator songDtoValidator,
                               MessageService messageService
    ) {
        this.resourceService = resourceService;
        this.songDtoValidator = songDtoValidator;
        this.messageService = messageService;
    }

    @Override
    public void updateToPermanent(Long id) {
        resourceService.updateToPermanent(id);
    }

    @Override
    @Transactional
    public CreateResourceResponse upload(byte[] file) {
        if (file == null || file.length == 0) {
            throw new ApiException("File is empty", HttpStatus.BAD_GATEWAY);
        }
        Long resourceId = resourceService.storeToS3AndSaveMetadata(file);
        messageService.sendNewResourceEvent(resourceId);
        return new CreateResourceResponse(resourceId);
    }

    @Override
    public ResourceDto getById(Long id) {
        return resourceService.loadResourceDto(id);
    }

    @Transactional
    @Override
    public DeleteResourcesResponse delete(String csv) {
        Collection<Long> list = parseAndValidateIds(csv);

        List<Long> deleted = resourceService.deleteResources(list);
        if (!deleted.isEmpty()) {
            messageService.sendDeletedResourcesEvent(deleted);
        }

        return new DeleteResourcesResponse(deleted);
    }

    private Collection<Long> parseAndValidateIds(String csv) {
        int length = csv.length();
        if (length > 200) {
            throw new ApiException(
                    String.format("CSV string is too long: received %s characters, maximum allowed is 200", length),
                    HttpStatus.BAD_REQUEST
            );
        }
        try {
            return Arrays.stream(csv.split(","))
                    .map(el -> {
                        long l = Long.parseLong(el);
                        if (l <= 0) {
                            throw new ApiException(String.format("Invalid value '%s' for ID. Must be a positive integer", l), HttpStatus.BAD_REQUEST);
                        }
                        return l;
                    })
                    .collect(Collectors.toSet());
        } catch (NumberFormatException ex) {
            throw new ValidationException("IDs must be numbers");
        }
    }

    @Override
    public byte[] downloadFile(Long id) {
        return resourceService.downloadFile(id);
    }
}
