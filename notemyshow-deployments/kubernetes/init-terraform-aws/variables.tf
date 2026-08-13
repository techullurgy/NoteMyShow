variable "aws_region" {
  description = "AWS region"
  type        = string
  default     = "us-east-1"
}

variable "bucket_name" {
  description = "S3 Bucket for Terraform Remote State"
  type        = string
  default     = "notemyshow-tf-state-aws"
}

variable "dynamodb_table_name" {
  description = "DynamoDB Table for State Locks"
  type        = string
  default     = "notemyshow-tf-locks-aws"
}
