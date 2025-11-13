package com.example.resourceprocessor.extractor;


import com.example.resourceprocessor.model.Mp3Metadata;

/**
 * @author jabkevich
 */
public interface MetadataExtractor {
    Mp3Metadata extract(byte[] audioBytes);
}
