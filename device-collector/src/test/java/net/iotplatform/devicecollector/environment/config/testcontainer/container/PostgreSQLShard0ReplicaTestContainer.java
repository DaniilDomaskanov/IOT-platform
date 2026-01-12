package net.iotplatform.devicecollector.environment.config.testcontainer.container;


import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.containers.wait.strategy.Wait;

import java.util.List;

import static net.iotplatform.devicecollector.environment.config.testcontainer.container.util.Setting.GLOBAL_NETWORK;

public class PostgreSQLShard0ReplicaTestContainer {

    public static final PostgreSQLContainer<?> shard0Replica;

    static {
        shard0Replica = new PostgreSQLContainer<>("postgres:15-alpine")
                .dependsOn(PostgreSQLShard0MasterTestContainer.shard0Master)
                .withNetwork(GLOBAL_NETWORK)
                .withNetworkAliases("postgres-devices-1-replica")
                .withCreateContainerCmdModifier(cmd -> cmd.withUser("postgres"))
                .withExposedPorts(5432)
                .withUsername("demo_devices_user")
                .withPassword("demo_devices_pass")
                .withEnv("PGUSER","replicator")
                .withEnv("PGPASSWORD","replicator_password")
                .waitingFor(Wait.forSuccessfulCommand("pg_isready -U demo_devices_user -d device-db-01"))
                .withCommand(
                        "bash", "-c",
                        """
                        until pg_basebackup --pgdata=/var/lib/postgresql/data -R \
                            --slot=replication_slot \
                            --host=postgres-devices-1-primary \
                            --port=5432; do
                        echo 'Waiting for primary to connect...'
                        sleep 1s
                        done
                        echo 'Backup done, starting replica...'
                        chmod 0700 /var/lib/postgresql/data
                        exec postgres
                        """
                );
        shard0Replica.setPortBindings(List.of("5433:5432"));
    }
}
