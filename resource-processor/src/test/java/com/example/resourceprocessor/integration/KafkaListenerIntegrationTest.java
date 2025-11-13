package com.example.resourceprocessor.integration;

/**
 * @author jabkevich
 */

import com.example.avro.Event;
import com.example.resourceprocessor.ResourceProcessorApplication;
import com.example.resourceprocessor.service.ResourceClientService;
import com.example.resourceprocessor.service.SongClientService;
import com.example.resourceprocessor.utils.TestUtils;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.test.EmbeddedKafkaBroker;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.example.resourceprocessor.utils.TestUtils.VALID_SAMPLE_WITH_REQUIRED_TAGS;
import static org.awaitility.Awaitility.await;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@SpringBootTest(classes = ResourceProcessorApplication.class)
@EmbeddedKafka(
        partitions = 1,
        topics = "resource-saved-events",
        brokerProperties = {"listeners=PLAINTEXT://localhost:0", "port=0"}
)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class KafkaListenerIntegrationTest {

    @Autowired
    private EmbeddedKafkaBroker embeddedKafka;
    private KafkaTemplate<String, Event> kafkaTemplate;

    @MockitoBean
    private SongClientService songClientService;
    @MockitoBean
    private ResourceClientService resourceClientService;

    @BeforeAll
    void setUp() {
        Map<String, Object> cfg = new HashMap<>();
        cfg.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, embeddedKafka.getBrokersAsString());
        cfg.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, org.apache.kafka.common.serialization.StringSerializer.class);
        cfg.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, io.confluent.kafka.serializers.KafkaAvroSerializer.class);

        cfg.put("schema.registry.url", "mock://resource-processor");

        var pf = new DefaultKafkaProducerFactory<String, Event>(cfg);
        kafkaTemplate = new KafkaTemplate<>(pf);
    }

    @Test
    void createEvent_callsCreateMetadata() {
        // given:
        long id = 1L;
        when(resourceClientService.downloadFile(id)).thenReturn(TestUtils.readFile(VALID_SAMPLE_WITH_REQUIRED_TAGS));

        var event = com.example.avro.Event.newBuilder()
                .setId(List.of(id))
                .setAction(com.example.avro.ActionType.CREATE)
                .build();

        // when
        kafkaTemplate.send("resource-saved-events", event);

        // then
        await().atMost(Duration.ofSeconds(10)).untilAsserted(() ->
                verify(songClientService).createMetadata(any(com.example.resourceprocessor.dto.SongDto.class))
        );
    }

    @Test
    void removeEvent_callsDeleteMetadata_withCsvIds() {
        // given
        var event = com.example.avro.Event.newBuilder()
                .setId(List.of(1L, 2L, 3L))
                .setAction(com.example.avro.ActionType.REMOVE)
                .build();

        // when
        kafkaTemplate.send("resource-saved-events", event);

        // then
        await().atMost(Duration.ofSeconds(10)).untilAsserted(() ->
                verify(songClientService).deleteMetadata("1,2,3")
        );
    }


}
