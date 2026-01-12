package net.iotplatform.devicecollector.model.mapper;

import net.iotplatform.avro.v2.DeviceId;
import net.iotplatform.devicecollector.model.entity.Device;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import static org.mapstruct.MappingConstants.ComponentModel.SPRING;

/**
 * Маппер для avro схемы {@link DeviceId} в бд сущность {@link Device}
 */
@Mapper(componentModel = SPRING, unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface DeviceMapper {

    @Mapping(target = "deviceId", source = "deviceId")
    @Mapping(target = "createdAt", source = "createdAt")
    @Mapping(target = "deviceType", source = "deviceType")
    @Mapping(target = "meta", source = "meta")
    Device toEntity(DeviceId device);
}
