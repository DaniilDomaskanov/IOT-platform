package net.iotplatform.devicecollector.spec.integration.service;

import net.iotplatform.devicecollector.model.entity.Device;
import net.iotplatform.devicecollector.service.PostgresService;
import net.iotplatform.devicecollector.spec.integration.LifecycleSpecification;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigInteger;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import static net.iotplatform.devicecollector.environment.config.testcontainer.container.Containers.shard0Master;
import static net.iotplatform.devicecollector.environment.config.testcontainer.container.Containers.shard1Master;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ShardingIntegrationTest extends LifecycleSpecification {

    @Autowired
    private PostgresService postgresService;


    @Test
    @DisplayName("Saving two device in different shards")
    public void givenTwoDevices_whenSaveAll_SavedToCorrectShard() throws SQLException {
        //given
        Device device = new Device("test1", "sensor", BigInteger.ONE, "{\"info\":1}");
        Device device1 = new Device("A001", "cam", BigInteger.TEN, "{\"info\":2}");

        //when
        postgresService.upsertDevice(device);
        postgresService.upsertDevice(device1);

        //then
        try (Connection conn0 = DriverManager.getConnection(shard0Master.getJdbcUrl(), shard0Master.getUsername(),
                shard0Master.getPassword());
             Connection conn1 = DriverManager.getConnection(shard1Master.getJdbcUrl(), shard1Master.getUsername(),
                     shard1Master.getPassword())) {

            boolean existsInShard0 = recordExists(conn0, device1.getDeviceId());
            boolean existsInShard1 = recordExists(conn1, device.getDeviceId());

            assertTrue(existsInShard0);
            assertTrue(existsInShard1);
        }
    }


    private boolean recordExists(Connection conn, String deviceId) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM public.devices WHERE " +
                "device_id = ?")) {
            ps.setString(1, deviceId);
            ResultSet rs = ps.executeQuery();
            rs.next();
            return rs.getInt(1) > 0;
        }
    }
}
