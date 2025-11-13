package com.example.resource.dto;

/**
 * @author jabkevich
 */
public record ResourceDto(
        Long id,
        String s3Url,
        String uploadedAt
) {}
