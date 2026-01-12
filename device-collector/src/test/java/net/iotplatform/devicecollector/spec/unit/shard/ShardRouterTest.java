package net.iotplatform.devicecollector.spec.unit.shard;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ShardRouterTest {

    private String shardRouter(String deviceId) {
        int shardIndex = Math.abs(deviceId.hashCode()) % 2;
        return "shard" + shardIndex;
    }

    @Test
    @DisplayName("Check sharding algorithm determination")
    public void givenDeviceId_whenShardAlgorithmExecute_chooseCorrectShard() {
        assertEquals("shard0", shardRouter("A001"));
        assertEquals("shard1", shardRouter("test1"));
        assertEquals("shard0", shardRouter("C003"));

        assertEquals(shardRouter("A001"), shardRouter("A001"));
    }

    @Test
    public void testEvenDistribution() {
        int total = 10000;
        int shard0 = 0;
        int shard1 = 0;

        for (int i = 0; i < total; i++) {
            String id = "device-" + i;
            if (shardRouter(id).equals("shard0")) {
                shard0++;
            }
            else {
                shard1++;
            }
        }

        double ratio = (double) shard0 / total;
        System.out.printf("shard0=%d shard1=%d (ratio=%.2f)%n", shard0, shard1, ratio);

        assertTrue(ratio > 0.4 && ratio < 0.6, "Shard distribution not balanced enough");
    }
}
