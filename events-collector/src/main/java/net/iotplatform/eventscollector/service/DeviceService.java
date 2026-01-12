package net.iotplatform.eventscollector.service;

import com.github.benmanes.caffeine.cache.Cache;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.iotplatform.avro.DeviceEvent;
import net.iotplatform.avro.DeviceId;
import net.iotplatform.eventscollector.model.constant.KafkaTopicConstant;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Сервис для работы с уникальными deviceId
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DeviceService {

    @Getter
    private final Cache<String, Boolean> deviceIdCache;
    private final KafkaTemplate<String, DeviceId> kafkaTemplate;

    /**
     * Метод отправки уникальных deviceId в топик {@link KafkaTopicConstant#DEVICE_ID}
     * @param deviceEvents {@link List} {@link DeviceEvent} список событий IoT устройств
     */
    public void sendUniqueDeviceId(final List<DeviceEvent> deviceEvents) {
        deviceEvents
                .stream()
                .map(DeviceEvent::getDeviceId)
                .filter(deviceId -> deviceIdCache.asMap().putIfAbsent(deviceId, true) == null)
                .forEach(deviceId -> kafkaTemplate.send(KafkaTopicConstant.DEVICE_ID, new DeviceId(deviceId)));
    }

}
