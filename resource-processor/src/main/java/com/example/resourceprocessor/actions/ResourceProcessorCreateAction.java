package com.example.resourceprocessor.actions;

import com.example.avro.ActionType;
import com.example.avro.Event;
import com.example.resourceprocessor.dto.SongDto;
import com.example.resourceprocessor.extractor.MetadataExtractor;
import com.example.resourceprocessor.model.Mp3Metadata;
import com.example.resourceprocessor.service.ResourceClientService;
import com.example.resourceprocessor.service.SongClientService;
import com.example.resourceprocessor.utils.SongDtoValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;

import java.util.Map;

/**
 * @author jabkevich
 */
@Service
public class ResourceProcessorCreateAction implements ResourceProcessorAction {

    private final Logger logger = LoggerFactory.getLogger(ResourceProcessorCreateAction.class);

    private final MetadataExtractor metadataExtractor;
    private final ResourceClientService resourceClientService;
    private final SongClientService songClientService;
    private final SongDtoValidator songDtoValidator;

    public ResourceProcessorCreateAction(
            ResourceClientService resourceClientService,
            SongClientService songClientService,
            MetadataExtractor metadataExtractor,
            SongDtoValidator songDtoValidator
    ) {
        this.metadataExtractor = metadataExtractor;
        this.resourceClientService = resourceClientService;
        this.songClientService = songClientService;
        this.songDtoValidator = songDtoValidator;
    }

    @Override
    @Retryable(
            retryFor = {RestClientException.class},
            noRetryFor = {
                    HttpClientErrorException.BadRequest.class,
                    HttpClientErrorException.Conflict.class,
                    HttpClientErrorException.NotFound.class
            },
            maxAttempts = 3,
            backoff = @Backoff(delay = 1000, multiplier = 2)
    )
    public void execute(Event event) {
        // TODO: getFirst doesn't work (cannot find symbol)??
        Long id = event.getId().get(0);

        byte[] file = resourceClientService.downloadFile(id);
        Mp3Metadata tags = metadataExtractor.extract(file);

        SongDto req = SongDto
                .builder()
                .id(id)
                .name(tags.name())
                .artist(tags.artist())
                .album(tags.album())
                .duration(tags.duration())
                .year(tags.year())
                .build();

        Map<String, String> validationErrors = songDtoValidator.getValidateErrors(req);

        if (!validationErrors.isEmpty()) {
            logger.warn(validationErrors.toString());
            return;
        }


        songClientService.createMetadata(req);

        resourceClientService.notifyProcessedResource(id);
    }

    @Override
    public ActionType key() {
        return ActionType.CREATE;
    }
}
