#!/bin/sh

# 1️⃣ Get secret (EXIT IMMEDIATELY)
WEBHOOK_SECRET=$(stripe listen --api-key "$STRIPE_API_KEY" --forward-to "$STRIPE_WEBHOOK_LISTENER_URI" --print-secret)

# 2️⃣ Store in Vault
curl --request PATCH \
  --header "X-Vault-Token: $VAULT_TOKEN" \
  --header "Content-Type: application/merge-patch+json" \
  --data "{\"data\": {\"stripe.secret-key\": \"$STRIPE_API_KEY\", \"stripe.publishable-key\": \"$STRIPE_PUBLISHABLE_KEY\", \"stripe.webhook-secret\": \"$WEBHOOK_SECRET\"}}" \
  "$VAULT_ADDR/v1/secret/data/$STRIPE_VAULT_ENDPOINT_PATH"

# 3️⃣ Start real listener (blocking)
stripe listen \
  --api-key "$STRIPE_API_KEY" \
  --forward-to "$STRIPE_WEBHOOK_LISTENER_URI"