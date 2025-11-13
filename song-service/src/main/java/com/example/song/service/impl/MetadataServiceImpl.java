package com.example.song.service.impl;

/**
 * @author jabkevich
 */

import com.example.song.dto.SongDto;
import com.example.song.entity.SongEntity;
import com.example.song.exception.ApiException;
import com.example.song.repository.SongRepository;
import com.example.song.response.DeleteSongResponse;
import com.example.song.service.MetadataService;
import jakarta.validation.ValidationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class MetadataServiceImpl implements MetadataService {
    private final Logger logger = LoggerFactory.getLogger(MetadataServiceImpl.class);

    private final SongRepository repo;

    public MetadataServiceImpl(SongRepository repo) {
        this.repo = repo;
    }

    @Override
    @Transactional
    public Long createMetadata(SongDto dto) {
//        resourceClient.verifyExists(dto.getId());

        if (repo.existsById(dto.getId())) {
            logger.warn("Song metadata for ID=" + dto.getId() + " already exists");
            return dto.getId();
        }

        SongEntity entity = SongEntity.builder()
                .id(dto.getId())
                .name(dto.getName())
                .artist(dto.getArtist())
                .album(dto.getAlbum())
                .duration(dto.getDuration())
                .year(dto.getYear())
                .build();
        repo.save(entity);
        return entity.getId();
    }

    @Override
    public SongDto getMetadata(Long id) {
        SongEntity song = repo.findById(id)
               .orElseThrow(() -> new ApiException(String.format("Song metadata for ID=%s not found", id), HttpStatus.NOT_FOUND));

        return SongDto.builder()
                .id(song.getId())
                .name(song.getName())
                .artist(song.getArtist())
                .album(song.getAlbum())
                .duration(song.getDuration())
                .year(song.getYear())
                .build();
    }

    @Override
    public DeleteSongResponse delete(String csv) {
        List<Long> deleted = repo.findAllById(parseAndValidateIds(csv))
                .stream()
                .map(SongEntity::getId)
                .toList();

        repo.deleteAllById(deleted);
        return new DeleteSongResponse(deleted);
    }


    private List<Long> parseAndValidateIds(String csv) {
        int length = csv.length();
        if (length > 200) {
            throw new ApiException(
                    String.format("CSV string is too long: received %s characters, maximum allowed is 200", length),
                    HttpStatus.BAD_REQUEST
            );
        }
        try {
            return Arrays.stream(csv.split(","))
                    .map(el -> {
                        long l = Long.parseLong(el);
                        if (l <= 0) {
                            throw new ApiException(String.format("Invalid value '%s' for ID. Must be a positive integer", l), HttpStatus.BAD_REQUEST);
                        }
                        return l;
                    })
                    .collect(Collectors.toList());
        } catch (NumberFormatException ex) {
            throw new ValidationException("IDs must be numbers");
        }
    }
}

