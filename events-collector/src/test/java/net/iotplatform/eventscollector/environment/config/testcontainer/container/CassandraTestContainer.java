package net.iotplatform.eventscollector.environment.config.testcontainer.container;

import org.testcontainers.cassandra.CassandraContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.utility.DockerImageName;

import static net.iotplatform.eventscollector.environment.config.testcontainer.container.util.Setting.GLOBAL_NETWORK;

public class CassandraTestContainer {

    public static final CassandraContainer cassandraTestContainer;

    static {
        cassandraTestContainer = new CassandraContainer(DockerImageName.parse("cassandra:4.1.3"))
                .withNetworkAliases("cassandra-1")
                .withExposedPorts(9042)
                .withEnv("CASSANDRA_START_RPC", "true")
                .withEnv("CASSANDRA_RPC_ADDRESS", "0.0.0.0")
                .withEnv("CASSANDRA_CLUSTER_NAME", "iot_cassandra_cluster")
                .withEnv("CASSANDRA_DATACENTER_NAME", "iot_cassandra_datacenter")
                .withEnv("CASSANDRA_LISTEN_ADDRESS", "auto")
                .withEnv("CASSANDRA_ENDPOINT_SNITCH", "GossipingPropertyFileSnitch")
                .withNetwork(GLOBAL_NETWORK)
                .waitingFor(Wait.forSuccessfulCommand("nodetool status && cqlsh -e 'DESCRIBE keyspaces'"));
    }
}