# Troubleshooting

| Symptom | Fix |
|---|---|
| `Connection refused` / `Could not open JPA EntityManager` at test start | `docker compose up -d`; wait until `docker ps` shows `(healthy)` |
| `Access denied for user 'txlab'@'%' to database 'txlab_test'` or `txlab_reporting` | the volume was created before the init script existed; run `docker exec -i txlab-mariadb-1 mariadb -uroot -ptxlab-root < docker/mariadb-init/01-create-test-db.sql`, or `docker compose down -v && docker compose up -d` |
| port 3310 already in use | change `3310:3306` in `docker-compose.yml` and the port in `application.yml`, `application-test.yml`, `TwoTransactionManagersConfig` |
| Flyway `Validate failed` / checksum mismatch after editing a migration | never edit applied migrations; add `V3__...sql`. For a local reset: `docker compose down -v` |
| `Schema-validation: missing table` | Flyway did not run on that database: check the URL and the `flyway` section of `application.yml` |
| a test fails only when run with the others | tests share the database; every test must start from `LabIntegrationTest`'s cleanup and must not depend on order |
| `./mvnw` not found on Windows | use `mvnw.cmd`, or an installed `mvn` |
| app on port 8090 already in use | `./mvnw spring-boot:run -Dspring-boot.run.arguments=--server.port=8091` |
| too much log output | lower the three loggers in `application.yml` to `info` |
