package com.example.resource.service.impl;

import com.example.avro.ActionType;
import com.example.avro.Event;
import com.example.resource.dto.ResourceDto;
import com.example.resource.tracing.TraceContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * @author jabkevich
 */

@Service
public class MessageService {

    private final KafkaTemplate<String, Object> kafka;
    private final Logger logger = LoggerFactory.getLogger(MessageService.class);

    public MessageService(KafkaTemplate<String, Object> kafka) {
        this.kafka = kafka;
    }

    public void sendNewResourceEvent(Long resourceId) {
        String traceId = TraceContext.getCurrentTraceId();
        
        var event = Event.newBuilder()
                .setId(List.of(resourceId))
                .setAction(ActionType.CREATE)
                .build();

        logger.info("Sending new resource event with trace ID: {} for resource ID: {}", traceId, resourceId);
        
        CompletableFuture<SendResult<String, Object>> future = kafka.send("resource-saved-events", event);
        future.whenComplete((result, ex) -> {
            if (ex == null) {
                logger.info("Successfully sent new resource event with trace ID: {} for resource ID: {}", traceId, resourceId);
            } else {
                logger.error("Failed to send new resource event with trace ID: {} for resource ID: {}", traceId, resourceId, ex);
            }
        });
    }

    public void sendDeletedResourcesEvent(Collection<Long> resourcesId) {
        String traceId = TraceContext.getCurrentTraceId();
        
        var event = Event.newBuilder()
                .setId(resourcesId.stream().toList())
                .setAction(ActionType.REMOVE)
                .build();

        logger.info("Sending deleted resources event with trace ID: {} for resource IDs: {}", traceId, resourcesId);
        
        CompletableFuture<SendResult<String, Object>> future = kafka.send("resource-saved-events", event);
        future.whenComplete((result, ex) -> {
            if (ex == null) {
                logger.info("Successfully sent deleted resources event with trace ID: {} for resource IDs: {}", traceId, resourcesId);
            } else {
                logger.error("Failed to send deleted resources event with trace ID: {} for resource IDs: {}", traceId, resourcesId, ex);
            }
        });
    }
}
