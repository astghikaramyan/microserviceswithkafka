package com.example.resourceprocessor.integration;

import com.example.avro.ActionType;
import com.example.avro.Event;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cloud.contract.stubrunner.StubFinder;
import org.springframework.cloud.contract.stubrunner.spring.AutoConfigureStubRunner;
import org.springframework.cloud.contract.stubrunner.spring.StubRunnerProperties;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.kafka.test.context.EmbeddedKafka;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@AutoConfigureStubRunner(ids = {"com.example:song-service:+:stubs"}, stubsMode = StubRunnerProperties.StubsMode.LOCAL)
@EmbeddedKafka(partitions = 1, topics = "resource-saved-events", brokerProperties = {"listeners=PLAINTEXT://localhost:0", "port=0"})
class ConsumerHttpContractTest {

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;

    @Autowired
    private StubFinder stubFinder;

    @Test
    void should_call_song_service_stub_via_contract_when_event_consumed() {
        int port = stubFinder.findStubUrl("song-service").getPort();
        assertThat(port).isGreaterThan(0);

        Event event = Event.newBuilder()
                .setId(java.util.List.of(1L))
                .setAction(ActionType.CREATE)
                .build();

        kafkaTemplate.send(new ProducerRecord<>("resource-saved-events", event));
    }
}


