package net.iotplatform.devicecollector.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.iotplatform.avro.v2.DeviceId;
import net.iotplatform.devicecollector.model.constant.KafkaTopicConstant;
import net.iotplatform.devicecollector.model.entity.Device;
import net.iotplatform.devicecollector.model.mapper.DeviceMapper;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Сервис для работы с событиями {@link DeviceId} из топика {@link KafkaTopicConstant#DEVICE_ID}
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DeviceService {

    private final DeviceMapper deviceMapper;
    private final PostgresService postgresService;

    /**
     * Метод-consumer для работы с топиком {@link KafkaTopicConstant#DEVICE_ID}
     * Сохраняет информацию об IoT устройстве в Postgres DB
     * Если сохранение неуспешное, отправляем информацию об IoT устройстве в {@link KafkaTopicConstant#DLT}
     * @param iotDevice {@link DeviceId} информация об IoT устройстве
     * @param acknowledgment {@link Acknowledgment}
     */
    @KafkaListener(topics = KafkaTopicConstant.DEVICE_ID, groupId = "${spring.kafka.consumer.group-id}")
    public void consumeDevice(final DeviceId iotDevice, final Acknowledgment acknowledgment) {
        Device device = deviceMapper.toEntity(iotDevice);
        postgresService.upsertDevice(device);
        acknowledgment.acknowledge();
    }
}
