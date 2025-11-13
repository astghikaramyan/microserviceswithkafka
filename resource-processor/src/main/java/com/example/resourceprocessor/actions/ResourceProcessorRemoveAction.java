package com.example.resourceprocessor.actions;

import com.example.avro.ActionType;
import com.example.avro.Event;
import com.example.resourceprocessor.service.SongClientService;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;

/**
 * @author jabkevich
 */
@Service
public class ResourceProcessorRemoveAction implements ResourceProcessorAction{

    private final SongClientService songClientService;

    public ResourceProcessorRemoveAction(
            SongClientService songClientService
    ) {
        this.songClientService = songClientService;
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
        String idsInArray = event.getId().toString();
        String csvIds = idsInArray.substring(1, idsInArray.length() - 1).replace(" ", "");
        songClientService.deleteMetadata(csvIds);
    }

    @Override
    public ActionType key() {
        return ActionType.REMOVE;
    }
    
    
}
