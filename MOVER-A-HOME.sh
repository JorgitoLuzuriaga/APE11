#!/usr/bin/env bash
set -euo pipefail
SRC="/tmp/kds-microservicios-trabajo"
DEST="$HOME/kds-microservicios-trabajo"
if [ ! -d "$SRC" ]; then
  echo "No está la copia en $SRC"; exit 1
fi
if [ -e "$DEST" ]; then
  echo "Ya existe $DEST — aborto para no sobrescribir."; exit 1
fi
mv "$SRC" "$DEST"
echo "Listo: $DEST"
ls "$DEST" | head
