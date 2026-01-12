package net.iotplatform.eventscollector.util;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import java.util.concurrent.TimeUnit;

@Configuration
public class TestConfig {

    /**
     * Конфигурация дефолтного {@link ObjectMapper} для приложения, в котором зарегистрированные модули из pom
     *
     * @return {@link ObjectMapper}
     */
    @Bean
    public static ObjectMapper getDefaultObjectMapper() {

        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
        objectMapper.findAndRegisterModules();

        return objectMapper;
    }

    /**
     * Конфигурация дефолтного {@link Caffeine} кэша для приложения
     * @return {@link Caffeine}
     */
    @Bean
    @Primary
    public static Cache<String, Boolean> getDefaultCache() {
        return Caffeine.newBuilder()
                .maximumSize(1000)
                .expireAfterWrite(5, TimeUnit.MINUTES)
                .build();
    }
}

