# Local Infrastructure & Configuration Management

This project automates the provisioning and configuration of local development environments using a combination of **Multipass** (for virtual machine orchestration) and **Terraform** (for Infrastructure as Code).

---

## Multipass

Multipass is used to spin up local Ubuntu virtual machines instantly.

### Installation

To install Multipass on Linux via snap:

```bash
sudo snap install multipass
```

### Essential Commands

Use these commands to manage your virtual machine instances:

```bash
  multipass list
  multipass info dancing-chipmunk
  multipass shell dancing-chipmunk
  multipass stop dancing-chipmunk
  multipass delete dancing-chipmunk
  multipass purge
```

---

## Terraform

Terraform handles the declarative lifecycle of your local Multipass VMs. It ensures that your virtual infrastructure matches your exact configuration files, making it easy to create, modify, and teardown environments.

```bash
terraform apply
```

Clean up resources managed by **terraform**:

```bash
terraform destroy
```

### VMs

In this project Terraform internally uses a plugin from open-source to create VMs on multipass. Thanks to this setup, VM creation has never been so easy.

```bash
cd terraform/local && terraform init && terraform apply -var-file="main.tfvars" -parallelism=1
```

In case you want to always approve VM creation:

```bash
cd terraform/local && terraform init && terraform apply -var-file="main.tfvars" -auto-approve -parallelism=1
```

Cleanup ...

```bash
cd terraform/local && terraform destroy -var-file="main.tfvars" -auto-approve
```

After Terraform created VMs successfully, you can experiment with them. You can find how many VMs are created and what is the status with them. The current terraform config is designed in a way that it will print instance description report, to be used on ansible. From there you can also find description of created instances.
However, as a regular setup, in order to obtain list of created VMs and their IP addresses run the following command:

```bash
multipass list # get list of
```

Logging into VMS is pretty simple with the setup. We use cloudinit.config to create default ansible user on each machine. Using private kepy provided on keys folder, it is pretty straightforward.

```bash
ssh -i vim/keys/ubuntu_ed25519 ubuntu@ip
sudo nmap -sn 10.75.55.0/24 # get list of other vms on the network
resolvectl status
```

---

## Troubleshooting

There might be issues with **CloudInit** and running scripts. Try with the following approaches ot find whay could be the reason:

```bash
multipass exec etcd-0 -- cloud-init status --long
```

Inspect Script Output and Exit Codes

```bash
multipass exec etcd-0 -- sudo tail -n 100 /var/log/cloud-init-output.log
multipass exec etcd-0 -- sudo cat /run/cloud-init/result.json
```

---

## More Info & Useful Links

Refer to the official documentation below to get started or dive deeper into each tool:

| Tool          | Purpose                   | Documentation / Repository                         |
|:--------------|:--------------------------|:---------------------------------------------------|
| **Multipass** | VM Orchestration          | https://multipass.run/docs                         |
| **Terraform** | Infrastructure as Code    | https://developer.hashicorp.com/terraform/tutorial |
| **SSH**       | Secure Remote Access      | https://www.openssh.com                            |