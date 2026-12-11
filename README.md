# ms-plazoleta

Microservicio de **Plazoleta** del reto *Plazoleta de comidas* (Pragma).
Gestiona la creación de Restaurantes, platos y pedidos.

## Stack
- Java 21 · Spring Boot 4.2 · Gradle 9
- PostgreSQL 18 (Docker)
- Spring Data JPA · MapStruct · Lombok
- OpenAPI / Swagger (springdoc)
- JUnit 5 · Mockito · JaCoCo

## Arquitectura
Arquitectura hexagonal (puertos y adaptadores):

```
domain/          → modelo, casos de uso y puertos (api / spi). Sin dependencias de frameworks.
application/     → DTOs, handlers y mappers. Orquesta entre infraestructura y dominio.
infrastructure/  → adaptadores: REST (entrada), JPA (salida), configuración.
```

## Cómo correrlo
**Requisitos:** JDK 21 y Docker Desktop.

1. Copiar `.env.example` a `.env` y completar los valores.
2. Levantar la base de datos:
   ```
   docker compose up -d
   ```
3. Compilar y ejecutar pruebas:
   ```
   ./gradlew build
   ```
4. Ejecutar la aplicación (`FoodCourtApplication`) y abrir:
   http://localhost:8082/swagger-ui.html

Reporte de cobertura: `build/reports/jacoco/test/html/index.html`

## Decisiones técnicas
- **Plazoleta depende de Usuarios (consulta de rol por HTTP); Usuarios nunca depende de Plazoleta.**
- **PostgreSQL en lugar de MySQL:** el reto permite cualquiera de los dos. El cambio solo afecta la capa `infrastructure`, el dominio no depende del motor.
- **Java 21 y Spring Boot 4.2:** versiones LTS/vigentes con soporte, en lugar de las del arquetipo base (Java 11, Boot 2.7).
- **Credenciales por variables de entorno:** ningún secreto se versiona. `.env` está ignorado y `.env.example` sirve de plantilla.
- **`open-in-view` desactivado:** la persistencia no se filtra hasta la capa web.

## Flujo de trabajo
- Una rama por historia de usuario (`feature/HU-XX-descripcion`), integrada por Pull Request.
- Commits con [Conventional Commits](https://www.conventionalcommits.org/es/).