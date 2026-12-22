# ETCD Experiment

Kubernetes relies heavily on etcd as a synchronization point for all of its operations. 

It is crucial to understand how Kubernetes utilizes etcd for its workloads. 

The aim behind this repo is to experiment with etcd to ensure a clear understanding of what it is and how it works.

---

## Repository Structure

```text
etcd-experiment/
├── busybox-etcd/      # Docker images for connecting to cluster
├── docker/            # Cluster based on Docker compose
├── scenarios/         # TLS guide
├── tls/               # TLS guide
├── vm/                # Cluster running on VM
└── k8s/
    ├── ns.yml         # Creating namespace
    ├── cluster/       # An etcd cluster
    └── standalone/    # Standalone etcd node
```

Kubernetes resources are placed under the `k8s` folder within the repo to create and run etcd and a namespace called **ds**. 

There are two sets of resources created to run etcd either standalone or as a cluster.

---

## Running ETCD

You can run ETCD on many different ways. In this repo, I practiced running it using the following approaches. 

- Running on Docker, using docker-compose
- Running on VMs
- Running on K8S

### Running on VMs

Having docker installed, you can run multiple using docker compose. 

```bash
cd docker
docker-compose up -d
```

### Running on VMs

Having multipass, you can run multiple instances locally. After having different instances you just need to form a cluster using etcd command line arguments.

---

## Connecting to ETCD

There are multiple ways to get access to the utility, including using binaries provided by etcd.io. **etcdctl**, which is very powerful, is used in the context of this repo.

Running the utility on docker comes with constraints since the official image is very limited. Some also would prefer not to pollute underlying OS with extra binaries. To overcome this limitations, I have created a Docker image from **busybox** base image, busybox-etcd folder, creating a container equipped with etcd utilities. It packages the official `etcd`, `etcdctl`, and `etcdutl` binaries into a minimal footprint container for Kubernetes cluster administration, benchmarking, and troubleshooting.

[Busybox ETCD README](./busybox-etcd/README.md)
---

## TLS Configuration

There are different ways to make cluster secure. However, I have created a guide to create necessary certfiicates required to make ETCD nodes secure. 

TLS folder contains step-by-step instructions and references for generating, verifying, and managing Transport Layer Security (TLS) certificates for an **etcd** cluster and its clients.


[TLS README](./k8s/tls/README.md)

---

## More Info

| Technology | Version / Tag | Purpose in Project |
| :--- | :--- | :--- |
| **etcd / etcdctl / etcdutl** | `v3.7.3` | Distributed key-value store binaries packaged into the client image for administrative, health, and cluster operations. |
