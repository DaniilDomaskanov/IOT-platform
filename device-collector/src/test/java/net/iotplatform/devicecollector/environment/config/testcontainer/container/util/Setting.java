package net.iotplatform.devicecollector.environment.config.testcontainer.container.util;

import org.testcontainers.containers.Network;

import java.io.File;
import java.nio.file.Path;

public class Setting {

    public static final Network GLOBAL_NETWORK = Network.newNetwork();
    public static final String CLASS_PATH = Path.of("").toAbsolutePath().toString();
    public static final File PROJECT_ROOT = new File(CLASS_PATH);


    public static Path postgresInitPath() {
        return Path.of(toAbsolute()).resolve("src/test/resources/device_collector_schema.sql");
    }

    private static String toAbsolute() {
        return Setting.PROJECT_ROOT.toPath().toAbsolutePath().toString();
    }
}
