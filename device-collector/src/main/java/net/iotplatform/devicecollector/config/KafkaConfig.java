package net.iotplatform.devicecollector.config;

import lombok.extern.slf4j.Slf4j;
import net.iotplatform.avro.v2.DeviceId;
import net.iotplatform.devicecollector.metric.ErrorDeviceProcessedMetric;

import net.iotplatform.devicecollector.model.constant.KafkaTopicConstant;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.common.TopicPartition;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.ContainerProperties;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.kafka.support.ExponentialBackOffWithMaxRetries;

@Configuration
@Slf4j
public class KafkaConfig {

    @Value("${retry.initialInterval}")
    private int initialInterval;
    @Value("${retry.multiplier}")
    private double retryMultiplier;
    @Value("${retry.maxInterval}")
    private int maxInterval;

    @Bean
    public DeadLetterPublishingRecoverer deadLetterPublishingRecoverer(
            KafkaTemplate<String, DeviceId> template,
            ErrorDeviceProcessedMetric errorDeviceProcessedMetric) {

        return new DeadLetterPublishingRecoverer(template,
                (record, ex) -> new TopicPartition(KafkaTopicConstant.DLT, record.partition())) {

            @Override
            public void accept(ConsumerRecord<?, ?> record, Exception exception) {
                try {
                    super.accept(record, exception);
                    errorDeviceProcessedMetric.incrementErrorDevice();
                } catch (Exception e) {
                    log.error("Failed to publish record {} to DLT", record, e);
                }
            }
        };
    }

    @Bean
    public DefaultErrorHandler defaultErrorHandler(DeadLetterPublishingRecoverer recoverer) {
        ExponentialBackOffWithMaxRetries backOff = new ExponentialBackOffWithMaxRetries(3);
        backOff.setInitialInterval(initialInterval);
        backOff.setMultiplier(retryMultiplier);
        backOff.setMaxInterval(maxInterval);

        DefaultErrorHandler errorHandler = new DefaultErrorHandler(recoverer, backOff);

        errorHandler.setRetryListeners((record, ex, attempt) ->
                log.info("Retry {} for record {} (error: {})\n", attempt, record.value(), ex.getCause().getMessage())
        );

        return errorHandler;
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, DeviceId> kafkaListenerContainerFactory(
            ConsumerFactory<String, DeviceId> consumerFactory,
            DefaultErrorHandler errorHandler) {

        ConcurrentKafkaListenerContainerFactory<String, DeviceId> factory =
                new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(consumerFactory);
        factory.setCommonErrorHandler(errorHandler);

        factory.getContainerProperties()
                .setAckMode(ContainerProperties.AckMode.MANUAL_IMMEDIATE);

        return factory;
    }
}
