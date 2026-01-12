package net.iotplatform.devicecollector.spec.support;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.ComponentScan;

@TestConfiguration(proxyBeanMethods = false)
@ComponentScan(basePackages = "net.iotplatform.devicecollector.environment.config.testcontainer")
public class TestSupportConfig {
}
