package net.iotplatform.devicecollector.aspect;

import lombok.RequiredArgsConstructor;
import net.iotplatform.devicecollector.metric.SuccessDeviceProcessedMetric;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import net.iotplatform.avro.v2.DeviceId;

/**
 * Аспект для метрики {@link SuccessDeviceProcessedMetric}
 */
@Aspect
@Component
@RequiredArgsConstructor
public class SuccessDeviceMetricAspect {

    private final SuccessDeviceProcessedMetric successDeviceProcessedMetric;

    /**
     * Метод, вызывающийся после удачного сохранения информации о {@link DeviceId} в бд
     */
    @AfterReturning("execution(public * net.iotplatform.devicecollector.service.PostgresService.upsertDevice(..))")
    public void afterUpsertDevice() {
        successDeviceProcessedMetric.incrementSuccessDevice();
    }
}
