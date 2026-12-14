#!/usr/bin/env bash
DOUGLAS="${DOUGLAS:-10.20.139.191}"
GW="${GW:-10.20.139.49:8080}"
BODY='{"nombre":"Jorge Luzuriaga","email":"jorge.cors.'$(date +%s)'@kds.local","password":"ClaveSegura123"}'
BODY_BAD='{"nombre":"Jorge","email":"x","password":"ab"}'

probe() {
  local label="$1" url="$2" origin="$3"
  echo "=== $label ==="
  echo "URL=$url"
  echo "Origin=$origin"
  if [[ -n "$origin" ]]; then
    curl -s -D - -o /tmp/kds-cors-body.txt --connect-timeout 5 -X POST "$url" \
      -H 'Content-Type: application/json' \
      -H "Origin: $origin" \
      -d "$BODY_BAD" | tr -d '\r' | grep -Ei 'HTTP/|access-control-allow-origin|HTTP:' | head -10
  else
    curl -s -D - -o /tmp/kds-cors-body.txt --connect-timeout 5 -X POST "$url" \
      -H 'Content-Type: application/json' \
      -d "$BODY_BAD" | tr -d '\r' | grep -Ei 'HTTP/|access-control-allow-origin|HTTP:' | head -10
  fi
  echo -n 'body: '; head -c 220 /tmp/kds-cors-body.txt; echo; echo
}

echo "Si CORS está bien: con Origin debe responder 400 (validación), NO 403."
echo
probe "menu sin Origin" "http://$DOUGLAS:8080/auth/register" ""
probe "menu Origin localhost:5176" "http://$DOUGLAS:8080/auth/register" "http://localhost:5176"
probe "menu Origin LAN Jorge" "http://$DOUGLAS:8080/auth/register" "http://10.20.139.49:5176"
probe "menu Origin Marco" "http://$DOUGLAS:8080/auth/register" "http://10.20.139.236:5173"
probe "gateway Origin localhost:5176" "http://$GW/auth/register" "http://localhost:5176"
probe "frontend proxy Origin localhost" "http://127.0.0.1:5176/auth/register" "http://localhost:5176"
