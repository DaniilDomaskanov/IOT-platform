package net.iotplatform.eventscollector.spec.unit.service;

import com.fasterxml.jackson.core.type.TypeReference;
import net.iotplatform.avro.DeviceEvent;
import net.iotplatform.eventscollector.model.entity.CassandraDeviceEvent;
import net.iotplatform.eventscollector.model.mapper.CassandraMapper;
import net.iotplatform.eventscollector.repository.DeviceEventRepository;
import net.iotplatform.eventscollector.service.CassandraService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.test.StepVerifier;

import java.util.List;

import static net.iotplatform.eventscollector.util.JsonUtil.parseToList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class CassandraServiceTest {

    private final String pathToJsonWithExpectedRequest = "static/device/device-events.json";
    private final String pathToJsonWithExpectedCassandraEvents = "static/cassandra-mapper/cassandra-device-events.json";
    private final List<DeviceEvent> expectedDeviceEvents =
            parseToList(pathToJsonWithExpectedRequest, new TypeReference<List<DeviceEvent>>() {});
    private final List<CassandraDeviceEvent> expectedCassandraDeviceEvents =
            parseToList(pathToJsonWithExpectedCassandraEvents, new TypeReference<List<CassandraDeviceEvent>>() {});

    @Mock
    private CassandraMapper cassandraMapper;

    @Mock
    private DeviceEventRepository deviceEventRepository;

    @InjectMocks
    private CassandraService cassandraService;

    @Test
    @DisplayName("Test save device events functionality")
    public void givenDeviceEvents_whenSaveAll_thenDeviceEventsCreated() {
        //given
        Flux<CassandraDeviceEvent> expectedFlux = Flux.fromIterable(expectedCassandraDeviceEvents);
        //when
        when(cassandraMapper.toCassandraEvents(eq(expectedDeviceEvents)))
                .thenReturn(expectedCassandraDeviceEvents);
        when(deviceEventRepository.saveAll(eq(expectedCassandraDeviceEvents))).thenReturn(expectedFlux);
        Flux<CassandraDeviceEvent> actual = cassandraService.saveDeviceEvents(expectedDeviceEvents);
        //then
        StepVerifier.create(actual)
                .expectNextCount(2)
                .verifyComplete();
        verify(cassandraMapper).toCassandraEvents(expectedDeviceEvents);
        verify(deviceEventRepository).saveAll(expectedCassandraDeviceEvents);
    }


    @Test
    @DisplayName("Test save empty device events functionality")
    void givenEmptyDeviceEvents_whenSaveAll_ShouldReturnEmptyFlux() {
        // Arrange
        List<DeviceEvent> expectedDeviceEvents = List.of();
        List<CassandraDeviceEvent> expectedCassandraEvents = List.of();
        Flux<CassandraDeviceEvent> expectedFlux = Flux.empty();

        when(cassandraMapper.toCassandraEvents(eq(expectedDeviceEvents))).thenReturn(expectedCassandraEvents);
        when(deviceEventRepository.saveAll(eq(expectedCassandraEvents))).thenReturn(expectedFlux);

        // Act
        Flux<CassandraDeviceEvent> result = cassandraService.saveDeviceEvents(expectedDeviceEvents);

        // Assert
        StepVerifier.create(result)
                .verifyComplete();

        verify(cassandraMapper).toCassandraEvents(expectedDeviceEvents);
        verify(deviceEventRepository).saveAll(expectedCassandraEvents);
    }
}
