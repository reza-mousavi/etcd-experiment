# ETCD Cluster (Docker Compose)

A local 3-node **etcd** cluster (`etcd1`, `etcd2`, `etcd3`) managed with Docker Compose, plus instructions for connecting from a BusyBox-based `etcdctl` container.

## Start the Cluster

```bash
docker compose up -d
docker compose ps
```

## Connect Using BusyBox (`etcdctl`)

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

Inside the container, run connectivity and CRUD checks:

```sh
ENDPOINTS="http://etcd1:2379,http://etcd2:2379,http://etcd3:2379"

nslookup etcd1
nc -zv etcd1 2379

etcdctl --endpoints="$ENDPOINTS" endpoint health
etcdctl --endpoints="$ENDPOINTS" endpoint status --write-out=table
etcdctl --endpoints="$ENDPOINTS" member list --write-out=table

etcdctl --endpoints="$ENDPOINTS" put /cluster/status "active"
etcdctl --endpoints="$ENDPOINTS" get /cluster/status
etcdctl --endpoints="$ENDPOINTS" put /cluster/status "synced"
etcdctl --endpoints="$ENDPOINTS" put /cluster/region "eu-north"
etcdctl --endpoints="$ENDPOINTS" get /cluster/ --prefix --write-out=fields
```

### One-Shot Health Check

```bash
docker run --rm \
  --network etcd-net \
  rezamda/busybox-etcd:1.36-v3.7.3 \
  etcdctl --endpoints=http://etcd1:2379,http://etcd2:2379,http://etcd3:2379 endpoint health
```

### From Outside the Compose Network (Host-Mapped Ports)

If you do not attach to `etcd-net`, use the host ports from `docker-compose.yml` (`2379`, `12379`, `22379`):

```bash
docker run --rm \
  --network docker_etcd-net \
  rezamda/busybox-etcd:1.36-v3.7.3 \
  etcdctl --endpoints=http://etcd1:2379,http://etcd2:2379,http://etcd3:2379 endpoint health -w table
```

Get all keys

```bash
docker run --rm \
  --network docker_etcd-net \
  rezamda/busybox-etcd:1.36-v3.7.3 \
  etcdctl --endpoints=http://etcd1:2379,http://etcd2:2379,http://etcd3:2379 \
  get "" --from-key --keys-only | wc -l
```

Get all keys under a path

```bash
docker run --rm \
  --network docker_etcd-net \
  rezamda/busybox-etcd:1.36-v3.7.3 \
  etcdctl --endpoints=http://etcd1:2379,http://etcd2:2379,http://etcd3:2379 \
  get /test/java/items/ --prefix --keys-only --limit=25
```

```bash
docker run --rm \
  --network docker_etcd-net \
  rezamda/busybox-etcd:1.36-v3.7.3 \
  etcdctl --endpoints=http://etcd1:2379,http://etcd2:2379,http://etcd3:2379 \
  get /test/java/items/2cb1b532-b0c2-4884-9d5a-4fefb17b0365 -w json
```

## Create and Restore Snapshot

```bash
docker exec \
  etcd1 etcdctl \
  --endpoints=http://etcd1:2379 \
  snapshot save /tmp/snapshot-0.db
```

```bash
docker exec \
  etcd2 etcdctl \
  --endpoints=http://etcd2:2379 \
  snapshot save /tmp/snapshot-neww.db
```

Get status on etcd1

```bash
docker run --rm \
    --volumes-from etcd1 quay.io/coreos/etcd:v3.6.6 \
      etcdutl snapshot status -w table /snapshots/snapshot-3.db 
      
```

Get status on etcd2

```bash
docker run --rm \
    --volumes-from etcd2 quay.io/coreos/etcd:v3.6.6 \
      etcdutl snapshot status /snapshots/snapshot-3.db \
      2>&1 || true
```
Copy snapshot

```bash
mkdir -p snapshots
docker cp \
    etcd1:/tmp/snapshot.db \
    ./snapshots/etcd1-snapshot.db
```

```bash
mkdir -p snapshots
docker cp \
    etcd2:/tmp/snapshot.db \
    ./snapshots/etcd2-snapshot.db
```

## Restore Cluster from Snapshot

```bash
# Stop containers and delete all etcd data
docker compose down -v
docker compose up --no-start etcd1 etcd2 etcd3

for i in 1 2 3; do
  RESTORE_SRC="./runtime/etcd${i}-data/data-restored"
  TARGET="./runtime/etcd${i}-data/etcd-data"

  # 1. Wipe old restore dir so etcdutl gets a clean target
  sudo rm -rf "${RESTORE_SRC}"
  mkdir -p "${RESTORE_SRC}"

  # 2. Restore snapshot into the clean host folder
  docker run --rm \
    -v "$(pwd)/snapshots:/snapshots:ro" \
    -v "$(pwd)/runtime/etcd${i}-data/data-restored:/data-restored" \
    quay.io/coreos/etcd:v3.6.6 \
    etcdutl snapshot restore /snapshots/snapshot-3.db \
      --data-dir="/data-restored" \
      --name="etcd${i}" \
      --initial-cluster="etcd1=http://etcd1:2380,etcd2=http://etcd2:2380,etcd3=http://etcd3:2380" \
      --initial-cluster-token=etcd-cluster-1 \
      --initial-advertise-peer-urls="http://etcd${i}:2380"

  # 3. Replace active bind-mount folder cleanly (member/ stays directly inside etcd-data)
  sudo rm -rf "${TARGET}"
  sudo mkdir -p "${TARGET}"
  sudo cp -a "${RESTORE_SRC}/." "${TARGET}/"
done

docker compose up -d etcd1 etcd2 etcd3

docker exec etcd1 etcdctl \
  --endpoints=http://etcd1:2379,http://etcd2:2379,http://etcd3:2379 \
  endpoint status --write-out=table
```

## Stop & Clean Up

```bash
# Stop containers (keeps data volumes)
docker compose down

# Stop containers and delete all etcd data
docker compose down -v
```