variable "aws_region" {
  description = "AWS region for deployment"
  type        = string
  default     = "us-east-1"
}

variable "cluster_name" {
  description = "EKS Cluster Name"
  type        = string
  default     = "notemyshow-eks-cluster"
}

variable "node_instance_type" {
  description = "EC2 Instance Type for EKS node group"
  type        = string
  default     = "t3.medium"
}
