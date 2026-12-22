# Cluster Health, Quorum & Key-Value CRUD

Make sure `ENDPOINTS` is exported (see [`README.md`](./README.md)).

## Endpoint Health & Status

```sh
etcdctl --endpoints="$ENDPOINTS" endpoint health -w table
etcdctl --endpoints="$ENDPOINTS" endpoint status -w table
etcdctl --endpoints="$ENDPOINTS" member list -w table
```

**Expected:**
- All 3 endpoints report `HEALTH = true`.
- Exactly 1 member has `IS LEADER = true`.
- All 3 members appear with status `started`.

## Put, Get, Update & Delete

```sh
# Create
etcdctl --endpoints="$ENDPOINTS" put /test/app/status "active"
etcdctl --endpoints="$ENDPOINTS" get /test/app/status

# Update
etcdctl --endpoints="$ENDPOINTS" put /test/app/status "synced"
etcdctl --endpoints="$ENDPOINTS" get /test/app/status --print-value-only

# Delete
etcdctl --endpoints="$ENDPOINTS" del /test/app/status
etcdctl --endpoints="$ENDPOINTS" get /test/app/status
```

**Expected:** `get` returns `active`, then `synced`, and empty output after `del`.

## Prefix Queries & Keys-Only Listing

```sh
etcdctl --endpoints="$ENDPOINTS" put /test/cluster/region "eu-north"
etcdctl --endpoints="$ENDPOINTS" put /test/cluster/env "dev"
etcdctl --endpoints="$ENDPOINTS" put /test/cluster/tier "primary"

etcdctl --endpoints="$ENDPOINTS" get /test/cluster/ --prefix
etcdctl --endpoints="$ENDPOINTS" get /test/cluster/ --prefix --keys-only
etcdctl --endpoints="$ENDPOINTS" get /test/cluster/ --prefix --write-out=fields
```

**Expected:** All 3 keys under `/test/cluster/` are returned.
