package net.iotplatform.devicecollector.environment.config.testcontainer.container;

import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.containers.wait.strategy.Wait;

import java.util.List;

import static net.iotplatform.devicecollector.environment.config.testcontainer.container.util.Setting.GLOBAL_NETWORK;

public class PostgreSQLShard1ReplicaTestContainer {

    public static final PostgreSQLContainer<?> shard1Replica;

    static {
        shard1Replica = new PostgreSQLContainer<>("postgres:15-alpine")
                .dependsOn(PostgreSQLShard1MasterTestContainer.shard1Master)
                .withNetworkAliases("postgres-devices-2-replica")
                .withNetwork(GLOBAL_NETWORK)
                .withExposedPorts(5432)
                .withCreateContainerCmdModifier(cmd -> cmd.withUser("postgres"))
                .withUsername("demo_devices_user")
                .withPassword("demo_devices_pass")
                .withEnv("PGUSER","replicator")
                .withEnv("PGPASSWORD","replicator_password")
                .waitingFor(Wait.forSuccessfulCommand("pg_isready -U demo_devices_user -d device-db-02"))
                .withCommand(
                        "bash", "-c",
                        """
                        until pg_basebackup --pgdata=/var/lib/postgresql/data -R \
                            --slot=replication_slot \
                            --host=postgres-devices-2-primary \
                            --port=5432; do
                        echo 'Waiting for primary to connect...'
                        sleep 1s
                        done
                        echo 'Backup done, starting replica...'
                        chmod 0700 /var/lib/postgresql/data
                        exec postgres
                        """
                );
        shard1Replica.setPortBindings(List.of("5435:5432"));
    }
}
