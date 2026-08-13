output "cluster_name" {
  description = "GKE Cluster Name"
  value       = google_container_cluster.primary.name
}

output "cluster_endpoint" {
  description = "GKE Master Control Plane Endpoint"
  value       = google_container_cluster.primary.endpoint
}

output "get_credentials_command" {
  description = "Command to configure kubectl for GKE cluster"
  value       = "gcloud container clusters get-credentials ${google_container_cluster.primary.name} --zone ${var.zone} --project ${var.project_id}"
}
