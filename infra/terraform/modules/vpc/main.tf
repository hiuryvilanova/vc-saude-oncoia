# VPC do piloto (2 AZ). Sem NAT cara até enable_pilot + revisão de custo.
# Recursos AWS reais só entram depois de orçamento e ADR-0014.

variable "cidr" {
  type    = string
  default = "10.40.0.0/16"
}

output "plan" {
  value = {
    cidr             = var.cidr
    public_subnets   = 2
    private_subnets  = 2
    nat_gateway      = "off-by-default"
  }
}
