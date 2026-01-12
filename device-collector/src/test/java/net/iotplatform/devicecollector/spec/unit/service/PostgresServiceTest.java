package net.iotplatform.devicecollector.spec.unit.service;

import net.iotplatform.devicecollector.model.entity.Device;
import net.iotplatform.devicecollector.repository.DeviceRepository;
import net.iotplatform.devicecollector.service.PostgresService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigInteger;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;

@ExtendWith(MockitoExtension.class)
public class PostgresServiceTest {

    @Mock
    private DeviceRepository deviceRepository;

    @InjectMocks
    private PostgresService postgresService;

    @Test
    @DisplayName("Idempotent behavior upsertDevice check")
    public void givenDevice_upsertDevice_idempotentBehavior() {
        // given
        Device device = new Device();
        device.setDeviceId("abc123");
        device.setDeviceType("sensor");
        device.setCreatedAt(BigInteger.valueOf(System.currentTimeMillis()));
        device.setMeta("{\"version\":1}");

        //when
        postgresService.upsertDevice(device);

        //then
        verify(deviceRepository, times(1))
                .upsertDevice(eq("abc123"), eq("sensor"), any(), eq("{\"version\":1}"));

        //when
        postgresService.upsertDevice(device);

        //then
        verify(deviceRepository, times(2))
                .upsertDevice(eq("abc123"), eq("sensor"), any(), eq("{\"version\":1}"));

        verifyNoMoreInteractions(deviceRepository);
    }
}
