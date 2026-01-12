package net.iotplatform.eventscollector.spec.integration;

import net.iotplatform.eventscollector.EventsCollectorApplication;
import net.iotplatform.eventscollector.environment.config.testcontainer.container.CassandraTestContainer;
import net.iotplatform.eventscollector.environment.config.testcontainer.container.Containers;
import net.iotplatform.eventscollector.environment.config.testcontainer.container.KafkaTestContainer;
import net.iotplatform.eventscollector.environment.config.testcontainer.container.SchemaRegistryTestContainer;
import net.iotplatform.eventscollector.spec.support.TestSupportConfig;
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
        classes = {EventsCollectorApplication.class,
                TestSupportConfig.class})
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
@ActiveProfiles("test")
public class LifecycleSpecification {

    static {
        Containers.run();
    }

    @DynamicPropertySource
    static void registerProps(DynamicPropertyRegistry r) {
        //сassandra props 127.0.0.1:9042
        final String cassandraBase = CassandraTestContainer.cassandraTestContainer.getContactPoint()
                .getAddress().getHostAddress() + ":" + CassandraTestContainer.cassandraTestContainer.getContactPoint().getPort();
        r.add("spring.cassandra.username", CassandraTestContainer.cassandraTestContainer::getUsername);
        r.add("spring.cassandra.password", CassandraTestContainer.cassandraTestContainer::getPassword);
        r.add("spring.cassandra.contact-points", () -> cassandraBase);
        r.add("spring.cassandra.local-datacenter", CassandraTestContainer.cassandraTestContainer::getLocalDatacenter);
        r.add("spring.cassandra.keyspace-name", () -> "events_collector");
        //kafka props
        final String schemaRegistryBase = "http://" +
                SchemaRegistryTestContainer.schemaRegistryTestContainer.getHost() + ":" +
                SchemaRegistryTestContainer.schemaRegistryTestContainer.getMappedPort(8081);
        final String kafkaBase = KafkaTestContainer.kafkaTestContainer.getHost() + ":" +
                KafkaTestContainer.kafkaTestContainer.getMappedPort(9092);
        r.add("spring.kafka.bootstrap-servers", () -> kafkaBase);
        r.add("spring.kafka.properties.schema.registry.url", () -> schemaRegistryBase);
        r.add("spring.kafka.listener.type", () -> "batch");
        r.add("spring.kafka.consumer.group-id", () -> "events-collector");
        r.add("spring.kafka.consumer.max-poll-records", () -> "1000");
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
    }
}
