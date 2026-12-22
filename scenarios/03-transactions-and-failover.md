# Atomic Transactions & Fault Tolerance

Make sure `ENDPOINTS` and `ETCD3_ENDPOINT` are exported (see [`README.md`](./README.md)).

## Atomic Transaction (`txn` / Compare-and-Swap)

```sh
etcdctl --endpoints="$ENDPOINTS" put /test/txn/lock "free"

# Succeeds: value equals "free" -> update to "held"
etcdctl --endpoints="$ENDPOINTS" txn <<'EOF'
value("/test/txn/lock") = "free"

put /test/txn/lock "held"

get /test/txn/lock
EOF

# Fails condition: value is now "held", so the else branch runs
etcdctl --endpoints="$ENDPOINTS" txn <<'EOF'
value("/test/txn/lock") = "free"

put /test/txn/lock "stolen"

get /test/txn/lock
EOF
```

**Expected:**
- First `txn` prints `SUCCESS` and `OK`.
- Second `txn` prints `FAILURE` and returns `held` (not `stolen`).

## Fault Tolerance: 1 Node Down (Quorum Preserved)

Stop one node from your host:
- **Docker Compose:** `docker stop etcd1`
- **Kubernetes:** `kubectl delete pod etcd1 -n ds` (if managed by a StatefulSet) or cordon/stop the node.

Reexpose endpoints:

```sh
export ENDPOINTS="http://etcd2:2379,http://etcd3:2379"
```

Run a write and read from the client:
```sh
etcdctl --endpoints="$ENDPOINTS" endpoint health -w table
etcdctl --endpoints="$ENDPOINTS" put /test/failover/one-down "still-writable"
etcdctl --endpoints="$ENDPOINTS" get /test/failover/one-down
```

**Expected:** 2 of 3 nodes remain healthy, quorum is preserved, and writes/reads succeed.

## Fault Tolerance: 2 Nodes Down (Quorum Lost)

Stop a second node:
- **Docker Compose:** `docker stop etcd2`

Reexpose endpoints:

```sh
export ENDPOINTS="http://etcd3:2379"
```

Try writing to the remaining single node:

```sh
etcdctl --endpoints="$ENDPOINTS" --command-timeout=3s put /test/failover/two-down "should-fail"
```

## Recovery

Restart both stopped nodes (e.g., `docker start etcd1 etcd2`), 

Reexpose endpoints:

```sh
export ENDPOINTS="http://etcd1:2379,http://etcd2:2379,http://etcd3:2379"
```

then verify:
```sh
etcdctl --endpoints="$ENDPOINTS" endpoint health -w table
etcdctl --endpoints="$ENDPOINTS" endpoint status -w table
etcdctl --endpoints="$ENDPOINTS" get /test/failover/one-down
```
