terraform {
  backend "s3" {
    bucket         = "notemyshow-tf-state-aws"
    key            = "eks/terraform.tfstate"
    region         = "us-east-1"
    dynamodb_table = "notemyshow-tf-locks-aws"
    encrypt        = true
  }
}
