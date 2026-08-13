# AWS EKS Kubernetes Deployment Guide for NoteMyShow Platform

This document provides details on the architecture, setup requirements, GitHub Actions CI/CD workflows, and operating procedures for deploying the **NoteMyShow** microservices platform onto AWS EKS.

---

## 1. Architectural Overview

The NoteMyShow AWS infrastructure provides an enterprise-grade, cost-optimized Kubernetes deployment topology:

1. **VPC Networking**: 1 VPC with 2 Public Subnets across multi-AZs (required by AWS EKS and load balancing).
2. **EKS Cluster**: EKS cluster control plane running within the VPC subnets.
3. **Worker Nodes**: Managed EC2 Node Group running `t3.medium` instances with automatic scaling.
4. **Data Tier (In-Cluster)**:
   - **PostgreSQL StatefulSet**: Database persistence for user profiles, movie catalogs, theatre metadata, shows, bookings, and payments.
   - **MongoDB StatefulSet**: BSON document storage for screen seat templates and per-show seat layouts.
   - **Redis Deployment**: Distributed memory store for real-time seat locking (`SETNX`) with TTL expiration.
5. **Gateway & NGINX Proxy**: Binds to NGINX LoadBalancer service routing incoming external HTTP requests to `gateway-service` (`8080`).
6. **GitOps Engine (ArgoCD)**: Deployed via Helm to manage automated synchronizations from `notemyshow-deployments/kubernetes/helm`.

---

## 2. Directory Structure

All AWS Kubernetes and infrastructure assets are organized under:

```text
notemyshow-deployments/kubernetes/
├── argocd/
│   └── application.yaml       # ArgoCD Application definition (syncs the Helm chart)
├── init-terraform-aws/
│   ├── backend.tf             # Configures local initial backend
│   ├── main.tf                # Provisions S3 bucket & DynamoDB lock table for remote state
│   ├── outputs.tf             # Outputs S3 ARN and DynamoDB table name
│   ├── providers.tf           # AWS Provider configuration
│   └── variables.tf           # Bucket and DynamoDB name variables
└── terraform-aws/
    ├── backend.tf             # Configures the S3 + DynamoDB remote backend
    ├── main.tf                # Provisions VPC, Subnets, EKS Cluster & Node Group
    ├── outputs.tf             # Outputs EKS Cluster Endpoint and kubectl config command
    ├── providers.tf           # Configures AWS provider
    └── variables.tf           # Configures cluster name, region, and instance types
```

---

## 3. AWS Deployment Prerequisites & Setup

Configure the following prerequisites before running the deployment workflows:

### Step 1: Create an S3 Bucket & DynamoDB Lock Table for State
1. Run the `AWS Bootstrap Terraform Apply` GitHub Actions workflow or run locally:
   ```bash
   cd notemyshow-deployments/kubernetes/init-terraform-aws
   terraform init
   terraform apply -auto-approve
   ```
2. This creates the S3 bucket `notemyshow-tf-state-aws` and DynamoDB lock table `notemyshow-tf-locks-aws` in the `us-east-1` region (or your preferred region).
3. Ensure this bucket name and DynamoDB table match the backend configs in `init-terraform-aws/backend.tf` and `terraform-aws/backend.tf`.

