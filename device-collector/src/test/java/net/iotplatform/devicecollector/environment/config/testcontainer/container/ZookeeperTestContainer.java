package net.iotplatform.devicecollector.environment.config.testcontainer.container;

import org.testcontainers.containers.GenericContainer;
import org.testcontainers.utility.DockerImageName;

import java.time.Duration;

import static net.iotplatform.devicecollector.environment.config.testcontainer.container.util.Setting.GLOBAL_NETWORK;

public class ZookeeperTestContainer {

    public static final GenericContainer<?> zookeeperTestContainer;

    static {
        zookeeperTestContainer = new GenericContainer<>(
                DockerImageName.parse("confluentinc/cp-zookeeper:7.5.0"))
                .withNetworkAliases("zookeeper")
                .withNetwork(GLOBAL_NETWORK)
                .withExposedPorts(2181)
                .withEnv("ZOOKEEPER_CLIENT_PORT", "2181")
                .withStartupTimeout(Duration.ofMinutes(2));
    }
}
