package com.example.storageservice;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author jabkevich
 */

@RestController
@RequestMapping("/storages")
public class StorageController {

    private final StorageService  storageService;

    public StorageController(StorageService storageService) {
        this.storageService = storageService;
    }

    @PostMapping
    public ResponseEntity<Long> store(@RequestBody StorageDto storageDto) {
        return  ResponseEntity.ok(storageService.store(storageDto));
    }

    @GetMapping
    public ResponseEntity<List<StorageDto>> getAll() {
        return ResponseEntity.ok(storageService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<StorageDto> getById(@PathVariable("id") Long id) {
        return ResponseEntity.ok(storageService.findById(id));
    }

    @PutMapping("/{id}/storage-type")
    public ResponseEntity<Void> updateStorageType(
            @PathVariable("id") Long id,
            @RequestBody UpdateStorageDto storageType) {
        storageService.updateStorageTypeById(id, storageType);
        return ResponseEntity.ok().build();
    }

}
