# Contexto para Douglas — vistas y compose de integración

Fecha: 2026-11-11  
De: Jorge (ms-pedidos / frontend-pedidos)

## Resumen corto

El proyecto tiene **3 frontends** (vistas), no 2. El `compose.integration.yaml` hoy levanta cocina + pedidos, y el backend `ms-menu`, pero **no** incluye `frontend-menu`. Eso es lo que falta de tu lado si queremos la demo completa solo con `docker compose up`.

## Las 3 vistas

| Vista | Carpeta | URL típica | ¿En compose ahora? |
|-------|---------|------------|--------------------|
| Menú (admin catálogo) | `frontend-menu` | http://localhost:5174 | **No** |
| Cocina (display) | `frontend-cocina` | http://localhost:5175 | Sí |
| Pedidos / caja | `frontend-pedidos` | http://localhost:5176 | Sí |

Backend de menú sí está en compose:

- API: http://localhost:8081 (`ms-menu`)
- BD: `menu-db` en puerto host `5434`

## Por qué no está `frontend-menu` en el compose

1. El compose compartido se armó sobre todo para la **integración de cocina** (Marco): BDs, RabbitMQ, `ms-display-cocina`, `frontend-cocina`.
2. Se incluyó **`ms-menu`** porque **pedidos lo necesita en runtime** (validar productos al crear un pedido).
3. Jorge agregó **`frontend-pedidos`** al compose.
4. **`frontend-menu`** (UI de categorías/productos/disponibilidad) **aún no se dockerizó ni se registró** en `compose.integration.yaml`.

No es un bug del menú: simplemente la UI admin no está en el entorno compartido de integración.

## Flujo que ya probamos (relevante para ti)

```
Caja (frontend-pedidos)
  → consulta catálogo en ms-menu (GET /productos)
  → POST /pedidos a ms-pedidos
       → ms-pedidos valida cada producto con ms-menu (GET /productos/{id})
       → si no existe o no está disponible → 404, no crea pedido
       → si OK → guarda y publica RabbitMQ "pedido.creado"
  → ms-display-cocina lo recibe y lo muestra en frontend-cocina
```

Es decir: tu **API** ya es dependencia crítica del flujo. Tu **frontend** es la herramienta para administrar el catálogo que la caja consume.

## Cómo ver frontend-menu hoy (sin compose)

Con `ms-menu` del compose arriba (`:8081`):

```bash
cd frontend-menu
npm ci   # si hace falta
VITE_MENU_API_TARGET=http://localhost:8081 npm run dev
```

Abre: http://localhost:5174  
(Nota: el README por defecto menciona `8080`; en compose el host es **8081**.)

## Qué se pediría de tu parte (opcional, para alinear la demo)

Si quieres que menú también salga con el stack compartido, el paralelo a cocina/pedidos sería:

1. `Dockerfile` + nginx (o similar) en `frontend-menu` (como los otros frontends).
2. Servicio en `compose.integration.yaml`, p. ej. puerto **5174:80**.
3. Una línea en el `README.md` raíz con la URL.

Responsabilidad según el repo/README: **Menu lo mantiene su responsable (Douglas)**; Cocina el de display; Pedidos el de caja.

## URLs del stack de integración (cuando compose está up)

```bash
docker compose -f compose.integration.yaml up --build -d
```

- Frontend Cocina: http://localhost:5175  
- Frontend Pedidos: http://localhost:5176  
- API Menu: http://localhost:8081  
- API Cocina: http://localhost:8084/ordenes  
- API Pedidos: http://localhost:8085/pedidos  
- RabbitMQ Management: http://localhost:15673  

Guía más amplia: `docs/GUIA_INTEGRACION_DISPLAY_COCINA.md`.
