# Ambiente de desenvolvimento (esqueleto). Flags caras desligadas.
# Não aplicar sem conta AWS de pesquisa, orçamento e revisão de custo.

terraform {
  required_version = ">= 1.9.0"
  required_providers {
    aws = {
      source  = "hashicorp/aws"
      version = "~> 5.0"
    }
  }
}

variable "enable_pilot" {
  type        = bool
  default     = false
  description = "Quando true, os módulos passam a declarar recursos. Permanece false no repositório."
}

variable "enable_multi_az" {
  type    = bool
  default = false
}

variable "enable_opensearch" {
  type    = bool
  default = false
}

variable "enable_sagemaker" {
  type    = bool
  default = false
}

variable "aws_region" {
  type    = string
  default = "sa-east-1"
}

provider "aws" {
  region = var.aws_region
}

module "vpc" {
  count  = var.enable_pilot ? 1 : 0
  source = "../../modules/vpc"
}

module "data" {
  count           = var.enable_pilot ? 1 : 0
  source          = "../../modules/data"
  enable_multi_az = var.enable_multi_az
}

module "object_storage" {
  count  = var.enable_pilot ? 1 : 0
  source = "../../modules/object-storage"
}

module "ecs" {
  count  = var.enable_pilot ? 1 : 0
  source = "../../modules/ecs"
}

output "notice" {
  value = var.enable_pilot ? "Piloto habilitado — revisar custo antes de apply." : "Piloto AWS ainda não provisionado. Ver docs/adr/0014-estrategia-aws.md"
}

output "expensive_flags" {
  value = {
    multi_az    = var.enable_multi_az
    opensearch  = var.enable_opensearch
    sagemaker   = var.enable_sagemaker
  }
}
