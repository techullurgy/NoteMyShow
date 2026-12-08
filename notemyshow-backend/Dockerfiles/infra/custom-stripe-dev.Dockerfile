FROM stripe/stripe-cli:v1.56.1

COPY ./infra-helpers/stripe/entrypoint.sh /entrypoint.sh

RUN apk update && apk add curl jq && chmod +x /entrypoint.sh

ENTRYPOINT ["/entrypoint.sh"]
CMD []