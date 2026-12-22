# Snapshot Backup & Cleanup

Make sure `ENDPOINTS` and `ETCD1_ENDPOINT` are exported (see [`README.md`](./README.md)).

## Save a Snapshot

Take a point-in-time snapshot from a single endpoint (recommended):

```sh
etcdctl --endpoints="$ETCD1_ENDPOINT" snapshot save /tmp/etcd-snapshot.db
```

## Inspect Snapshot Metadata

Use `etcdutl` (included in `busybox-etcd` and etcd v3.6+/v3.7+ releases):

```sh
etcdutl snapshot status /tmp/etcd-snapshot.db --write-out=table
```

**Expected:** Prints a valid hash, revision, total keys, and total size.

## Clean Up Test Keys

Remove all keys created during testing:

```sh
etcdctl --endpoints="$ENDPOINTS" del /test/ --prefix
rm -f /tmp/etcd-snapshot.db
```

Verify nothing remains under `/test/`:

```sh
etcdctl --endpoints="$ENDPOINTS" get /test/ --prefix
```

**Expected:** Empty output.
