resource "google_storage_bucket" "tf_state" {
  name     = var.bucket_name
  location = var.region

  force_destroy               = true
  public_access_prevention    = "enforced"
  uniform_bucket_level_access = true

  versioning {
    enabled = true
  }
}
