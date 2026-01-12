package net.iotplatform.devicecollector.spec.integration;

import net.iotplatform.devicecollector.DeviceCollectorApplication;
import net.iotplatform.devicecollector.environment.config.testcontainer.container.Containers;
import net.iotplatform.devicecollector.environment.config.testcontainer.container.KafkaTestContainer;
import net.iotplatform.devicecollector.environment.config.testcontainer.container.SchemaRegistryTestContainer;
import net.iotplatform.devicecollector.spec.support.TestSupportConfig;
import org.junit.jupiter.api.TestInstance;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.junit.jupiter.Testcontainers;

@Testcontainers
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@SpringBootTest(
        classes = {DeviceCollectorApplication.class,
                TestSupportConfig.class})
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
@ActiveProfiles("test")
public class LifecycleSpecification {

    static {
        Containers.run();
    }

    @DynamicPropertySource
    static void registerProps(DynamicPropertyRegistry r) {
        r.add("retry.initialInterval", () -> "1000");
        r.add("retry.multiplier", () -> "2.0");
        r.add("maxInterval", () -> "8000");
        r.add("spring.jpa.hibernate.ddl-auto", () -> "none");
        r.add("spring.jpa.show-sql", () -> "true");
        r.add("spring.datasource.driver-class-name",() -> "org.apache.shardingsphere.driver.ShardingSphereDriver");
        r.add("spring.datasource.url", () -> "jdbc:shardingsphere:classpath:sharding-config" +
                ".yaml?placeholder-type=environment");
        r.add("spring.jpa.properties.hibernate.dialect", () -> "org.hibernate.dialect.PostgreSQLDialect");
        final String schemaRegistryBase = "http://" +
                SchemaRegistryTestContainer.schemaRegistryTestContainer.getHost() + ":" +
                SchemaRegistryTestContainer.schemaRegistryTestContainer.getMappedPort(8081);
        final String kafkaBase = KafkaTestContainer.kafkaTestContainer.getHost() + ":" +
                KafkaTestContainer.kafkaTestContainer.getMappedPort(9092);
        r.add("spring.kafka.bootstrap-servers", () -> kafkaBase);
        r.add("spring.kafka.properties.schema.registry.url", () -> schemaRegistryBase);
        r.add("spring.kafka.consumer.group-id", () -> "device-collector");
        r.add("spring.kafka.consumer.value-deserializer",
                () -> "io.confluent.kafka.serializers.KafkaAvroDeserializer");
        r.add("spring.kafka.consumer.key-deserializer",
                () -> "org.apache.kafka.common.serialization.StringDeserializer");
        r.add("spring.kafka.consumer.properties.specific.avro.reader", () -> "true");
        r.add("spring.kafka.consumer.bootstrap-servers", () -> kafkaBase);
        r.add("spring.kafka.producer.value-serializer",
                () -> "io.confluent.kafka.serializers.KafkaAvroSerializer");
        r.add("spring.kafka.producer.key-serializer", () -> "org.apache.kafka.common.serialization.StringSerializer");
        r.add("spring.kafka.consumer.auto-offset-reset", () -> "earliest");
        r.add("spring.kafka.consumer.enable-auto-commit", () -> "false");
        r.add("spring.kafka.listener.ack-mode", () -> "manual");
    }
}
