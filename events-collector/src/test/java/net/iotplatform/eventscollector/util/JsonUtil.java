package net.iotplatform.eventscollector.util;


import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.core.io.ClassPathResource;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

import static net.iotplatform.eventscollector.util.TestConfig.getDefaultObjectMapper;

/**
 * Утилитарный класс для работы с json-файлами ресурсов для тестов
 */

public class JsonUtil {

    private JsonUtil() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    /**
     * Маппинг строки в целевой объект
     *
     * @param pathToJsonResource путь до json
     * @param clazz              java класс, к которому преобразуем
     * @param <T>                тип структуры, к которой преобразуем
     * @return java-объект
     */
    public static <T> T parseToClass(final String pathToJsonResource, Class<T> clazz) {

        try {
            InputStream json = new ClassPathResource(pathToJsonResource).getInputStream();

            return getDefaultObjectMapper().readValue(json, clazz);
        } catch (IOException e) {
            throw new RuntimeException("Ошибка при преобразовании JSON в объект: " + e.getMessage(), e);
        }
    }

    public static <T> T parseToClass(final String pathToJsonResource, Class<T> clazz, ObjectMapper objectMapper) {

        try {
            InputStream json = new ClassPathResource(pathToJsonResource).getInputStream();

            return objectMapper.readValue(json, clazz);
        } catch (IOException e) {
            throw new RuntimeException("Ошибка при преобразовании JSON в объект: " + e.getMessage(), e);
        }
    }

    /**
     * Маппинг строки в {@link List} целевых объектов
     *
     * @param pathToJsonResource путь до json с массивом объектов
     * @param reference          ссылка на требуемый объект
     * @param <T>                тип структуры, к которой преобразуем
     * @return {@link List} java-объект
     */
    public static <T> List<T> parseToList(final String pathToJsonResource, TypeReference<List<T>> reference) {

        try {
            InputStream json = new ClassPathResource(pathToJsonResource).getInputStream();

            return getDefaultObjectMapper().readValue(json, reference);
        } catch (IOException e) {
            throw new RuntimeException("Ошибка при преобразовании JSON с массивом в List объектов: "
                    + e.getMessage(), e);
        }
    }

}
