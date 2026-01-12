package net.iotplatform.devicecollector.spec.unit.shard;

import org.apache.shardingsphere.infra.util.yaml.YamlEngine;
import org.apache.shardingsphere.infra.yaml.config.pojo.YamlRootConfiguration;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.IOException;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class ShardingConfigTest {


    @Test
    @DisplayName("Check correct yaml config format")
    public void givenYamlConfig_whenUnmarhalConfig_configIsCorrect() throws IOException {
        YamlRootConfiguration rootConfig = YamlEngine.unmarshal(
                new File("src/main/resources/sharding-config.yaml"), YamlRootConfiguration.class
        );
        Map<String, Map<String, Object>> dataSources = rootConfig.getDataSources();
        assertTrue(dataSources.containsKey("shard0"));
        assertTrue(dataSources.containsKey("shard1"));
        assertTrue(dataSources.containsKey("shard0_replica"));
        assertTrue(dataSources.containsKey("shard1_replica"));
    }
}
