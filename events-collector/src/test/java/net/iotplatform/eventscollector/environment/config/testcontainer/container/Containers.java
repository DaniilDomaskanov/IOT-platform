package net.iotplatform.eventscollector.environment.config.testcontainer.container;

import lombok.experimental.UtilityClass;
import org.testcontainers.cassandra.CassandraContainer;
import org.testcontainers.containers.GenericContainer;

@UtilityClass
public class Containers {

    public static CassandraContainer cassandra = CassandraTestContainer.cassandraTestContainer;
    public static CassandraContainer cassandraLoadKeyspace = CassandraLoadKeyspaceTestContainer.cassandraTestContainer;
    public static GenericContainer<?> schemaRegistry = SchemaRegistryTestContainer.schemaRegistryTestContainer;
    public static GenericContainer<?> kafka = KafkaTestContainer.kafkaTestContainer;
    public static GenericContainer<?> zookeeper = ZookeeperTestContainer.zookeeperTestContainer;


    public static void run() {
        zookeeper.start();
        kafka.start();
        schemaRegistry.start();
        cassandra.start();
        cassandraLoadKeyspace.start();
    }
}
