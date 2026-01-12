package net.iotplatform.devicecollector.environment.config.testcontainer.container;

import net.iotplatform.devicecollector.environment.config.testcontainer.container.util.Setting;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.utility.MountableFile;

import java.util.List;

import static net.iotplatform.devicecollector.environment.config.testcontainer.container.util.Setting.GLOBAL_NETWORK;

public class PostgreSQLShard0MasterTestContainer {

    public static final PostgreSQLContainer<?> shard0Master;

    static {
        shard0Master = new PostgreSQLContainer<>("postgres:15-alpine")
                .withNetworkAliases("postgres-devices-1-primary")
                .withNetwork(GLOBAL_NETWORK)
                .withExposedPorts(5432)
                .withCopyFileToContainer(MountableFile.forHostPath(Setting.postgresInitPath()),
                        "/docker-entrypoint-initdb.d/init.sql")
                .withDatabaseName("device-db-01")
                .withUsername("demo_devices_user")
                .withPassword("demo_devices_pass")
                .withEnv("POSTGRES_HOST_AUTH_METHOD", "\"scram-sha-256\nhost replication all 0.0.0.0/0 md5\"")
                .withEnv("POSTGRES_INITDB_ARGS", "\"--auth-host=scram-sha-256\"")
                .waitingFor(Wait.forSuccessfulCommand("pg_isready -U demo_devices_user -d device-db-01"))
                .withCommand(
                        "postgres",
                        "-c", "wal_level=replica",
                        "-c", "hot_standby=on",
                        "-c", "max_wal_senders=10",
                        "-c", "max_replication_slots=10",
                        "-c", "hot_standby_feedback=on"
                );
        shard0Master.setPortBindings(List.of("5432:5432"));
    }
}
