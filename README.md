# IoT Microservice Platform

## Описание

IoT Microservice Platform представляет из себя учебный проект, демонстрирующий архитектуру микросервисов для IoT. 
Содержит инфраструктуру (Kafka, Cassandra, Redis, и др.) и пример реализации процессов IoT.

## Архитектура
В состав проекта входят следующие сервисы
* API Gateway
* API Orchestrator
* Command Service
* Device Service
* Event Service
* Event Collector
* Device Collector
* Failed Events Processor
Также в качестве баз данных используется Redis для кэширования, PostgreSQL для команд, данных устройств. 
Используются такие внешние системы как Keycloak, Camunda, Kafka, IoT Devices.

🔗 [Context диаграмма](docs/diagrams/context.puml)  
🔗 [Container диаграмма](docs/diagrams/containers.puml)

## Структура проекта

```
daniil/
├── docs/
│   └── diagrams/
│       ├── containers.puml
│       └── context.puml
├── infra/
│   ├── grafana/
│   │    ├── dashboards/
│   │    │   ├── kafka-dashboard.json
│   │    │   └── postgresql-dashboard.json
│   │    └── dashboard.yaml
│   └── monitoring/
│        ├── loki/
│        │   └── loki-config.yaml
│        ├── prometheus/
│        │   ├── alert.rules.yml
│        │   └── prometheus.yml
│        └── tempo/
│            └── tempo.yml
├── README.md
├── Makefile
├── docker-compose.yaml
└──.env
```
## Требования
Перед запуском необходимо установить Docker, Docker Compose.

## Настройка
- Необходимо скачать образы Keycloak, Kafka, PostgresSQL, Cassandra, MinIO, Redis (и всех остальных указанных в секции services).
- Также необходимо скопировать .env.example в .env и указать необходимые переменные (или использовать значения по умолчанию).
Так как в проекте используется Docker Compose, то скачивание всех образов, создание каталогов и сетей будет осуществлено им же.

## Запуск

1. Клонирование репозитория:
```bash
git clone https://gitlab.proselyte.net/ourcode-iot-zulu/daniil.git
cd daniil
```
2. Конфигурация окружения: скопируйте файл переменных окружения и при необходимости отредактируйте:
```bash
cp .env.example .env
# (откройте .env в редакторе, измените пароли/логины по желанию)
```
3. Запуск сервисов через Docker Compose:
```bash
docker compose up -d
```
Эта команда скачает необходимые образы и запустит все контейнеры в фоне. Первый запуск может занять несколько минут.
4. Проверка работы: убедитесь, что все контейнеры запущены:
```bash
docker-compose ps
```
Все сервисы должны иметь статус "healthy" или "Up". Если какие-то контейнеры перезапускаются (Restarting) или остановлены (Exited) – смотрите их логи (`docker-compose logs <service>`).
5. Доступ к приложениям:
- Откройте браузер: Grafana доступна по ссылке http://localhost:3000 (логин/пароль по умолчанию: `daniil` / `admin` если не меняли).

- Keycloak: http://localhost:9091 – админ-консоль Keycloak. Войдите с креденшелами `daniil` / `admin` (как задано в .env).

- Дополнительно Camunda: http://localhost:7088/camunda – веб-интерфейс Camunda (логин/пароль по умолчанию: `demo` / `demo` для Cockpit, если не настроено иначе).

- MinIO: http://localhost:9001 – веб-интерфейс MinIO. Войдите с `minio_admin` / `minio_pass` (из .env).

- Проверьте, что Grafana уже подключена к Prometheus (в Grafana в меню Sources должен быть Prometheus, обычно по умолчанию настроен на `http://prometheus:9090`). Откройте существующий дашборд (если они преднастроены).
6. Завершение работы: чтобы остановить и удалить контейнеры, выполните:
```bash
docker-compose down
```
(Данные в томах PostgreSQL, etc. сохранятся и при следующем `up` база поднимется с прежним состоянием.)
7. Вы можете использовать `make` команды: `make up`, `make down` и т.п. для удобства работы с сервисами в инфраструктуре.

## Проверка работоспособности инфрастуктуры
Для того чтобы проверить работоспособность инфрастуктуры приложения, необходимо проверить запустились ли контейнеры приложений, 
прошли ли все healthcheck проверки. Также можно зайти на web интерфейс Grafana или Keycloak. Grafana - http://localhost:3000, логин daniil/admin, Keycloak - http://localhost:9091, логин daniil/admin.
