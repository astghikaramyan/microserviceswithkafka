package com.example.song.service;

import com.example.song.dto.SongDto;
import com.example.song.response.DeleteSongResponse;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * @author jabkevich
 */
public interface MetadataService {
    Long createMetadata(SongDto dto);
    SongDto getMetadata(Long id);

    DeleteSongResponse delete(String ids);
}
