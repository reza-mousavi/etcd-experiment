# etcd Test Suite

A modular test suite for a 3-node **etcd** cluster using parameterized server addresses, so you can run the exact same commands against **Docker Compose**, a **local host**, or **Kubernetes**.

## Set Your Endpoint Parameters

Export the environment variables for your target environment before running any test guide.

### Attach to the Compose Network

Check your network name first if your Compose folder is not named `etcd-net` (Compose prefixes `<project>_etcd-net`):

```bash
docker network ls
```

Start an interactive BusyBox shell on the same network:

```bash
docker run --rm -it \
  --network docker_etcd-net \
  rezamda/busybox-etcd:1.36-v3.7.3 \
  sh
```

### Docker Compose (inside `busybox-etcd` on `etcd-net`)

```sh
export ENDPOINTS="http://etcd1:2379,http://etcd2:2379,http://etcd3:2379"
```

### Local Host / Docker Host-Mapped Ports

```sh
export ENDPOINTS="http://127.0.0.1:2379,http://127.0.0.1:12379,http://127.0.0.1:22379"
```

### Kubernetes

```sh
export ENDPOINTS="http://etcd1-headless.ds.svc.cluster.local:2379,http://etcd2-headless.ds.svc.cluster.local:2379,http://etcd3-headless.ds.svc.cluster.local:2379"
```

### Bare-Metal / VM Cluster
```sh
export ENDPOINTS="http://192.168.121.35:2379,http://192.168.121.245:2379,http://192.168.121.191:2379"
```

## Test Guides

| File | Topics Covered |
| :--- | :--- |
| [`01-health-and-crud.md`](./01-health-and-crud.md) | Cluster health, quorum, member list, key-value CRUD, and prefix queries |
| [`02-mvcc-watch-lease.md`](./02-mvcc-watch-lease.md) | MVCC revision history, real-time watches, and TTL leases / keep-alive |
| [`03-transactions-and-failover.md`](./03-transactions-and-failover.md) | Atomic transactions (`txn` / compare-and-swap) and 1-node / 2-node failover |
| [`04-backup-and-cleanup.md`](./04-backup-and-cleanup.md) | Snapshot backup/verification (`etcdctl` + `etcdutl`) and test key cleanup |
