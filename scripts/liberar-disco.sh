#!/usr/bin/env bash
# Libera espacio en / y mueve Docker data-root a /home (37G libres).
# Ejecutar en una terminal interactiva:
#   bash ~/kds-microservicios/scripts/liberar-disco.sh
set -euo pipefail

echo "==> Estado inicial"
df -h / /home

echo "==> Journal + apt"
sudo journalctl --vacuum-size=50M
sudo apt-get clean
sudo apt-get autoremove -y

echo "==> Quitar snaps opcionales (Thunderbird, Postman)"
sudo snap remove thunderbird || true
sudo snap remove postman || true

echo "==> Mover containerd (sigue en / y llena el disco en builds)"
sudo systemctl stop docker docker.socket containerd || true
sudo mkdir -p /home/containerd-data
if [ -d /var/lib/containerd ] && [ ! -L /var/lib/containerd ]; then
  sudo rsync -aHAX --info=progress2 /var/lib/containerd/ /home/containerd-data/
  sudo mv /var/lib/containerd /var/lib/containerd.bak
  sudo ln -s /home/containerd-data /var/lib/containerd
fi
# Asegurar data-root de Docker en /home
sudo mkdir -p /home/docker-data
if [ -d /var/lib/docker ] && [ ! -L /var/lib/docker ]; then
  sudo rsync -aHAX --info=progress2 /var/lib/docker/ /home/docker-data/
  sudo mv /var/lib/docker /var/lib/docker.bak
fi
echo '{"data-root":"/home/docker-data"}' | sudo tee /etc/docker/daemon.json
sudo systemctl start containerd docker
sleep 2
docker info | grep -i 'Docker Root Dir'
docker ps

echo "==> Si Docker funciona, puedes borrar backups:"
echo "    sudo rm -rf /var/lib/docker.bak /var/lib/containerd.bak"

echo "==> Estado final"
df -h / /home
