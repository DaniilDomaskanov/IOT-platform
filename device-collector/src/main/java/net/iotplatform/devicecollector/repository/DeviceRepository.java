package net.iotplatform.devicecollector.repository;

import net.iotplatform.devicecollector.model.entity.Device;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigInteger;

/**
 * Репозиторий для работы с entity сущностью {@link Device}
 */
public interface DeviceRepository extends JpaRepository<Device, String> {

    @Modifying
    @Query(value = """
    INSERT INTO devices (device_id, device_type, created_at, meta)
    VALUES (:deviceId, :deviceType, :createdAt, :meta)
    ON CONFLICT (device_id)
    DO UPDATE SET device_type = EXCLUDED.device_type, created_at = EXCLUDED.created_at, meta = EXCLUDED.meta
    """, nativeQuery = true)
    void upsertDevice(@Param(value = "deviceId") String deviceId,
                      @Param(value = "deviceType") String deviceType,
                      @Param(value = "createdAt") BigInteger created_at,
                      @Param(value = "meta") String meta);

}
