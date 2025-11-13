package com.example.resourceprocessor.model;

/**
 * @author jabkevich
 */
public record Mp3Metadata(
        String name,
        String artist,
        String album,
        String duration,
        String year
) {}
