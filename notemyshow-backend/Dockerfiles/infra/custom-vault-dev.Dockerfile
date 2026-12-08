FROM hashicorp/vault:2.2

COPY ./infra-helpers/vault/entrypoint.sh /entrypoint.sh
COPY ./infra-helpers/vault/secrets /secrets

RUN apk update && apk add curl && chmod +x /entrypoint.sh

ENTRYPOINT ["/entrypoint.sh"]
CMD []