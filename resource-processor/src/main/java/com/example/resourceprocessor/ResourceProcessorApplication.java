package com.example.resourceprocessor;

import com.example.avro.ActionType;
import com.example.resourceprocessor.actions.ResourceProcessorAction;
import com.example.resourceprocessor.tracing.TraceContext;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.kafka.annotation.KafkaListener;
import com.example.avro.Event;
import org.springframework.retry.annotation.EnableRetry;

import java.util.Collection;
import java.util.Map;
import java.util.stream.Collectors;


@SpringBootApplication
@EnableKafka
@EnableRetry
public class ResourceProcessorApplication {
    private final Map<ActionType, ResourceProcessorAction> actions;
    private final Logger log = LoggerFactory.getLogger(ResourceProcessorApplication.class);

    public ResourceProcessorApplication(
            Collection<ResourceProcessorAction> resourceProcessorActions
    ) {
        actions = resourceProcessorActions.stream().collect(Collectors.toMap(ResourceProcessorAction::key, action -> action));
    }

    public static void main(String[] args) {
        SpringApplication.run(ResourceProcessorApplication.class, args);
    }

    @KafkaListener(topics = "resource-saved-events", groupId = "resource-processor-consumer")
    public void handle(ConsumerRecord<String, Event> record) {
        Event event = record.value();
        
        // Extract trace ID from Kafka headers
        String traceId = extractTraceIdFromHeaders(record);
        if (traceId != null) {
            TraceContext.setTraceId(traceId);
            log.info("Processing event with trace ID: {} - Event: {}", traceId, event);
        } else {
            // Generate new trace ID if none found
            traceId = TraceContext.generateTraceId();
            TraceContext.setTraceId(traceId);
            log.info("Processing event with generated trace ID: {} - Event: {}", traceId, event);
        }
        
        try {
            actions.get(event.getAction()).execute(event);
            log.info("Successfully processed event with trace ID: {} - Action: {}", traceId, event.getAction());
        } catch (Exception e) {
            log.error("Failed to process event with trace ID: {} - Action: {}", traceId, event.getAction(), e);
            throw e;
        } finally {
            TraceContext.clearTraceId();
        }
    }
    
    private String extractTraceIdFromHeaders(ConsumerRecord<String, Event> record) {
        for (org.apache.kafka.common.header.Header header : record.headers().headers(TraceContext.TRACE_ID_HEADER)) {
            return new String(header.value());
        }
        return null;
    }

}
