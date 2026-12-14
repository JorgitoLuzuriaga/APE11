#!/usr/bin/env bash
set -euo pipefail
DOUGLAS="${DOUGLAS:-10.20.139.191}"
cd ~/kds-microservicios/frontend-pedidos
pkill -f 'vite --host 0.0.0.0 --port 5176' 2>/dev/null || true
pkill -f 'frontend-pedidos/node_modules/.bin/vite' 2>/dev/null || true
sleep 1
mkdir -p ~/kds-microservicios/.run-logs
# Directo a Pedidos /ws (evita bug /ws/pedidos). Menú en Douglas.
nohup env \
  VITE_PEDIDOS_API_TARGET='http://127.0.0.1:8082' \
  VITE_MENU_API_TARGET="http://${DOUGLAS}:8080" \
  npm run dev -- --host 0.0.0.0 --port 5176 \
  > ~/kds-microservicios/.run-logs/frontend-pedidos-lan.log 2>&1 &
sleep 2
tail -n 12 ~/kds-microservicios/.run-logs/frontend-pedidos-lan.log
echo
echo "Abre http://localhost:5176/ y recarga (F5). Debe pasar de Reconectando a En vivo."
