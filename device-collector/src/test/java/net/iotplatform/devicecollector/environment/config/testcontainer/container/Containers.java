package net.iotplatform.devicecollector.environment.config.testcontainer.container;

import lombok.experimental.UtilityClass;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.PostgreSQLContainer;

@UtilityClass
public class Containers {

    public static PostgreSQLContainer<?> shard0Master = PostgreSQLShard0MasterTestContainer.shard0Master;
    public static PostgreSQLContainer<?> shard0Replica = PostgreSQLShard0ReplicaTestContainer.shard0Replica;

    public static PostgreSQLContainer<?> shard1Master = PostgreSQLShard1MasterTestContainer.shard1Master;
    public static PostgreSQLContainer<?> shard1Replica = PostgreSQLShard1ReplicaTestContainer.shard1Replica;

    public static GenericContainer<?> schemaRegistry = SchemaRegistryTestContainer.schemaRegistryTestContainer;
    public static GenericContainer<?> kafka = KafkaTestContainer.kafkaTestContainer;
    public static GenericContainer<?> zookeeper = ZookeeperTestContainer.zookeeperTestContainer;


    public static void run() {
        zookeeper.start();
        kafka.start();
        schemaRegistry.start();
        shard0Master.start();
        shard0Replica.start();
        shard1Master.start();
        shard1Replica.start();
    }
}
