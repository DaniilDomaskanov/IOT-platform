package net.iotplatform.eventscollector.spec.unit.service;

import com.fasterxml.jackson.core.type.TypeReference;
import net.iotplatform.avro.DeviceEvent;
import net.iotplatform.eventscollector.model.entity.CassandraDeviceEvent;
import net.iotplatform.eventscollector.service.CassandraService;
import net.iotplatform.eventscollector.service.DeviceService;
import net.iotplatform.eventscollector.service.EventService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;

import java.util.Arrays;
import java.util.List;

import static net.iotplatform.eventscollector.util.JsonUtil.parseToList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class EventServiceTest {

    private final String pathToJsonWithExpectedRequest = "static/device/device-events.json";
    private final String pathToJsonWithExpectedCassandraEvents = "static/cassandra-mapper/cassandra-device-events.json";
    private final List<DeviceEvent> expectedDeviceEvents =
            parseToList(pathToJsonWithExpectedRequest, new TypeReference<List<DeviceEvent>>() {});
    private final List<CassandraDeviceEvent> expectedCassandraDeviceEvents =
            parseToList(pathToJsonWithExpectedCassandraEvents, new TypeReference<List<CassandraDeviceEvent>>() {});

    @Mock
    private DeviceService deviceService;

    @Mock
    private CassandraService cassandraService;

    @InjectMocks
    private EventService eventService;

    @Test
    public void consumeDeviceEvent_ShouldSaveEventsAndSendDeviceIdsOnSuccess() {
        //given
        Flux<CassandraDeviceEvent> saveFlux = Flux.fromIterable(expectedCassandraDeviceEvents);

        //when
        when(cassandraService.saveDeviceEvents(eq(expectedDeviceEvents))).thenReturn(saveFlux);
        eventService.consumeDeviceEvent(expectedDeviceEvents);

        //then
        verify(cassandraService).saveDeviceEvents(expectedDeviceEvents);
        verify(deviceService, timeout(1000)).sendUniqueDeviceId(expectedDeviceEvents);
    }

    @Test
    public void consumeDeviceEvent_WithEmptyList_ShouldCallBothServices() {
        //given
        List<DeviceEvent> deviceEvents = List.of();
        Flux<CassandraDeviceEvent> saveFlux = Flux.empty();

        //when
        when(cassandraService.saveDeviceEvents(deviceEvents)).thenReturn(saveFlux);
        eventService.consumeDeviceEvent(deviceEvents);

        //then
        verify(cassandraService).saveDeviceEvents(deviceEvents);
        verify(deviceService, timeout(1000)).sendUniqueDeviceId(deviceEvents);
    }

    @Test
    void consumeDeviceEvent_WhenSaveFails_ShouldLogErrorAndNotSendDeviceIds() {
        //given
        List<DeviceEvent> deviceEvents = Arrays.asList(
                new DeviceEvent("event1", "device1",
                        133213L, "Android", "Payload")
        );
        RuntimeException saveException = new RuntimeException("Database error");
        Flux<CassandraDeviceEvent> errorFlux = Flux.error(saveException);

        //when
        when(cassandraService.saveDeviceEvents(deviceEvents)).thenReturn(errorFlux);
        eventService.consumeDeviceEvent(deviceEvents);

        //then
        verify(cassandraService).saveDeviceEvents(deviceEvents);
        verify(deviceService, never()).sendUniqueDeviceId(anyList());
    }
}

