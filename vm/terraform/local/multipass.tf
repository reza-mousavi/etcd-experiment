provider multipass {}

resource "multipass_instance" "node" {
  name  = "${var.instance_name}-${count.index}"
  cpus  = 1
  memory = "1G"
  disk = "5G"
  image = "24.04"
  count = "${var.instance_count}"

  cloud_init = file("${path.module}/cloudinit-config.yaml")

}

locals {
  ansible_inventory = {
    all = {
      children = {
        control_planes = {
          hosts = {
            "cp_01" = {
              ansible_host = multipass_instance.node[0].ipv4[0]
            }
          }
        }
        workers = {
          hosts = {
            "worker_01" = {
              ansible_host = multipass_instance.node[1].ipv4[0]
            }
            "worker_02" = {
              ansible_host = multipass_instance.node[2].ipv4[0]
            }
          }
        }
      }
    }
  }
}

resource "local_file" "ansible_inventory" {
  content  = yamlencode(local.ansible_inventory)
  filename = "${path.module}/inventory.yml"
}

output "ansible_inventory_data" {
  value = local.ansible_inventory
}
