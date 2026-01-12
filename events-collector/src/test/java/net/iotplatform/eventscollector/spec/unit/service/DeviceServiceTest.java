package net.iotplatform.eventscollector.spec.unit.service;


import net.iotplatform.avro.DeviceEvent;
import net.iotplatform.avro.DeviceId;
import net.iotplatform.eventscollector.model.constant.KafkaTopicConstant;
import net.iotplatform.eventscollector.service.DeviceService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;

import java.util.Arrays;
import java.util.List;

import static net.iotplatform.eventscollector.util.TestConfig.getDefaultCache;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class DeviceServiceTest {

    @Mock
    private KafkaTemplate<String, DeviceId> kafkaTemplate;

    private DeviceService deviceService;

    @BeforeEach
    void setUp() {
        this.deviceService = new DeviceService(
                getDefaultCache(), kafkaTemplate
        );
    }

    @Test
    @DisplayName("Test send unique deviceId to Kafka functionality")
    void sendUniqueDeviceId_WithNewDeviceIds_ShouldSendToKafka() {
        //given
        List<DeviceEvent> deviceEvents = Arrays.asList(
                new DeviceEvent("event1", "device1", 11210L,
                        "Android", "Process1"),
                new DeviceEvent("event2", "device1", 11211L,
                        "Android", "Process2"),
                new DeviceEvent("event3", "device2", 11212L,
                        "Android", "Process3"),
                new DeviceEvent("event4", "device1", 11213L,
                        "Android", "Process4"));
        //when
        deviceService.sendUniqueDeviceId(deviceEvents);
        //then
        verify(kafkaTemplate).send(KafkaTopicConstant.DEVICE_ID, new DeviceId("device1"));
        verify(kafkaTemplate).send(KafkaTopicConstant.DEVICE_ID, new DeviceId("device2"));
    }

    @Test
    @DisplayName("Test not sending deviceId if they exist in cache")
    void sendUniqueDeviceId_WithCachedDeviceIds_ShouldNotSendCached() {
        //given
        List<DeviceEvent> deviceEvents = Arrays.asList(
                new DeviceEvent("event1", "device1", 11210L,
                        "Android", "Process1"),
                new DeviceEvent("event2", "device1", 11211L,
                        "Android", "Process2"),
                new DeviceEvent("event3", "device2", 11212L,
                        "Android", "Process3"),
                new DeviceEvent("event4", "device1", 11213L,
                        "Android", "Process4"));

        //when
        deviceService.getDeviceIdCache().asMap().putIfAbsent("device1", true);
        deviceService.sendUniqueDeviceId(deviceEvents);


        //then
        verify(kafkaTemplate).send(KafkaTopicConstant.DEVICE_ID, new DeviceId("device2"));
        verify(kafkaTemplate, never()).send(KafkaTopicConstant.DEVICE_ID, new DeviceId("device1"));
    }

    @Test
    @DisplayName("Test empty list device saving functionality")
    void sendUniqueDeviceId_WithEmptyList_ShouldDoNothing() {
        // Arrange
        List<DeviceEvent> deviceEvents = List.of();

        // Act
        deviceService.sendUniqueDeviceId(deviceEvents);

        // Assert
        verify(kafkaTemplate, never()).send(anyString(), any());
        verifyNoInteractions(kafkaTemplate);
    }



}
