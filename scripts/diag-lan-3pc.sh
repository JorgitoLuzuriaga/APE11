#!/usr/bin/env bash
set -euo pipefail
ME="${ME:-$(hostname -I | awk '{print $1}')}"
DOUGLAS="${DOUGLAS:-10.20.139.191}"
MARCO="${MARCO:-10.20.139.236}"
echo "Mi IP: $ME"
echo "=== listeners locales ==="
ss -tlnp | grep -E ':(5176|8080|8082|5673|5436)\s' || true
echo "=== pruebas TCP/HTTP ==="
for spec in \
  "local-caja|$ME:5176|http://$ME:5176/" \
  "local-gw|$ME:8080|http://$ME:8080/actuator/health" \
  "local-pedidos|$ME:8082|http://$ME:8082/actuator/health" \
  "douglas-menu|$DOUGLAS:8080|http://$DOUGLAS:8080/actuator/health" \
  "douglas-ui|$DOUGLAS:5174|http://$DOUGLAS:5174/" \
  "marco-cocina|$MARCO:8083|http://$MARCO:8083/actuator/health" \
  "marco-ui|$MARCO:5173|http://$MARCO:5173/" \
  "rabbit|$ME:5673|"
 do
  name=${spec%%|*}; rest=${spec#*|}; hostport=${rest%%|*}; url=${rest#*|}
  host=${hostport%:*}; port=${hostport#*:}
  if timeout 2 bash -c "echo >/dev/tcp/$host/$port" 2>/dev/null; then tcp=OK; else tcp=FAIL; fi
  if [[ -n "$url" ]]; then
    code=$(curl -s -o /dev/null -w '%{http_code}' --connect-timeout 3 "$url" || echo ERR)
    echo "$name  tcp=$tcp  http=$code  $url"
  else
    echo "$name  tcp=$tcp  $hostport"
  fi
done
