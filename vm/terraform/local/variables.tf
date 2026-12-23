variable "name" {
  type        = string
  description = "Label for the deployment"
}

variable "instance_name" {
  type        = string
  description = "Prefix for Multipass instance names"
}

variable "instance_count" {
  type        = number
  description = "Number of instances to create"
}
