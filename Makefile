DOCKER_COMPOSE = docker-compose
INFRA_SERVICES ?= zookeeper kafka1 schema-registry cassandra-1 cassandra-load-keyspace prometheus grafana tempo loki alloy kafka-exporter
DEVICE_COLLECTOR_INFRA_SERVICES = nexus avro-schemas zookeeper kafka1 schema-registry postgres-devices-1-primary postgres-devices-1-replica postgres-devices-2-primary postgres-devices-2-replica prometheus grafana tempo loki alloy kafka-exporter

TARGET_SERVICE ?= events-collector
DEVICE_COLLECTOR_SERVICE = device-collector

.PHONY: all up start stop clean logs rebuild infra infra-logs infra-stop

all: infra build-artifacts start

build-artifacts:
	@echo "Building artifact: $(TARGET_SERVICE)"
	@$(DOCKER_COMPOSE) build $(TARGET_SERVICE)  --no-cache

start:
	@echo "Starting artifact: $(TARGET_SERVICE)"
	$(DOCKER_COMPOSE) up -d $(TARGET_SERVICE)

stop:
	$(DOCKER_COMPOSE) down

clean: stop
	$(DOCKER_COMPOSE) rm -f
	docker volume rm $$(docker volume ls -qf dangling=true) 2>/dev/null || true
	rm -rf ./$(TARGET_SERVICE)/build

logs:
	$(DOCKER_COMPOSE) logs -f --tail=200

infra:
	@echo "Starting infrastructure services: $(INFRA_SERVICES)"
	$(DOCKER_COMPOSE) up -d $(INFRA_SERVICES)

infra-logs:
	$(DOCKER_COMPOSE) logs -f --tail=200 $(INFRA_SERVICES)

infra-stop:
	$(DOCKER_COMPOSE) stop $(INFRA_SERVICES)

rebuild: clean all