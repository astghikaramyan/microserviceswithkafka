package com.example.resourceprocessor.service.impl;

import com.example.resourceprocessor.dto.SongDto;
import com.example.resourceprocessor.exception.ApiException;
import com.example.resourceprocessor.service.SongClientService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

/**
 * @author jabkevich
 */


@Service
public class SongClientServiceImpl implements SongClientService {

    private final RestTemplate rest;
    private final String songServiceUrl;

    private final Logger log = LoggerFactory.getLogger(SongClientServiceImpl.class);

    public SongClientServiceImpl(
            RestTemplate template,
            @Value("${eureka-server.song-url}") String songServiceUrl
    ) {
        this.rest    = template;
        this.songServiceUrl = songServiceUrl;
    }

    @Retryable(
            maxAttempts = 6,
            backoff = @Backoff(delay = 1000, multiplier = 2)
    )
    @Override
    public void deleteMetadata(String csvIds) {
        String url = songServiceUrl + "/songs?id=" + csvIds;
        try {
            rest.delete(url);
        } catch (Exception ex) {
            ex.printStackTrace();
            throw new ApiException("Failed to delete metadata in Song Service", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @Retryable(
            retryFor = {
                    IllegalArgumentException.class,   // "Service Instance cannot be null, serviceId: ..."
                    RestClientException.class,        // ошибки RestTemplate
                    RuntimeException.class            // на всякий
            },
            maxAttempts = 6,
            backoff = @Backoff(delay = 1000, multiplier = 2) // 1s, 2s, 4s, 8s, 16s, 32s
    )
    @Override
    public void createMetadata(@Validated SongDto dto) {
        String url = songServiceUrl + "/songs";
        log.info("Calling Song Service POST {} payload={}", url, dto);
        try {
            rest.postForEntity(url, dto, Object.class);
            log.info("Song metadata created for ID={}", dto.getId());
        } catch (HttpClientErrorException.Conflict ex) {
            log.info("Song metadata already exist for ID={}", dto.getId());
            throw ex;
        } catch (HttpClientErrorException.BadRequest ex) {
            log.info("Song metadata created for ID={}", dto.getId());
            throw ex;
        } catch (RestClientException ex) {
            log.error("Error calling Song Service", ex);
            throw ex;
        }
    }
}

