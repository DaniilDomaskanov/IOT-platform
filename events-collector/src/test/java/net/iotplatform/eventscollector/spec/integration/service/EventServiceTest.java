package net.iotplatform.eventscollector.spec.integration.service;

import net.iotplatform.avro.DeviceEvent;
import net.iotplatform.avro.DeviceId;
import net.iotplatform.eventscollector.model.constant.KafkaTopicConstant;
import net.iotplatform.eventscollector.model.entity.CassandraDeviceEvent;
import net.iotplatform.eventscollector.repository.DeviceEventRepository;
import net.iotplatform.eventscollector.spec.integration.LifecycleSpecification;
import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.testcontainers.shaded.org.awaitility.Awaitility;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;

public class EventServiceTest extends LifecycleSpecification {

    @Autowired
    private KafkaTemplate<String, DeviceEvent> kafkaTemplate;

    @Autowired
    private ConsumerFactory<String, DeviceId> consumerFactory;

    @Autowired
    private DeviceEventRepository deviceEventRepository;

    @BeforeEach
    void cleanUp() throws Exception {
        deviceEventRepository.deleteAll().block();
    }

    @Test
    @DisplayName("Полный цикл: сообщение в Kafka -> сохранение в Cassandra -> публикация device_id")
    public void testFullIntegrationFlowWithTwoUniqueDeviceId() {
        //given
        DeviceEvent event1 = new DeviceEvent("event1","device1", Instant.now().getEpochSecond(),
                "temperature", "25.6");
        DeviceEvent event2 = new DeviceEvent("event2","device2", Instant.now().getEpochSecond(),
                "temperature", "42.6");
        Consumer<String, DeviceId> deviceIdConsumer = consumerFactory.createConsumer(
                "device-id", "test-client");
        deviceIdConsumer.subscribe(List.of(KafkaTopicConstant.DEVICE_ID));

        //when
        List.of(event1, event2).forEach(deviceEvent -> kafkaTemplate.send(KafkaTopicConstant.EVENTS, deviceEvent));
        kafkaTemplate.flush();

        //then
        Awaitility.await()
                .atMost(60, TimeUnit.SECONDS)
                .pollInterval(1, TimeUnit.SECONDS)
                .untilAsserted(() -> {
                    List<CassandraDeviceEvent> all = deviceEventRepository.findAll()
                            .collectList()
                            .block();
                    Assertions.assertNotNull(all);
                    Assertions.assertEquals(2, all.size());
                    assertThat(all)
                            .extracting(CassandraDeviceEvent::getDeviceId)
                            .contains("device1", "device2");
                });
        Awaitility.await()
                .atMost(60, TimeUnit.SECONDS)
                .pollInterval(500, TimeUnit.MILLISECONDS)
                .untilAsserted(() -> {
                    ConsumerRecords<String, DeviceId> records = deviceIdConsumer.poll(Duration.ofMillis(500));
                    Assertions.assertEquals(2, records.count());
                    assertThat(records)
                            .anyMatch(r -> r.value().equals(new DeviceId("device1")))
                            .anyMatch(r -> r.value().equals(new DeviceId("device2")));
                });
        deviceIdConsumer.close();
    }

    @Test
    @DisplayName("Полный цикл: сообщение в Kafka -> сохранение в Cassandra -> публикация device_id")
    public void testFullIntegrationFlowWithOneUniqueDeviceId() {
        //given
        DeviceEvent event1 = new DeviceEvent("event1","device1", Instant.now().getEpochSecond(),
                "temperature", "25.6");
        DeviceEvent event2 = new DeviceEvent("event2","device1", Instant.now().getEpochSecond(),
                "temperature", "42.6");
        Consumer<String, DeviceId> deviceIdConsumer = consumerFactory.createConsumer(
                "device-id", "test-client");
        deviceIdConsumer.subscribe(List.of(KafkaTopicConstant.DEVICE_ID));

        //when
        List.of(event1, event2).forEach(deviceEvent -> kafkaTemplate.send(KafkaTopicConstant.EVENTS, deviceEvent));
        kafkaTemplate.flush();

        //then
        Awaitility.await()
                .atMost(60, TimeUnit.SECONDS)
                .pollInterval(1, TimeUnit.SECONDS)
                .untilAsserted(() -> {
                    List<CassandraDeviceEvent> all = deviceEventRepository.findAll()
                            .collectList()
                            .block();
                    Assertions.assertNotNull(all);
                    Assertions.assertEquals(2, all.size());
                    assertThat(all)
                            .extracting(CassandraDeviceEvent::getDeviceId)
                            .contains("device1");
                });
        Awaitility.await()
                .atMost(60, TimeUnit.SECONDS)
                .pollInterval(500, TimeUnit.MILLISECONDS)
                .untilAsserted(() -> {
                    ConsumerRecords<String, DeviceId> records = deviceIdConsumer.poll(Duration.ofMillis(500));
                    Assertions.assertEquals(1, records.count());
                    assertThat(records)
                            .allMatch(r -> r.value().equals(new DeviceId("device1")));
                });
        deviceIdConsumer.close();
    }
}
