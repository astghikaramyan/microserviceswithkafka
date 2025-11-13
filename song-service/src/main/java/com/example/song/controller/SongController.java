package com.example.song.controller;

import com.example.song.dto.SongDto;
import com.example.song.response.CreateSongResponse;
import com.example.song.response.DeleteSongResponse;
import com.example.song.service.MetadataService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * @author jabkevich
 */
@RestController
@RequestMapping("/songs")
@Validated
public class SongController {

    private final MetadataService metadataService;

    public SongController(MetadataService metadataService) {
        this.metadataService = metadataService;
    }

    @PostMapping
    public ResponseEntity<CreateSongResponse> create(
            @Valid @RequestBody SongDto dto
    ) {
        Long id = metadataService.createMetadata(dto);
        return ResponseEntity.ok(new CreateSongResponse(id));
    }


    @GetMapping("{id}")
    public ResponseEntity<SongDto> getSong(
            @PathVariable("id") Long id
    ) {
        return ResponseEntity.ok(metadataService.getMetadata(id));
    }

    @DeleteMapping
    public ResponseEntity<DeleteSongResponse> delete(
            @Pattern(regexp = "^\\d+(,\\d+)*$", message = "Must be comma-separated IDs")
            @RequestParam("id") String ids
    ) {
        DeleteSongResponse resp = metadataService.delete(ids);
        return ResponseEntity.ok(resp);
    }
}
