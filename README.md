# ms-plazoleta

Microservicio de **Plazoleta** del reto *Plazoleta de comidas* (Pragma).
Gestiona la creación de Restaurantes, platos y pedidos.

## Stack
- Java 21 · Spring Boot 4.2 · Gradle 9
- PostgreSQL 18 (Docker)
- Spring Data JPA · MapStruct · Lombok
- Spring Security · OAuth2 Resource Server (validación de JWT RS256)
- OpenAPI / Swagger (springdoc)
- JUnit 5 · Mockito · JaCoCo

## Arquitectura
Arquitectura hexagonal (puertos y adaptadores):

```
domain/          → modelo, casos de uso y puertos (api / spi). Sin dependencias de frameworks.
application/     → DTOs, handlers y mappers. Orquesta entre infraestructura y dominio.
infrastructure/  → adaptadores: REST y seguridad (entrada), JPA, cliente HTTP de Usuarios y usuario autenticado (salida), configuración.
```

## Cómo correrlo
**Requisitos:** JDK 21 y Docker Desktop.

1. Copiar `.env.example` a `.env` y completar los valores.
2. Copiar la llave pública de `ms-plazoleta-usuarios` (solo la pública, nunca la privada):
   ```
   mkdir keys
   copy ..\ms-plazoleta-usuarios\keys\public.pem keys\public.pem
   ```
   La carpeta `keys/` está en `.gitignore`.
3. Levantar `ms-mensajeria` (8083) para que funcione la notificación de pedido listo (HU-14) y `ms-trazabilidad` (8084) para que se registren los cambios de estado de los pedidos (HU-17). Si alguno no responde, la operación devuelve `503` y no se guarda nada.
4. Levantar la base de datos:
   ```
   docker compose up -d
   ```
5. Compilar y ejecutar pruebas:
   ```
   ./gradlew build
   ```
6. Ejecutar la aplicación (`FoodCourtApplication`) y abrir:
   http://localhost:8082/swagger-ui.html

Reporte de cobertura: `build/reports/jacoco/test/html/index.html`

## Autenticación
Este servicio **no emite tokens**: el login se hace en `ms-plazoleta-usuarios` (`POST /api/v1/auth/login`). Aquí solo se valida el JWT recibido en `Authorization: Bearer <token>` (en Swagger, botón **Authorize**): firma con la llave pública, expiración y emisor (`ms-plazoleta-users`).

| Endpoint | Acceso |
|---|---|
| `POST /api/v1/restaurants` | Solo `ADMIN` |
| `GET /api/v1/restaurants?page=0&size=10` | Solo `CUSTOMER` |
| `GET /api/v1/restaurants/{restaurantId}/dishes?categoryId=&page=0&size=10` | Solo `CUSTOMER` |
| `POST /api/v1/orders` | Solo `CUSTOMER`, sin otro pedido en proceso |
| `GET /api/v1/orders?status=PENDING&page=0&size=10` | Solo `EMPLOYEE`, y solo ve los pedidos de su restaurante |
| `PATCH /api/v1/orders/{orderId}/assignment` | Solo `EMPLOYEE`, sobre pedidos pendientes de su restaurante |
| `PATCH /api/v1/orders/{orderId}/ready` | Solo `EMPLOYEE` asignado al pedido; genera el pin y avisa al cliente por SMS |
| `PATCH /api/v1/orders/{orderId}/delivery` | Solo `EMPLOYEE` del restaurante del pedido; exige el pin que recibió el cliente |
| `PATCH /api/v1/orders/{orderId}/cancellation` | Solo `CUSTOMER`, sobre sus propios pedidos y solo si están pendientes |
| `POST /api/v1/restaurants/{restaurantId}/dishes` | Solo `OWNER`, y debe ser dueño del restaurante |
| `PATCH /api/v1/dishes/{dishId}` | Solo `OWNER`, y debe ser dueño del restaurante del plato |
| `PATCH /api/v1/dishes/{dishId}/status` | Solo `OWNER`, y debe ser dueño del restaurante del plato |
| Swagger (`/swagger-ui.html`, `/v3/api-docs`) | Público |
| Cualquier otro endpoint | Usuario autenticado |

Respuestas: **401** si el token falta, es inválido o expiró; **403** si el rol no tiene permiso o el propietario no es dueño del restaurante.

El usuario actual se obtiene del claim `sub` del token. Al consultar `ms-plazoleta-usuarios`, el token del usuario se reenvía en la petición.

## Decisiones técnicas
- **Plazoleta depende de Usuarios (consulta de rol por HTTP); Usuarios nunca depende de Plazoleta.**
- **PostgreSQL en lugar de MySQL:** el reto permite cualquiera de los dos. El cambio solo afecta la capa `infrastructure`, el dominio no depende del motor.
- **Java 21 y Spring Boot 4.2:** versiones LTS/vigentes con soporte.
- **Credenciales por variables de entorno:** ningún secreto se versiona. `.env` está ignorado y `.env.example` sirve de plantilla.
- **`open-in-view` desactivado:** la persistencia no se filtra hasta la capa web.
- **Solo llave pública (RS256):** este servicio verifica tokens pero no puede emitirlos; la llave privada vive únicamente en Usuarios. La validación es local, sin llamar a Usuarios en cada petición.
- **Autorización en dos capas:** el rol se valida en la `SecurityFilterChain` (infraestructura); la propiedad del restaurante es regla de negocio y se valida en los casos de uso.
- **Habilitar/deshabilitar plato es borrado lógico:** el plato nunca se elimina de la base de datos (los pedidos históricos lo referencian); el campo `active` decide si se muestra a los clientes. El endpoint recibe el estado deseado (`{"active": false}`) en vez de "alternar", para que repetir la petición no cambie el resultado (idempotencia).
- **Trazabilidad síncrona y al final:** cada cambio de estado de un pedido (crear, asignar, listo, entregar, cancelar) se envía a `ms-trazabilidad` después del `UPDATE` y dentro de la misma transacción. Si la trazabilidad falla, se hace rollback y se responde `503`, así nunca queda un pedido con un estado que no aparezca en su historial. La hora del cambio la pone Plazoleta con su `Clock`, como `Instant` (UTC). Cada traza lleva también el `ownerId` del restaurante para la eficiencia (HU-18). De armarla se encarga el servicio de dominio `OrderStatusChangeRecorder`, que usan los cinco casos de uso. La mejora natural es el patrón Outbox con un evento asíncrono.

## Flujo de trabajo
- Una rama por historia de usuario (`feature/HU-XX-descripcion`), integrada por Pull Request.
- Commits con [Conventional Commits](https://www.conventionalcommits.org/es/).