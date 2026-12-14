# APE 11 - Consenso BFT en KDS

Cuatro nodos del KDS votan si se aprueba una transacción. El coordinador es `api-gateway`; también votan `ms-menu`, `ms-pedidos` y `ms-display-cocina`. Un nodo honesto envía el mismo voto a todos. Un nodo bizantino puede enviar SI a unos y NO a otros en la misma ronda. El coordinador aprueba solo con mayoría estricta: 3 o más SI de 4.

## Requisitos

- Docker con Compose
- Java 21
- Maven

## Ejecución

```bash
cp .env.example .env
docker compose -f compose.integration.yaml up --build -d
```

```bash
cd tools/consenso-bft
./run.sh
```

## Comprobación

- Menú: http://localhost:5174
- Cocina: http://localhost:5175
- Pedidos: http://localhost:5176
- Gateway: http://localhost:8080
- Salud del coordinador: http://localhost:8080/actuator/health
