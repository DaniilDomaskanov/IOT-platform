package net.iotplatform.devicecollector.metric;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Component;

/**
 * Количество успешно обработанных сообщений.
 * Инкрементировать при успешной записи устройства в PostgresSQL
 */
@Component
public class SuccessDeviceProcessedMetric {

    public static final String SUCCESS_DEVICE_PROCESSED_METRIC = "device.processed.success";

    private final Counter counter;

    public SuccessDeviceProcessedMetric(MeterRegistry registry) {
        counter = Counter.builder(SUCCESS_DEVICE_PROCESSED_METRIC).register(registry);
    }

    /**
     * Метод увеличения успешно обработанных сообщений.
     */
    public void incrementSuccessDevice() {
        counter.increment();
    }
}
