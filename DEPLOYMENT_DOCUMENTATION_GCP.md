# GCP GKE Kubernetes Deployment Guide for NoteMyShow Platform

This document provides a comprehensive guide to the GKE infrastructure, deployment workflows, NGINX Gateway architecture, and database persistence for the NoteMyShow platform on Google Cloud Platform (GCP).

---

## 1. Architecture Overview

The deployment utilizes a secure, production-grade topology on GCP and Google Kubernetes Engine (GKE):

```mermaid
graph TD
    User([External User]) -->|HTTP Port 80| Nginx[NGINX Gateway LoadBalancer]
    
    subgraph GKE Private Cluster (Subnet 10.10.0.0/24)
        Nginx -->|Route /api/*| Gateway[Spring Cloud Gateway Service]
        Gateway --> Auth[auth-service]
        Gateway --> UserSvc[user-service]
        Gateway --> Movie[movie-service]
        Gateway --> Theatre[theatre-service]
        Gateway --> Show[show-service]
        Gateway --> Booking[booking-service]
        Gateway --> Payment[payment-service]
        Gateway --> Notif[notification-service]
        
        Theatre --> Mongo[(MongoDB StatefulSet)]
        Show --> Mongo
        Show --> Redis[(Redis Cache)]
        UserSvc --> Postgres[(PostgreSQL StatefulSet)]
        Movie --> Postgres
        Booking --> Postgres
        Payment --> Postgres
        
        ArgoCD[ArgoCD Engine] -->|Syncs Manifests| Gateway
    end
```

### Key Architectural Pillars:
* **Private Network Isolation**: GKE nodes have no public IP addresses (`enable_private_nodes = true`). They reside within a private subnetwork (`10.10.0.0/24`) with secondary IP ranges for pods (`10.20.0.0/16`) and services (`10.30.0.0/16`).
* **NGINX Gateway & LoadBalancer**: Exposed via a Kubernetes Service of type `LoadBalancer`, routing HTTP traffic directly to `gateway-service` (`8080`).
* **Polyglot Database Tier**:
  - **PostgreSQL StatefulSet**: Relational store for users, movies, bookings, payments.
  - **MongoDB StatefulSet**: Document store for screen seat templates and per-show seat layouts.
  - **Redis Deployment**: In-memory store for distributed seat locks (`SETNX`).

---

## 2. Directory Structure

All Kubernetes and GCP infrastructure assets are organized under:

```text
notemyshow-deployments/kubernetes/
├── argocd/
│   └── application.yaml       # ArgoCD Application definition (syncs the Helm chart)
├── helm/
│   ├── Chart.yaml             # Main Helm Chart configuration
│   ├── values.yaml            # Configurable values for all components
│   └── templates/             # Kubernetes Service & Deployment templates
├── init-terraform-gcp/
│   ├── backend.tf             # Configures local initial backend
│   ├── main.tf                # Provisions GCS bucket for Terraform remote state
│   ├── outputs.tf             # Outputs GCS bucket URL
│   ├── providers.tf           # Google Provider configuration
│   └── variables.tf           # GCP project and region variables
└── terraform-gcp/
    ├── backend.tf             # Configures the GCS remote backend
    ├── main.tf                # Provisions VPC, Subnet, GKE Cluster & Node Pool
    ├── outputs.tf             # Outputs GKE Cluster Endpoint and credentials command
    ├── providers.tf           # Configures Google provider
    └── variables.tf           # Configures cluster name, region, zone, machine types
```

---

## 3. GCP Setup & Prerequisites

Before running the workflows, create the Bootstrap Service Account and GCS state bucket:

### Step 1: Create GCS Remote State Bucket
Run the `GCP Bootstrap Terraform Apply` GitHub Actions workflow or run locally:
```bash
cd notemyshow-deployments/kubernetes/init-terraform-gcp
terraform init
terraform apply -auto-approve
```
This provisions the GCS bucket `notemyshow-tf-state-gcp`.

### Step 2: Manual Bootstrap Service Account Setup (gcloud CLI)
Before running the deployment workflows, manually create a Bootstrap Service Account (`terraform-bootstrap`) and grant it administrative permissions to manage the deployment service accounts, keys, and remote state GCS bucket.

Run the following Google Cloud SDK (`gcloud`) commands:

