package net.iotplatform.devicecollector.spec.unit.mapper;

import com.fasterxml.jackson.core.JsonProcessingException;
import net.iotplatform.avro.v2.DeviceId;
import net.iotplatform.devicecollector.model.entity.Device;
import net.iotplatform.devicecollector.model.mapper.DeviceMapper;
import net.iotplatform.devicecollector.model.mapper.DeviceMapperImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static net.iotplatform.devicecollector.util.JsonUtil.parseToClass;
import static net.iotplatform.devicecollector.util.TestConfig.getDefaultObjectMapper;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class DeviceMapperTest {

    private final DeviceMapper mapper = new DeviceMapperImpl();

    private final String pathToJsonWithExpectedRequest = "static/device-mapper/postgres-device.json";

    private final Device expectedPostgresEvent =
            parseToClass(pathToJsonWithExpectedRequest, Device.class);

    @Test
    @DisplayName("Mapping to Postgres Device entity")
    void mapToPostgresDevice_checkAllFields() throws JsonProcessingException {
        //given
        DeviceId iotDevice = new DeviceId("device1",
                "Sensor", 23123211212L, "Meta information");
        //when
        Device actual = mapper.toEntity(iotDevice);

        //then
        assertNotNull(actual);
        assertEquals(getDefaultObjectMapper().writeValueAsString(expectedPostgresEvent),
                getDefaultObjectMapper().writeValueAsString(actual));
    }
}
