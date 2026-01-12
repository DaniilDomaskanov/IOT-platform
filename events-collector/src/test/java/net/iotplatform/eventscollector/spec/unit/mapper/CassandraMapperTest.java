package net.iotplatform.eventscollector.spec.unit.mapper;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import net.iotplatform.avro.DeviceEvent;
import net.iotplatform.eventscollector.model.entity.CassandraDeviceEvent;
import net.iotplatform.eventscollector.model.mapper.CassandraMapper;
import net.iotplatform.eventscollector.model.mapper.CassandraMapperImpl;
import org.junit.jupiter.api.Test;

import java.util.List;

import static net.iotplatform.eventscollector.util.JsonUtil.parseToClass;
import static net.iotplatform.eventscollector.util.JsonUtil.parseToList;
import static net.iotplatform.eventscollector.util.TestConfig.getDefaultObjectMapper;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class CassandraMapperTest {

    private final CassandraMapper mapper = new CassandraMapperImpl();

    private final String pathToJsonWithExpectedRequest = "static/cassandra-mapper/cassandra-device-event.json";
    private final String pathToJsonWithExpectedListRequest = "static/cassandra-mapper/cassandra-device-events.json";

    private final CassandraDeviceEvent expectedCassandraEvent =
            parseToClass(pathToJsonWithExpectedRequest, CassandraDeviceEvent.class);
    private final List<CassandraDeviceEvent> expectedCassandraEvents =
            parseToList(pathToJsonWithExpectedListRequest, new TypeReference<List<CassandraDeviceEvent>>() {});

    @Test
    void mapToCassandraDeviceEvent_checkAllFields() throws JsonProcessingException {
        //given
        DeviceEvent deviceEvent = new DeviceEvent("device1IFDSFSFG",
                "device1", 11213L, "Android", "Running Os....");
        //when
        CassandraDeviceEvent actual = mapper.toCassandraDeviceEvent(deviceEvent);

        //then
        assertNotNull(actual);
        assertEquals(getDefaultObjectMapper().writeValueAsString(expectedCassandraEvent),
                getDefaultObjectMapper().writeValueAsString(actual));
    }

    @Test
    void mapToListCassandraDeviceEvent_checkAllLists() throws JsonProcessingException {
        //given
        DeviceEvent deviceEvent1 = new DeviceEvent("device1IFDSFSFG",
                "device1", 11213L, "Android", "Running Os....");
        DeviceEvent deviceEvent2 = new DeviceEvent("device1IFDSFFSD",
                "device1", 11215L,"Android", "Closing Dota 2");

        //when
        List<CassandraDeviceEvent> actual = mapper.toCassandraEvents(List.of(deviceEvent1, deviceEvent2));

        //then
        assertNotNull(actual);
        assertEquals(getDefaultObjectMapper().writeValueAsString(expectedCassandraEvents),
                getDefaultObjectMapper().writeValueAsString(actual));
    }
}
