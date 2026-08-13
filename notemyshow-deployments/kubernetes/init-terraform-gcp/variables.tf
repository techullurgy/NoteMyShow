variable "project_id" {
  description = "GCP Project ID"
  type        = string
  default     = "notemyshow-gcp-project"
}

variable "region" {
  description = "GCP Region"
  type        = string
  default     = "us-central1"
}

variable "bucket_name" {
  description = "GCS Bucket name for Terraform Remote State"
  type        = string
  default     = "notemyshow-tf-state-gcp"
}
