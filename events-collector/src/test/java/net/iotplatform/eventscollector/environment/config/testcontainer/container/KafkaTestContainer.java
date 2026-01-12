package net.iotplatform.eventscollector.environment.config.testcontainer.container;

import org.testcontainers.containers.GenericContainer;
import org.testcontainers.utility.DockerImageName;

import java.time.Duration;
import java.util.List;

import static net.iotplatform.eventscollector.environment.config.testcontainer.container.util.Setting.GLOBAL_NETWORK;

public class KafkaTestContainer {

    public static final GenericContainer<?> kafkaTestContainer;

    static {
        kafkaTestContainer = new GenericContainer<>(DockerImageName.parse("confluentinc/cp-kafka:7.5.0"))
                .dependsOn(ZookeeperTestContainer.zookeeperTestContainer)
                .withExposedPorts(9092)
                .withNetworkAliases("kafka1")
                .withEnv("KAFKA_BROKER_ID", "1")
                .withEnv("KAFKA_ZOOKEEPER_CONNECT", "zookeeper:2181")
                .withEnv("KAFKA_LISTENER_SECURITY_PROTOCOL_MAP", "PLAINTEXT:PLAINTEXT,PLAINTEXT_HOST:PLAINTEXT")
                .withEnv("KAFKA_OFFSETS_TOPIC_REPLICATION_FACTOR", "1")
                .withEnv("KAFKA_ADVERTISED_LISTENERS", "PLAINTEXT://kafka1:29092,PLAINTEXT_HOST://localhost:9092")
                .withStartupTimeout(Duration.ofMinutes(2))
                .withNetwork(GLOBAL_NETWORK);
        kafkaTestContainer.setPortBindings(List.of("9092:9092"));
    }


}
