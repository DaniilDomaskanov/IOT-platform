-- CREATE SCHEMA IF NOT EXISTS device_collector;
create user replicator with replication encrypted password 'replicator_password';
select pg_create_physical_replication_slot('replication_slot');

CREATE TABLE IF NOT EXISTS devices
(
    device_id   VARCHAR(255) NOT NULL,
    device_type VARCHAR(255),
    created_at  DECIMAL,
    meta        VARCHAR(255),
    CONSTRAINT pk_devices PRIMARY KEY (device_id)
);