# Bucket S3 para documentos de conhecimento (equivalente ao MinIO local).
# Sem versão pública. Criptografia SSE-S3. Bloqueio de acesso público.

output "plan" {
  value = {
    purpose          = "knowledge-documents"
    public_access    = "blocked"
    encryption       = "SSE-S3"
    versioning       = true
  }
}
