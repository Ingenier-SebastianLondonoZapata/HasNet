# Agenda Ya

Aplicación web (extensión de HasNet que también funciona sola): pedidos por QR para restaurantes y agendamiento con bot para barberías y negocios similares.

## Reglas
- Responder y nombrar todo en español.
- No agregar comentarios ni javadoc en el código.
- Arquitectura hexagonal estricta:
  - `dominio`: Java puro, sin dependencias. Entidades, value objects y reglas (licencia, disponibilidad, choques de citas).
  - `aplicacion`: casos de uso y puertos (`puertos/entrada`, `puertos/salida`). Sin Spring.
  - `adaptadores`: Spring. `entrada/rest`, `salida/mysql` y luego Google Calendar, LLM, mensajería.
  - `arranque`: `main`, configuración y creación de los casos de uso como `@Bean`.
  - Las dependencias van hacia adentro: adaptadores → aplicacion → dominio.
- Única base de datos: HSPagos (PagosHasNet, en AWS). Tablas propias con prefijo `ag`. De las tablas de pagos solo se lee (`bdClientes`, `bdPagos`).
- Las fechas de `bdPagos` son texto `dd/MM/yyyy`.
- La licencia replica la regla de HasNet (`controladorInicioSesion`): días = fechaLimite − hoy; si es negativo y supera la gabela, queda bloqueada.
- HasNet nunca se conecta a la base para esto: consume la API (`/api/interno/**`, encabezado `X-Clave-Interna`) y los eventos de `agEventos`.
- Credenciales solo en `agendaya.properties` (fuera del repo) o en variables de entorno. Nunca en código.
- Los cambios de esquema van como script fechado en `sql/` y se revisan antes de ejecutarse en AWS.
- El bot (LLM) solo interpreta y redacta; la disponibilidad y las validaciones las decide el dominio.

## Compilar y ejecutar
- `compilar.bat build` (fija JAVA_HOME al JDK 21; el JAVA_HOME del usuario es Java 8 para HasNet).
- `compilar.bat :arranque:bootRun` con `AGENDAYA_CONFIG` apuntando al archivo de configuración.

## API
- Interna (`X-Clave-Interna`): `POST /api/interno/empresas`, `POST /api/interno/empresas/{id}/clave-api`, `GET /api/interno/licencias/{idCliente}`.
- Empresa (`X-Clave-Empresa`, clave propia por empresa, en BD solo su SHA-256): `GET /api/empresa`, `PUT /api/empresa/menu`, `PUT|GET /api/empresa/mesas`, `POST /api/empresa/mesas/{id}/token`, `GET /api/empresa/mesas/{id}/qr`, `GET /api/empresa/qr`, `GET /api/empresa/eventos`, `POST /api/empresa/eventos/{id}/entregado`, `POST /api/empresa/pedidos/{id}/confirmar|rechazar`.
- Interna también: `POST /api/interno/empresas/{id}/usuarios` (crea el primer administrador).
- Sesión: `POST /api/sesion` {usuario, clave, recordar} → token (12 h, o 30 días si recordar); `GET|DELETE /api/sesion`, `PUT /api/sesion/clave`. El token viaja en `Authorization: Bearer`; en BD (`agSesiones`) solo su SHA-256. Contraseñas PBKDF2-SHA256 en `agUsuarios`; 5 fallos bloquean 15 min. Usuario único global.
- Roles: `ADMIN` todo (y `GET|POST /api/empresa/usuarios`, `PUT /api/empresa/usuarios/{id}`); `MESERO` pedidos, ver menú y `PUT /api/empresa/menu/productos/{id}/disponible`. La clave de empresa (`X-Clave-Empresa`) es para HasNet y actúa como administrador. Un admin no puede quitarse el rol ni desactivarse. Clave inválida o sesión vencida → 401; sin permiso → 403.
- Panel (sesión de usuario): `GET /api/empresa/menu`, `POST /api/empresa/menu/productos`, `PUT /api/empresa/menu/productos/{id}`, `POST /api/empresa/mesas`, `PUT /api/empresa/mesas/{id}`, `GET /api/empresa/pedidos?horas=`. Página `/panel` (static/panel.*). Códigos automáticos `AY-n` para productos y mesas creados en el panel.
- Pública: `GET /api/publico/mesas/{token}/menu`, `GET /api/publico/restaurantes/{token}/menu`, `POST /api/publico/pedidos`, `GET /api/publico/pedidos/{token}`. Páginas `/m/{token}` (mesa) y `/p/{token}` (general).
- Sincronizar menú/mesas es total: lo que no llega se desactiva (nunca se borra). Precios siempre del servidor. Pedido entra POR_CONFIRMAR.
- Mesas se identifican por `codigoExterno` = `bdmesas.Id` de HasNet; productos por `codigo` = `bdproductos.Codigo`.

## Fases
1. Base: licencia desde pagos y salud. ✔
2. Restaurante: API y página QR ✔. Falta integrar HasNet (sincronizar menú/mesas, recoger eventos y crear la orden en la mesa).
3. Agenda manual: servicios, recursos (barberos), horarios y reservas web.
4. Google Calendar: OAuth por empresa y freeBusy.
5. Bot en chat web, luego WhatsApp.
