package net.iotplatform.devicecollector.service;

import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.iotplatform.devicecollector.model.entity.Device;
import net.iotplatform.devicecollector.repository.DeviceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Сервис для работы с шардированной Postgres DB
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PostgresService {

    private final DeviceRepository deviceRepository;

    /**
     * Метод сохранения {@link Device} в шардированную Postgres DB
     * Использует идемпотентную операцию upsert
     * @param device {@link Device} информация об устройстве
     */
    @Transactional
    public void upsertDevice(final Device device) {
        log.info("Saving device {} to pg database", device);
        deviceRepository.upsertDevice(
                device.getDeviceId(),
                device.getDeviceType(),
                device.getCreatedAt(),
                device.getMeta());
    }

}
