package com.example.resource.entity;

import com.example.resource.service.impl.S3ClientWrapperImpl;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.time.LocalDateTime;

/**
 * @author jabkevich
 */
@Entity
@Table(name = "resource")
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ResourceEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String s3Key;

    @Enumerated(EnumType.STRING)
    private StorageType storageType;

    private String path;

    private Long storageId;

    @Column(nullable = false)
    private LocalDateTime uploadedAt;
    
    
    public String buildPath() {
        return storageType.getBucketName() + "/" + getDatePath() + "/" + s3Key;
    }

    private String getDatePath() {
        return uploadedAt.getYear() + "/" +
                String.format("%02d", uploadedAt.getMonthValue()) + "/" +
                String.format("%02d", uploadedAt.getDayOfMonth());
    }
}