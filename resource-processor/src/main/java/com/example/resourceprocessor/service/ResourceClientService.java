package com.example.resourceprocessor.service;

/**
 * @author jabkevich
 */
public interface ResourceClientService {

    byte[] downloadFile(Long id);

    void notifyProcessedResource(Long id);
}
