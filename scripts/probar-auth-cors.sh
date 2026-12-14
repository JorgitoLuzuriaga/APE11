#!/usr/bin/env bash
set -euo pipefail
DOUGLAS="${DOUGLAS:-10.20.139.191}"
EMAIL="prueba.cors.$(date +%s)@kds.local"
echo "Probando registro en http://$DOUGLAS:8080/auth/register"
echo "email=$EMAIL"
echo
echo '--- sin Origin (esperado 400 o 201) ---'
curl -s -w '\nHTTP:%{http_code}\n' --connect-timeout 5 -X POST "http://$DOUGLAS:8080/auth/register" \
  -H 'Content-Type: application/json' \
  -d "{\"nombre\":\"Prueba\",\"email\":\"$EMAIL\",\"password\":\"ab\"}" | tail -5
echo
echo '--- con Origin Jorge :5176 ---'
curl -s -w '\nHTTP:%{http_code}\n' --connect-timeout 5 -X POST "http://$DOUGLAS:8080/auth/register" \
  -H 'Content-Type: application/json' \
  -H 'Origin: http://10.20.139.49:5176' \
  -d "{\"nombre\":\"Jorge Luzuriaga\",\"email\":\"jorge.lan.$(date +%s)@kds.local\",\"password\":\"ClaveSegura123\"}" | tail -8
echo
echo '--- con Origin Marco :5173 ---'
curl -s -w '\nHTTP:%{http_code}\n' --connect-timeout 5 -X POST "http://$DOUGLAS:8080/auth/register" \
  -H 'Content-Type: application/json' \
  -H 'Origin: http://10.20.139.236:5173' \
  -d "{\"nombre\":\"Marco\",\"email\":\"marco.lan.$(date +%s)@kds.local\",\"password\":\"ClaveSegura123\"}" | tail -8
