package net.iotplatform.devicecollector.environment.config.testcontainer.container;

import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.utility.DockerImageName;

import java.time.Duration;

import static net.iotplatform.devicecollector.environment.config.testcontainer.container.util.Setting.GLOBAL_NETWORK;

public class SchemaRegistryTestContainer {


    public static final GenericContainer<?> schemaRegistryTestContainer;

    static {
        schemaRegistryTestContainer = new GenericContainer<>(DockerImageName.parse("confluentinc/cp-schema-registry:7.9.4"))
                .dependsOn(KafkaTestContainer.kafkaTestContainer, ZookeeperTestContainer.zookeeperTestContainer)
                .withNetwork(GLOBAL_NETWORK)
                .withExposedPorts(8081)
                .withEnv("SCHEMA_REGISTRY_KAFKASTORE_BOOTSTRAP_SERVERS", "PLAINTEXT://kafka1:29092")
                .withEnv("SCHEMA_REGISTRY_HOST_NAME", "schema-registry")
                .waitingFor(Wait.forHttp("/subjects").forStatusCode(200))
                .withStartupTimeout(Duration.ofMinutes(2));
    }
}
