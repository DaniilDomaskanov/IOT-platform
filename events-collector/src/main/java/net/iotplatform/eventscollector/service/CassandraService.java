package net.iotplatform.eventscollector.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.iotplatform.avro.DeviceEvent;
import net.iotplatform.eventscollector.model.entity.CassandraDeviceEvent;
import net.iotplatform.eventscollector.model.mapper.CassandraMapper;
import net.iotplatform.eventscollector.repository.DeviceEventRepository;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.util.List;

/**
 * Сервис для работы с Cassandra DB
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CassandraService {

    private final CassandraMapper cassandraMapper;
    private final DeviceEventRepository deviceEventRepository;

    /**
     * Метод сохранения {@link List} {@link DeviceEvent} в Cassandra Db
     * @param deviceEvents список событий устройства
     * @return {@link Flux} {@link CassandraDeviceEvent} stream с результатов выполнения операции сохранения
     */
    public Flux<CassandraDeviceEvent> saveDeviceEvents(final List<DeviceEvent> deviceEvents) {
        log.info("Saving device event to device_events_by_device table");
        List<CassandraDeviceEvent> events = cassandraMapper.toCassandraEvents(deviceEvents);
        return deviceEventRepository.saveAll(events);
    }
}
