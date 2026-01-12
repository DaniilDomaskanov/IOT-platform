package net.iotplatform.devicecollector.metric;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Component;

/**
 * Количество сообщений с ошибкой.
 * Инкрементировать при окончательном провале (отправке в DLT).
 */
@Component
public class ErrorDeviceProcessedMetric {

    public static final String ERROR_DEVICE_PROCESSED_METRIC = "device.processed.error";

    private final Counter counter;

    public ErrorDeviceProcessedMetric(MeterRegistry registry) {
        counter = Counter.builder(ERROR_DEVICE_PROCESSED_METRIC).register(registry);
    }

    /**
     * Метод увеличения счетчика ошибочных сообщений.
     */
    public void incrementErrorDevice() {
        counter.increment();
    }
}
