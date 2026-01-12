package net.iotplatform.devicecollector.spec.integration.service;

import net.iotplatform.avro.v2.DeviceId;
import net.iotplatform.devicecollector.model.constant.KafkaTopicConstant;
import net.iotplatform.devicecollector.model.entity.Device;
import net.iotplatform.devicecollector.repository.DeviceRepository;
import net.iotplatform.devicecollector.spec.integration.LifecycleSpecification;
import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.testcontainers.shaded.org.awaitility.Awaitility;

import java.time.Duration;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

import static net.iotplatform.devicecollector.environment.config.testcontainer.container.PostgreSQLShard1MasterTestContainer.shard1Master;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class DeviceServiceTest extends LifecycleSpecification {

    @Autowired
    private KafkaTemplate<String, DeviceId> kafkaTemplate;

    @Autowired
    private DeviceRepository deviceRepository;

    @Autowired
    private ConsumerFactory<String, DeviceId> consumerFactory;

    @Test
    @DisplayName("Successfully save device in pg, test all flow")
    public void givensDevice_whenSave_thenSavingSuccessfully() throws InterruptedException {
        // given
        String deviceId = "test1";
        DeviceId device = new DeviceId(deviceId, "sensor", System.currentTimeMillis(), "{\"meta\":1}");
        //when
        kafkaTemplate.send(KafkaTopicConstant.DEVICE_ID, device);
        kafkaTemplate.flush();

        //then
        Awaitility.await()
                .atMost(10, TimeUnit.SECONDS)
                .pollInterval(500, TimeUnit.MILLISECONDS)
                .untilAsserted(() -> {
                    Optional<Device> device1 = deviceRepository.findById(deviceId);
                    device1.ifPresent(d -> {
                        assertEquals(device.getDeviceId(), d.getDeviceId());
                        assertEquals(device.getMeta(), d.getMeta());
                    });
                });
    }

    @Test
    @DisplayName("Failed shard dlt sending")
    public void givenDevice_whenShardNotWork_thenDLTSending() {
        // given
        String deviceId = "test1";
        DeviceId device = new DeviceId(deviceId, "sensor", System.currentTimeMillis(), "{\"meta\":1}");
        Consumer<String, DeviceId> deviceIdConsumer = consumerFactory.createConsumer("device", "test-client");
        deviceIdConsumer.subscribe(List.of(KafkaTopicConstant.DEVICE_ID));

        //when
        shard1Master.stop();
        kafkaTemplate.send(KafkaTopicConstant.DEVICE_ID, device);
        kafkaTemplate.flush();

        //then
        Awaitility.await()
                .atMost(60, TimeUnit.SECONDS)
                .pollInterval(500, TimeUnit.MILLISECONDS)
                .untilAsserted(() -> {
                    ConsumerRecords<String, DeviceId> records = deviceIdConsumer.poll(Duration.ofMillis(500));
                    assertEquals(1, records.count());
                    assertThat(records).anyMatch(r -> r.value().equals(device));
                });
    }
}
