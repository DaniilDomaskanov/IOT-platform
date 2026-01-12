package net.iotplatform.eventscollector.environment.config.testcontainer.container;

import net.iotplatform.eventscollector.environment.config.testcontainer.container.util.Setting;
import org.testcontainers.cassandra.CassandraContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.utility.DockerImageName;
import org.testcontainers.utility.MountableFile;

import static net.iotplatform.eventscollector.environment.config.testcontainer.container.util.Setting.GLOBAL_NETWORK;

public class CassandraLoadKeyspaceTestContainer {

    public static final CassandraContainer cassandraTestContainer;

    static {
        cassandraTestContainer = new CassandraContainer(DockerImageName.parse("cassandra:4.1.3"))
                .dependsOn(CassandraTestContainer.cassandraTestContainer)
                .withNetwork(GLOBAL_NETWORK)
                .withCopyFileToContainer(MountableFile.forHostPath(Setting.cassandraInitPath()),"/schema.cql")
                .withCommand(
                        "/bin/bash",
                        "-c",
                        "echo 'loading cassandra-1 keyspace' && cqlsh cassandra-1 -f /schema.cql"
                ).waitingFor(Wait.defaultWaitStrategy());

    }
}