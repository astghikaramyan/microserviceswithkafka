package com.example.resource.controller;

/**
 * @author jabkevich
 */
import com.example.resource.manager.ResourceManager;
import com.example.resource.response.CreateResourceResponse;
import com.example.resource.response.DeleteResourcesResponse;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/resources")
@Validated
public class ResourceController {
    private final ResourceManager manager;

    public ResourceController(ResourceManager manager) {
        this.manager = manager;
    }

    @PostMapping(consumes = "audio/mpeg")
    public ResponseEntity<CreateResourceResponse> upload(
            @RequestBody byte[] audioBytes
    ) {
        CreateResourceResponse res = manager.upload(audioBytes);
        return ResponseEntity.ok(res);
    }


    @GetMapping("/{id}")
    public ResponseEntity<byte[]> download(
            @Positive
            @PathVariable("id")
            Long id
    ) {
        byte[] data = manager.downloadFile(id);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + id + ".mp3\"")
                .contentType(MediaType.valueOf("audio/mpeg"))
                .contentLength(data.length)
                .body(data);
    }


    @DeleteMapping
    public ResponseEntity<DeleteResourcesResponse> delete(
            @Pattern(regexp = "^\\d+(,\\d+)*$", message = "Must be comma-separated IDs")
            @RequestParam("id") String ids
    ) {
        DeleteResourcesResponse resp = manager.delete(ids);
        return ResponseEntity.ok(resp);
    }

    @PutMapping("/{id}/set-permanent")
    public ResponseEntity<Void> updateFileToPermanent(@Positive @PathVariable("id") Long id) {
        manager.updateToPermanent(id);
        return ResponseEntity.ok().build();
    }
}
