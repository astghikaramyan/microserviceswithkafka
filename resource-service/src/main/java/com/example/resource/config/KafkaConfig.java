package com.example.resource.config;

import com.example.resource.tracing.TraceContext;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.kafka.support.SendResult;

import java.util.concurrent.CompletableFuture;

/**
 * Configuration for Kafka with trace ID propagation
 */
@Configuration
public class KafkaConfig {

    @Bean
    public KafkaTemplate<String, Object> kafkaTemplate(ProducerFactory<String, Object> producerFactory) {
        return new TraceAwareKafkaTemplate<>(producerFactory);
    }

    public static class TraceAwareKafkaTemplate<K, V> extends KafkaTemplate<K, V> {
        
        private static final Logger logger = LoggerFactory.getLogger(TraceAwareKafkaTemplate.class);
        
        public TraceAwareKafkaTemplate(ProducerFactory<K, V> producerFactory) {
            super(producerFactory);
        }

        @Override
        public CompletableFuture<SendResult<K, V>> send(String topic, V data) {
            return send(topic, null, data);
        }

        @Override
        public CompletableFuture<SendResult<K, V>> send(String topic, K key, V data) {
            ProducerRecord<K, V> record = new ProducerRecord<>(topic, key, data);

            String traceId = TraceContext.getCurrentTraceId();
            if (traceId != null) {
                record.headers().add(TraceContext.TRACE_ID_HEADER, traceId.getBytes());
                logger.debug("Added trace ID {} to Kafka message for topic: {}", traceId, topic);
            } else {
                logger.debug("No trace ID found for Kafka message to topic: {}", topic);
            }
            
            return send(record);
        }

        @Override
        public CompletableFuture<SendResult<K, V>> send(ProducerRecord<K, V> record) {
            String traceId = TraceContext.getCurrentTraceId();
            if (traceId != null && !record.headers().headers(TraceContext.TRACE_ID_HEADER).iterator().hasNext()) {
                record.headers().add(TraceContext.TRACE_ID_HEADER, traceId.getBytes());
                logger.debug("Added trace ID {} to Kafka message for topic: {}", traceId, record.topic());
            }
            
            return super.send(record);
        }
    }
}
