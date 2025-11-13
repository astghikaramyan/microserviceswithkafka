package com.example.resourceprocessor.service;


import com.example.resourceprocessor.dto.SongDto;

/**
 * @author jabkevich
 */
public interface SongClientService {
    void deleteMetadata(String songIds);
    void createMetadata(SongDto dto);
}
