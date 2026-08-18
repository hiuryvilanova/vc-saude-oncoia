#!/bin/sh
# Configura Google e Microsoft no realm oncoia quando há client id/secret.
# Sem credenciais, o IdP é desligado (login local permanece).
set -eu

KC_URL="${KEYCLOAK_URL:-http://keycloak:8080}"
ADMIN="${KEYCLOAK_ADMIN:-admin}"
PASS="${KEYCLOAK_ADMIN_PASSWORD:-admin_local_change_me}"
REALM="oncoia"

escape() {
  printf '%s' "$1" | sed 's/\\/\\\\/g; s/"/\\"/g'
}

token() {
  i=0
  while [ "$i" -lt 40 ]; do
    RESP="$(curl -sS -X POST "$KC_URL/realms/master/protocol/openid-connect/token" \
      -H "Content-Type: application/x-www-form-urlencoded" \
      -d "username=${ADMIN}&password=${PASS}&grant_type=password&client_id=admin-cli" || true)"
    ACCESS="$(printf '%s' "$RESP" | sed -n 's/.*"access_token":"\([^"]*\)".*/\1/p')"
    if [ -n "$ACCESS" ]; then
      printf '%s' "$ACCESS"
      return 0
    fi
    i=$((i + 1))
    sleep 3
  done
  echo "Não foi possível autenticar no Keycloak admin." >&2
  return 1
}

ensure_mapper() {
  ALIAS="$1"
  NAME="$2"
  ROLE="$3"
  AUTH="$4"
  CODE="$(curl -sS -o /tmp/mappers.json -w "%{http_code}" \
    -H "Authorization: Bearer $AUTH" \
    "$KC_URL/admin/realms/$REALM/identity-provider/instances/$ALIAS/mappers")"
  if [ "$CODE" != "200" ]; then
    return 0
  fi
  if grep -q "\"name\":\"$NAME\"" /tmp/mappers.json; then
    return 0
  fi
  curl -sS -X POST \
    -H "Authorization: Bearer $AUTH" \
    -H "Content-Type: application/json" \
    -d "{\"name\":\"$NAME\",\"identityProviderAlias\":\"$ALIAS\",\"identityProviderMapper\":\"oidc-hardcoded-role-idp-mapper\",\"config\":{\"syncMode\":\"INHERIT\",\"role\":\"$ROLE\"}}" \
    "$KC_URL/admin/realms/$REALM/identity-provider/instances/$ALIAS/mappers" >/dev/null
}

upsert_idp() {
  ALIAS="$1"
  PROVIDER="$2"
  DISPLAY="$3"
  CLIENT_ID="$4"
  CLIENT_SECRET="$5"
  EXTRA_CONFIG="$6"
  AUTH="$7"

  if [ -z "$CLIENT_ID" ] || [ -z "$CLIENT_SECRET" ]; then
    CODE="$(curl -sS -o /dev/null -w "%{http_code}" \
      -H "Authorization: Bearer $AUTH" \
      "$KC_URL/admin/realms/$REALM/identity-provider/instances/$ALIAS")"
    if [ "$CODE" = "200" ]; then
      curl -sS -X DELETE \
        -H "Authorization: Bearer $AUTH" \
        "$KC_URL/admin/realms/$REALM/identity-provider/instances/$ALIAS" >/dev/null || true
      echo "IdP $ALIAS removido (sem credenciais)."
    else
      echo "IdP $ALIAS ausente (sem credenciais)."
    fi
    return 0
  fi

  CID="$(escape "$CLIENT_ID")"
  CSEC="$(escape "$CLIENT_SECRET")"
  BODY="{\"alias\":\"$ALIAS\",\"displayName\":\"$DISPLAY\",\"providerId\":\"$PROVIDER\",\"enabled\":true,\"updateProfileFirstLoginMode\":\"off\",\"trustEmail\":true,\"storeToken\":false,\"linkOnly\":false,\"firstBrokerLoginFlowAlias\":\"first broker login\",\"config\":{\"clientId\":\"$CID\",\"clientSecret\":\"$CSEC\",\"defaultScope\":\"openid profile email\",\"syncMode\":\"IMPORT\",\"guiOrder\":\"1\"$EXTRA_CONFIG}}"

  CODE="$(curl -sS -o /tmp/idp.json -w "%{http_code}" \
    -H "Authorization: Bearer $AUTH" \
    "$KC_URL/admin/realms/$REALM/identity-provider/instances/$ALIAS")"
  if [ "$CODE" = "200" ]; then
    INTERNAL="$(sed -n 's/.*"internalId":"\([^"]*\)".*/\1/p' /tmp/idp.json | head -n 1)"
    if [ -n "$INTERNAL" ]; then
      BODY="{\"internalId\":\"$INTERNAL\",${BODY#\{}"
    fi
    curl -sS -X PUT \
      -H "Authorization: Bearer $AUTH" \
      -H "Content-Type: application/json" \
      -d "$BODY" \
      "$KC_URL/admin/realms/$REALM/identity-provider/instances/$ALIAS" >/dev/null
    echo "IdP $ALIAS atualizado."
  else
    curl -sS -X POST \
      -H "Authorization: Bearer $AUTH" \
      -H "Content-Type: application/json" \
      -d "$BODY" \
      "$KC_URL/admin/realms/$REALM/identity-provider/instances/$ALIAS" >/dev/null
    echo "IdP $ALIAS criado."
  fi

  ensure_mapper "$ALIAS" "default-researcher" "RESEARCHER" "$AUTH"
}

set_login_theme() {
  AUTH="$1"
  CODE="$(curl -sS -o /tmp/realm.json -w "%{http_code}" \
    -H "Authorization: Bearer $AUTH" \
    "$KC_URL/admin/realms/$REALM")"
  if [ "$CODE" != "200" ]; then
    echo "Não foi possível ler o realm para aplicar o tema de login." >&2
    return 0
  fi
  if grep -q '"loginTheme"' /tmp/realm.json; then
    sed 's/"loginTheme":"[^"]*"/"loginTheme":"oncoia"/' /tmp/realm.json > /tmp/realm-theme.json
  else
    sed 's/^{/{"loginTheme":"oncoia",/' /tmp/realm.json > /tmp/realm-theme.json
  fi
  curl -sS -X PUT \
    -H "Authorization: Bearer $AUTH" \
    -H "Content-Type: application/json" \
    --data-binary @/tmp/realm-theme.json \
    "$KC_URL/admin/realms/$REALM" >/dev/null
  echo "Tema de login oncoia aplicado."
}

AUTH="$(token)"
set_login_theme "$AUTH"
upsert_idp "google" "google" "Google" "${GOOGLE_CLIENT_ID:-}" "${GOOGLE_CLIENT_SECRET:-}" "" "$AUTH"

MS_EXTRA=""
if [ -n "${MICROSOFT_TENANT_ID:-}" ]; then
  TENANT="$(escape "$MICROSOFT_TENANT_ID")"
  MS_EXTRA=",\"tenantId\":\"$TENANT\""
fi
upsert_idp "microsoft" "microsoft" "Microsoft" "${MICROSOFT_CLIENT_ID:-}" "${MICROSOFT_CLIENT_SECRET:-}" "$MS_EXTRA" "$AUTH"
echo "Federação Keycloak concluída."
