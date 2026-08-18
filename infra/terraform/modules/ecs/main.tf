# ECS Fargate: web, core-api, ml, rag, ingestion. Sem Kubernetes.

output "plan" {
  value = {
    launch_type = "FARGATE"
    services    = ["web", "core-api", "ml-service", "rag-service", "ingestion-worker"]
    load_balancer = "application"
    desired_count = 1
  }
}
