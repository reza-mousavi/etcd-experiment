# ETCD Experiment

Kubernetes relies heavily on etcd as a synchronization point for all of its operations. It is crucial to understand how Kubernetes utilizes etcd for its workloads. The aim behind this repo is to experiment with etcd to ensure a clear understanding of what it is and how it works.

## Repository Structure

```text
etcd-experiment/
├── busybox-etcd/      # Docker images for connecting to cluster
├── docker/            # Cluster based on Docker compose
├── scenarios/         # Testing Scenarios
├── tls/               # TLS guide
├── vm/                # Cluster running on bare VMs
└── k8s/
    ├── ns.yml         # Creating namespace
    ├── cluster/       # An etcd cluster
    └── standalone/    # Standalone etcd node
```

## Running ETCD

You can run ETCD on many different ways. In this repo, I practiced running it using the following approaches. 

- Running on Docker, using docker-compose
- Running on VMs
- Running on K8S

### Running on VMs

Having docker installed, you can run multiple instances using docker compose. In the sample I run three instances. 

For more information you can have a look at the following mark-down:

[Running ETCD on VMs](./docker/README.md)

### Running on VMs

Having **multipass** installed, you can run multiple VMs locally. After having different instances you just need to form a cluster using etcd command line arguments. For more information you can have a look at the following mark-down:

[Running ETCD on VMs](./vm/README.md)

### Running on Kubernetes

Having Kubernetes cluster created and ready, you can run multiple pods on your kubernetes Cluster. There is official way to install ETCD cluster on kubernetes using StatefulSets. However, I run them using regular pod concepts for experimentation with Kubernetes building blocks. For more information you can have a look at the following mark-down:

[Running ETCD on K8S](./k8s/README.md)

## Connecting to ETCD

There are multiple ways to get access to the utility, including using binaries provided by etcd.io. **etcdctl**, which is very powerful, is used in the context of this repo.

### ETCD binaries on Busybox

Running the utility on docker comes with constraints since the official image is very limited. Some also would prefer not to pollute underlying OS with extra binaries. To overcome this limitation, I have created a Docker image from **busybox** base image, busybox-etcd folder, creating a container equipped with etcd utilities. It packages the official `etcd`, `etcdctl`, and `etcdutl` binaries into a minimal footprint container for Kubernetes cluster administration, benchmarking, and troubleshooting.

[Busybox ETCD README](./busybox-etcd/README.md)

### ETCD client on Java

A Gradle-based Java client built with **jetcd** and **SLF4J/Logback**, configured via `config.yml` (`endpoints`, timeouts, retry/keepalive settings, and consistency options). It includes standalone scenario runners (`Scenario01Health` through `Scenario07Maintenance`) for cluster health, CRUD, MVCC/watch/leases, transactions, linearizable vs. serializable reads, cleanup, and maintenance status checks.

[Busybox ETCD README](./java-client/README.md)

## TLS Configuration

There are different ways to make cluster secure. However, I have created a guide to create necessary certfiicates required to make ETCD nodes secure. 

TLS folder contains step-by-step instructions and references for generating, verifying, and managing Transport Layer Security (TLS) certificates for an **etcd** cluster and its clients.


[TLS README](./k8s/tls/README.md)

---

## More Info

| Technology        | Link                                     |
|:------------------|:-----------------------------------------|
| **etcd**          | https://etcd.io/                         |
| **etcd releases** | https://github.com/etcd-io/etcd/releases |
| **multipass**     | https://github.com/canonical/multipass   |
| **jetcd**         | https://github.com/etcd-io/jetcd         |
