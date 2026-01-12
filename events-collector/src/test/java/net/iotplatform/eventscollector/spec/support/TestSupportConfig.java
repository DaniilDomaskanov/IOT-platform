package net.iotplatform.eventscollector.spec.support;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.ComponentScan;

@TestConfiguration(proxyBeanMethods = false)
@ComponentScan(basePackages = "net.iotplatform.eventscollector.environment.config.testcontainer")
public class TestSupportConfig {
}
