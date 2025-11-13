package com.example.storageservice;

import jakarta.persistence.*;
import lombok.*;

/**
 * @author jabkevich
 */

@Entity
@Table(name = "storage")
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class StorageEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    private StorageType storageType;

    private String bucket;

    private String path;


    public StorageDto toStorageDto() {
        return StorageDto.builder()
                .id(id)
                .storageType(storageType)
                .bucketName(bucket)
                .path(path)
                .build();
    }
}
