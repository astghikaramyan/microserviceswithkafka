package com.example.storageservice;

import lombok.*;

/**
 * @author jabkevich
 */


@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StorageDto {
    private Long id;

//    @NotNull(message = "storageType is required")
    private StorageType storageType;

//    @NotBlank(message = "bucketName is required")
//    @Size(max = 100)
    private String bucketName;

//    @NotBlank(message = "path is required")
//    @Size(max = 100)
    private String path;


    public StorageEntity toStorage() {
        return StorageEntity.builder().storageType(storageType).bucket(bucketName).path(path).build();
    }
}