### Step 2: Create Bootstrap IAM User & IAM Policy
1. Create an IAM User (e.g. `github-actions-bootstrap-user`) in AWS IAM Console or CLI.
2. Attach the following inline policy to grant the user permissions to create the deployer role, manage the S3 state bucket, and operate the DynamoDB state lock table:
   ```json
   {
       "Version": "2012-10-17",
       "Statement": [
           {
               "Sid": "StateBucketManagement",
               "Effect": "Allow",
               "Action": [
                   "s3:GetObject",
                   "s3:PutObject",
                   "s3:DeleteObject",
                   "s3:ListBucket"
               ],
               "Resource": [
                   "arn:aws:s3:::notemyshow-tf-state-aws",
                   "arn:aws:s3:::notemyshow-tf-state-aws/*"
               ]
           },
           {
               "Sid": "DynamoDBLockManagement",
               "Effect": "Allow",
               "Action": [
                   "dynamodb:GetItem",
                   "dynamodb:PutItem",
                   "dynamodb:DeleteItem"
               ],
               "Resource": "arn:aws:dynamodb:*:*:table/notemyshow-tf-locks-aws"
           },
           {
               "Sid": "IAMRoleManagement",
               "Effect": "Allow",
               "Action": [
                   "iam:CreateRole",
                   "iam:DeleteRole",
                   "iam:GetRole",
                   "iam:PutRolePolicy",
                   "iam:DeleteRolePolicy",
                   "iam:GetRolePolicy",
                   "iam:ListRolePolicies",
                   "iam:ListAttachedRolePolicies",
                   "iam:ListInstanceProfilesForRole",
                   "iam:UpdateRole",
                   "iam:TagRole",
                   "iam:UntagRole"
               ],
               "Resource": "arn:aws:iam::*:role/notemyshow-terraform-deployer"
           },
           {
               "Sid": "AssumeDeployerRole",
               "Effect": "Allow",
               "Action": [
                   "sts:AssumeRole"
               ],
               "Resource": "arn:aws:iam::*:role/notemyshow-terraform-deployer"
           }
       ]
   }
   ```
3. Generate CLI Access Keys for this IAM user.

### Step 3: Configure GitHub Secrets
Add the following secrets to your GitHub Repository (**Settings -> Secrets and variables -> Actions**):
* `AWS_ACCESS_KEY_ID`: Access Key ID of the bootstrap IAM user.
* `AWS_SECRET_ACCESS_KEY`: Secret Access Key of the bootstrap IAM user.
* `AWS_ACCOUNT_ID`: Your 12-digit AWS Account ID (used to assume the deployment role).
* `AWS_REGION` (Optional Variable): Target AWS region (defaults to `us-east-1`).
* `DOCKERHUB_USERNAME`: Your DockerHub username for pushing microservice container images.
* `DOCKERHUB_PASSWORD`: Your DockerHub personal access token or password.

---

## 4. CI/CD Pipelines (GitHub Actions)

Five GitHub Action workflows manage the AWS infrastructure and microservices lifecycle:

1. **`build-and-publish.yaml`**:
   - Trigger: `workflow_dispatch` with checkbox selection for each microservice.
   - Builds Docker images for `gateway-service`, `auth-service`, `user-service`, `movie-service`, `theatre-service`, `show-service`, `booking-service`, `payment-service`, and `notification-service`.
   - Pushes images to DockerHub, extracts SHA digests, updates `notemyshow-deployments/kubernetes/helm/values.yaml`, and commits back to Git.

2. **AWS Bootstrap Terraform Apply (`aws-bootstrap-terraform-apply.yml`)**:
   - Provisions S3 remote state bucket and DynamoDB state lock table.

3. **AWS Bootstrap Terraform Destroy (`aws-bootstrap-terraform-destroy.yml`)**:
   - Tears down state bucket and lock table.

4. **AWS Terraform Apply (`aws-terraform-apply.yml`)**:
   - Assumes `notemyshow-terraform-deployer` IAM role.
   - Provisions VPC, Subnets, EKS Cluster, Node Group, and Security Rules.

5. **AWS Terraform Destroy (`aws-terraform-destroy.yml`)**:
   - Tears down EKS cluster and VPC infrastructure.

---

## 5. Verification and Operating Commands

### 1. Configure Local `kubectl` Access:
```bash
aws eks update-kubeconfig --region us-east-1 --name notemyshow-eks-cluster
```

### 2. Verify Kubernetes Pod Statuses:
```bash
kubectl get pods -n notemyshow-app
```

### 3. Retrieve NGINX LoadBalancer External IP:
```bash
kubectl get svc notemyshow-platform-nginx -n notemyshow-app
```
Access NoteMyShow API Gateway via `http://<EXTERNAL-IP>/api/v1/movies`.
