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
  --add-host=host.docker.internal:host-gateway \
  rezamda/busybox-etcd:1.36-v3.7.3 \
  etcdctl --endpoints=http://host.docker.internal:2379,http://host.docker.internal:12379,http://host.docker.internal:22379 endpoint health
```

## Stop & Clean Up

```bash
# Stop containers (keeps data volumes)
docker compose down

# Stop containers and delete all etcd data
docker compose down -v
```