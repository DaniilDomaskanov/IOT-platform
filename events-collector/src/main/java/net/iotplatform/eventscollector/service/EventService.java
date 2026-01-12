package net.iotplatform.eventscollector.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.iotplatform.avro.DeviceEvent;
import net.iotplatform.eventscollector.model.constant.KafkaTopicConstant;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Сервис для работы с событиями {@link DeviceEvent} из топика {@link KafkaTopicConstant#EVENTS}
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EventService {

    private final DeviceService deviceService;
    private final CassandraService cassandraService;

    /**
     * Метод-consumer для работы с топиком {@link KafkaTopicConstant#EVENTS}
     * Сохраняет события IoT устройств в Cassandra DB и если сохранение успешное
     * то отправляет список событий на {@link DeviceService}
     @param deviceEvents {@link List} {@link DeviceEvent} список событий IoT устройств
     */
    @KafkaListener(topics = KafkaTopicConstant.EVENTS, groupId = "${spring.kafka.consumer.group-id}")
    public void consumeDeviceEvent(final List<DeviceEvent> deviceEvents) {
        cassandraService.saveDeviceEvents(deviceEvents)
                .doOnComplete(() -> deviceService.sendUniqueDeviceId(deviceEvents))
                .doOnError(throwable -> log.info("Exception during saving in cassandra Db, {}",
                        throwable.getLocalizedMessage()))
                .subscribe();
    }
}
