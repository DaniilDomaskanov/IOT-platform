package net.iotplatform.eventscollector.repository;

import net.iotplatform.eventscollector.model.entity.CassandraDeviceEvent;
import org.springframework.data.cassandra.repository.ReactiveCassandraRepository;

public interface DeviceEventRepository extends ReactiveCassandraRepository<CassandraDeviceEvent, String> {
}
