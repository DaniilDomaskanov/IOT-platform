package net.iotplatform.eventscollector.model.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.cassandra.core.cql.Ordering;
import org.springframework.data.cassandra.core.cql.PrimaryKeyType;
import org.springframework.data.cassandra.core.mapping.Column;
import org.springframework.data.cassandra.core.mapping.PrimaryKeyColumn;
import org.springframework.data.cassandra.core.mapping.Table;

@Table(value = "device_events_by_device", keyspace = "events_collector")
@NoArgsConstructor
@AllArgsConstructor
@Data
public class CassandraDeviceEvent {

    @PrimaryKeyColumn(name = "device_id", ordinal = 0, type = PrimaryKeyType.PARTITIONED)
    @Column(value = "device_id")
    private String deviceId;

    @PrimaryKeyColumn(name = "timestamp", ordinal = 1, type = PrimaryKeyType.CLUSTERED,
            ordering = Ordering.DESCENDING)
    @Column(value = "timestamp")
    private long timestamp;

    @PrimaryKeyColumn(name = "event_id", ordinal = 2, type = PrimaryKeyType.CLUSTERED)
    @Column(value = "event_id")
    private String eventId;

    @Column(value = "type")
    private String type;
    @Column(value = "payload")
    private String payload;

}
