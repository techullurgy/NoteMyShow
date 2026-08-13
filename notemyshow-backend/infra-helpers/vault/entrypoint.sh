#!/bin/sh

echo "Init Started running"

# Start Vault in background
vault server -dev &
VAULT_PID=$!

export VAULT_ADDR=http://127.0.0.1:8200
export VAULT_TOKEN=$(echo $VAULT_DEV_ROOT_TOKEN_ID)

# Wait for Vault to become ready
until vault status > /dev/null 2>&1; do
  sleep 1
done

# Enable KV v2
vault secrets enable -path=secret kv-v2

# Inject secrets
#vault kv put secret/myapp/test \
#  DB_USERNAME=testuser \
#  DB_PASSWORD=testpass \
#  API_KEY=ci-key

#vault kv put secret/$APP_NAME/$PROFILE @secrets/$APP_NAME.json

# Load all secrets via json
SECRETS_DIR="/secrets"
PROFILE="dev"

for file in "$SECRETS_DIR"/*.json; do
  [ -e "$file" ] || continue

  APP_NAME="notemyshow-$(basename "$file" .json)"

  echo "Seeding $APP_NAME ($PROFILE)..."

  vault kv put "secret/${APP_NAME}/${PROFILE}" @"$file"

  echo "✔ Done: secret/${APP_NAME}/${PROFILE}"
done


echo "Vault initialized with test secrets"

wait $VAULT_PID