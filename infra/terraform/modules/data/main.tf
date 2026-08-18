# RDS PostgreSQL 16 + ElastiCache Redis 7. Multi-AZ desligado por padrão.

variable "enable_multi_az" {
  type    = bool
  default = false
}

output "plan" {
  value = {
    rds_engine     = "postgres"
    rds_version    = "16"
    redis_engine   = "redis"
    redis_version  = "7"
    multi_az       = var.enable_multi_az
    deletion_protection = true
  }
}
