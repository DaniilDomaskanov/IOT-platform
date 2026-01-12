package net.iotplatform.eventscollector.model.mapper;


import net.iotplatform.avro.DeviceEvent;
import net.iotplatform.eventscollector.model.entity.CassandraDeviceEvent;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.List;

import static org.mapstruct.MappingConstants.ComponentModel.SPRING;

@Mapper(componentModel = SPRING, unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface CassandraMapper {


    @Mapping(target = "type", source = "type")
    @Mapping(target = "deviceId", source = "deviceId")
    @Mapping(target = "eventId", source = "eventId")
    @Mapping(target = "payload", source = "payload")
    @Mapping(target = "timestamp", source = "timestamp")
    CassandraDeviceEvent toCassandraDeviceEvent(DeviceEvent deviceEvent);

    List<CassandraDeviceEvent> toCassandraEvents(List<DeviceEvent> deviceEvents);
}
