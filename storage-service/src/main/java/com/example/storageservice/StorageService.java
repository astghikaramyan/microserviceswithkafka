package com.example.storageservice;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.util.List;

/**
 * @author jabkevich
 */

@Service
public class StorageService {

    private final StorageRepository storageRepository;

    public StorageService(StorageRepository storageRepository) {
        this.storageRepository = storageRepository;
    }

    public Long store(StorageDto storageDto) {
        StorageEntity storageEntity = storageDto.toStorage();
        return storageRepository.save(storageEntity).getId();
    }

    public List<StorageDto> findAll() {
        return storageRepository
                .findAll()
                .stream()
                .map(StorageEntity::toStorageDto)
                .toList();
    }
    
    public StorageDto findById(Long id) {
        return storageRepository.findById(id)
                .map(StorageEntity::toStorageDto)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, String.format("StorageEntity with id %s not found", id)));
    }

    @Transactional
    public void updateStorageTypeById(Long id, UpdateStorageDto dto) {
        var row = storageRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, String.format("StorageEntity with id %s not found", id)));
        row.setStorageType(dto.storageType());
        row.setBucket(dto.storageType().name());
        row.setPath(dto.path());
        storageRepository.save(row);
    }

}
