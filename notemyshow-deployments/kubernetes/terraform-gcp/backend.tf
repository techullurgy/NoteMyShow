terraform {
  backend "gcs" {
    bucket = "notemyshow-tf-state-gcp"
    prefix = "gke/terraform.tfstate"
  }
}
