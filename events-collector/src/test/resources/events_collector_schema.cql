DROP KEYSPACE IF EXISTS events_collector;

CREATE KEYSPACE events_collector WITH replication = {
    'class': 'SimpleStrategy',
    'replication_factor': 1
    };

USE events_collector;

CREATE TABLE device_events_by_device (
       device_id text,
       timestamp bigint,
       event_id text,
       type text,
       payload text,
       PRIMARY KEY ((device_id), timestamp, event_id)
) WITH CLUSTERING ORDER BY (timestamp DESC, event_id ASC);