```bash
# Set your active GCP Project ID and region
YOUR_PROJECT_ID="your-gcp-project-id"
REGION="us-central1"

# 1. Create the GCS Bucket for Terraform State (with Public Access Prevention enabled)
BUCKET_NAME="notemyshow-tf-state-gcp"
gcloud storage buckets create gs://$BUCKET_NAME \
    --project=$YOUR_PROJECT_ID \
    --location=$REGION \
    --public-access-prevention

# 2. Create the Bootstrap Service Account
gcloud iam service-accounts create terraform-bootstrap \
    --display-name="Terraform Bootstrap Account"

# 3. Bind IAM SA Admin role (to create/manage deployment service accounts)
gcloud projects add-iam-policy-binding $YOUR_PROJECT_ID \
    --member="serviceAccount:terraform-bootstrap@$YOUR_PROJECT_ID.iam.gserviceaccount.com" \
    --role="roles/iam.serviceAccountAdmin"

# 4. Bind Project IAM Admin role (to assign roles to GKE deployer SAs)
gcloud projects add-iam-policy-binding $YOUR_PROJECT_ID \
    --member="serviceAccount:terraform-bootstrap@$YOUR_PROJECT_ID.iam.gserviceaccount.com" \
    --role="roles/resourcemanager.projectIamAdmin"

# 5. Bind GCS Object Admin role (to read/write state files in notemyshow-tf-state-gcp bucket)
gcloud projects add-iam-policy-binding $YOUR_PROJECT_ID \
    --member="serviceAccount:terraform-bootstrap@$YOUR_PROJECT_ID.iam.gserviceaccount.com" \
    --role="roles/storage.objectAdmin"

# 6. Bind IAM SA Key Admin role (to generate deployment SA keys during GHA runs)
gcloud projects add-iam-policy-binding $YOUR_PROJECT_ID \
    --member="serviceAccount:terraform-bootstrap@$YOUR_PROJECT_ID.iam.gserviceaccount.com" \
    --role="roles/iam.serviceAccountKeyAdmin"
```

Once created, export this service account's private JSON key:
```bash
gcloud iam service-accounts keys create ~/bootstrap-key.json \
    --iam-account=terraform-bootstrap@$YOUR_PROJECT_ID.iam.gserviceaccount.com
```

### Step 3: Configure GitHub Secrets & Variables
Add the following Secrets & Variables in GitHub Repository (**Settings -> Secrets and variables -> Actions**):
* `BOOTSTRAP_TERRAFORM_SERVICE_ACCOUNT_JSON` (Secret): Contents of `bootstrap-key.json`.
* `GCP_PROJECT_ID` (Variable): Your GCP Project ID.
* `DOCKERHUB_USERNAME` (Variable): DockerHub username.
* `DOCKERHUB_PASSWORD` (Secret): DockerHub access token or password.

---

## 4. CI/CD Pipelines (GitHub Actions)

Five GitHub Action workflows manage the GCP infrastructure and microservices lifecycle:

1. **`build-and-publish.yaml`**:
   - Builds and publishes microservice Docker images to DockerHub.
   - Automatically updates image SHA digests in `notemyshow-deployments/kubernetes/helm/values.yaml` and commits to Git.

2. **GCP Bootstrap Terraform Apply (`gcp-bootstrap-terraform-apply.yml`)**:
   - Provisions GCS remote state bucket `notemyshow-tf-state-gcp`.

3. **GCP Bootstrap Terraform Destroy (`gcp-bootstrap-terraform-destroy.yml`)**:
   - Tears down GCS remote state bucket.

4. **GCP Terraform Apply (`gcp-terraform-apply.yml`)**:
   - Provisions GCP VPC network, subnets, GKE cluster, custom node pools (`e2-standard-4`), and initial Helm deployment.

5. **GCP Terraform Destroy (`gcp-terraform-destroy.yml`)**:
   - Tears down GKE cluster and GCP network resources.

---

## 5. Operating & Verification Commands

### 1. Connect to GKE Cluster via `gcloud`:
```bash
gcloud container clusters get-credentials notemyshow-gke-cluster --zone us-central1-a --project your-gcp-project-id
```

### 2. Check All Pod Statuses:
```bash
kubectl get pods -n notemyshow-app
```

### 3. Fetch LoadBalancer External IP:
```bash
kubectl get svc notemyshow-platform-nginx -n notemyshow-app
```
Access the NoteMyShow platform API at `http://<EXTERNAL-IP>/api/v1/movies`.
