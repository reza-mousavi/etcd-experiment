# MVCC Revisions, Watches & Leases

Make sure `ENDPOINTS` is exported (see [`README.md`](./README.md)).

## MVCC Revision History

etcd tracks every modification with a monotonically increasing global revision number.

```sh
etcdctl --endpoints="$ENDPOINTS" put /test/mvcc/key "v1"
etcdctl --endpoints="$ENDPOINTS" put /test/mvcc/key "v2"
etcdctl --endpoints="$ENDPOINTS" put /test/mvcc/key "v3"

# Check metadata and revision numbers
etcdctl --endpoints="$ENDPOINTS" get /test/mvcc/key --write-out=fields

# Replace <REV> with the ModRevision returned when "v1" or "v2" was written
etcdctl --endpoints="$ENDPOINTS" get /test/mvcc/key --rev=<REV>
```

## Real-Time Watch

Open **two** shells with `ENDPOINTS` exported.

In **Shell A** (watcher):
```sh
etcdctl --endpoints="$ENDPOINTS" watch /test/watch/ --prefix
```

In **Shell B** (writer):
```sh
etcdctl --endpoints="$ENDPOINTS" put /test/watch/msg "hello"
etcdctl --endpoints="$ENDPOINTS" put /test/watch/msg "updated"
etcdctl --endpoints="$ENDPOINTS" del /test/watch/msg
```

## Leases & TTL (Auto-Expiring Keys)

```sh
# Grant a 15-second lease and capture its ID
LEASE_ID=$(etcdctl --endpoints="$ENDPOINTS" lease grant 150 | awk '{print $2}')
echo "Lease ID: $LEASE_ID"

# Attach a key to the lease
etcdctl --endpoints="$ENDPOINTS" put /test/lease/session "user-123" --lease="$LEASE_ID"
etcdctl --endpoints="$ENDPOINTS" get /test/lease/session

# Check remaining TTL
etcdctl --endpoints="$ENDPOINTS" lease timetolive "$LEASE_ID" --keys

# Wait for expiration and verify deletion
sleep 16
etcdctl --endpoints="$ENDPOINTS" get /test/lease/session
```
