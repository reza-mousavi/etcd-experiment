# Connecting from Java

Java/Gradle (`jetcd`) scenarios for exercising an etcd cluster using a classpath YAML configuration file (`config.yml`) and SLF4J/Logback.

## Configuration (`config.yml`)

Parameters are loaded from the classpath resource `/config.yml` by `EtcdClientConfigLoader` using Jackson YAML with `FAIL_ON_NULL_FOR_PRIMITIVES` and `FAIL_ON_UNKNOWN_PROPERTIES` enabled.

```yaml
endpoints:
  - http://127.0.0.1:2379
  - http://127.0.0.1:12379
  - http://127.0.0.1:22379

clientSettings:
  connectTimeoutMs: 1000
  retryDelayMs: 200
  retryMaxDurationMs: 3000
  keepaliveTimeSeconds: 5
  keepaliveTimeoutSeconds: 2

consistencySettings:
  burstWrites: 100
  serializableReads: true
```

## Logging (`logback.xml`)

Logging is configured in `logback.xml` with console output and daily gzipped rolling files (`logs/app.log` by default.

## Build & Run

Each scenario has its own `main` method under `com.rezamda.etcd.client`:


```sh
./gradlew run -PmainClass=com.rezamda.etcd.client.Scenario01Health
./gradlew run -PmainClass=com.rezamda.etcd.client.Scenario02Crud
./gradlew run -PmainClass=com.rezamda.etcd.client.Scenario03MvccWatchLease
./gradlew run -PmainClass=com.rezamda.etcd.client.Scenario04Transaction
./gradlew run -PmainClass=com.rezamda.etcd.client.Scenario05EventualConsistency
./gradlew run -PmainClass=com.rezamda.etcd.client.Scenario06Backup
./gradlew run -PmainClass=com.rezamda.etcd.client.Scenario07TakeSnapshot
./gradlew run -PmainClass=com.rezamda.etcd.client.Scenario08Loop
```

## Scenarios

| Class                           | Actual Behavior in Code                                                                                                 |
|:--------------------------------|:------------------------------------------------------------------------------------------------------------------------|
| `Scenario01Health`              | Lists cluster members via `Cluster.listMember()` and formats IDs as 16-char hex (`%016x`)                               |
| `Scenario02Crud`                | Performs `put`, `get`, prefix `get` under `/test/java/`, and `delete`                                                   |
| `Scenario03MvccWatchLease`      | Writes revisions, reads historical revision, watches a key, grants a 10s lease, and checks TTL                          |
| `Scenario04Transaction`         | Runs a compare-and-swap `txn` on `/test/java/lock` plus a 10-iteration `put` loop                                       |
| `Scenario05EventualConsistency` | Runs 100 `put` calls, then compares linearizable vs. `withSerializable(true)` reads                                     |
| `Scenario06Backup`              | Deletes keys under prefix `/test/java/` (cleanup only; no snapshot download)                                            |
| `Scenario07Maintenance`         | Calls `Maintenance.statusMember(uri)` for each configured endpoint and logs `raftIndex`, `raftTerm`, and hex `leaderId` |