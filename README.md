# Herramientas V1

API REST de utilidades matemáticas construida con **Spring Boot** y **Arquitectura Hexagonal** (Puertos y Adaptadores).

---

## Stack

- **Java 27** · **Spring Boot 4.2** · **Gradle**
- **Spring WebMVC** · **Spring Data JPA** · **Jakarta Validation**
- **MySQL** (Docker Compose) · **H2** (consola de desarrollo)
- **Springdoc OpenAPI / Swagger UI** · **Lombok**

---

## Estructura del proyecto

```text
src/main/java/com/herramientas/v1/
├── Areas/          # Cálculo de áreas geométricas
├── Derivadas/      # Derivación numérica (4 métodos)
├── Integrales/     # Estructura hexagonal lista para implementar
└── shared/
    ├── config/     # Configuración OpenAPI / Swagger
    └── exception/  # Excepciones personalizadas y GlobalExceptionHandler

scripts/
└── new-module.sh   # Generador de carpetas hexagonales para nuevos módulos
```

Cada módulo sigue el patrón hexagonal:

```text
<Modulo>/
├── domain/         # Modelos inmutables y excepciones de dominio
├── application/    # Casos de uso (port/in, port/out) y servicios
└── infra/          # Adaptadores de entrada (web/dto) y salida (math, persistence/jpa)
```

---

## Inicio rápido

### 1. Levantar base de datos (opcional si ya tienes MySQL local)

```bash
docker compose up -d
```

### 2. Ejecutar la aplicación

```bash
./gradlew bootRun
```

### 3. Documentación interactiva

- **Swagger UI:** `http://localhost:8080/swagger-ui.html`
- **OpenAPI JSON:** `http://localhost:8080/v3/api-docs`

---

## Endpoints

### Áreas (`/areas`)

| Método | Ruta | Body JSON |
| :--- | :--- | :--- |
| `POST` | `/areas/area-cuadrado` | `{ "lado": 5.0 }` |
| `POST` | `/areas/area-circulo` | `{ "radio": 3.0 }` |
| `POST` | `/areas/area-triangulo` | `{ "base": 6.0, "altura": 4.0 }` |
| `POST` | `/areas/area-rectangulo` | `{ "base": 8.0, "altura": 3.0 }` |

### Derivadas (`/derivadas`)

| Método | Ruta | Descripción |
| :--- | :--- | :--- |
| `POST` | `/derivadas/diferencias-finitas` | Progresiva, regresiva, central (`default`) y 5 puntos |
| `POST` | `/derivadas/interpolacion-polinomica` | Polinomio de Lagrange a partir de puntos `(x, y)` |
| `POST` | `/derivadas/interpolacion-polinomica/funcion` | Polinomio de Lagrange muestreando `f(x)` |
| `POST` | `/derivadas/richardson` | Extrapolación recursiva de Richardson ($O(h^{2n})$) |
| `POST` | `/derivadas/paso-complejo` | Derivada por paso complejo $\operatorname{Im}(f(x+ih))/h$ |
| `POST` | `/derivadas/comparar` | Ejecuta y compara los 4 métodos sobre la misma función |

**Ejemplo (`POST /derivadas/paso-complejo`):**

```json
{
  "expresion": "exp(x) / (sin(x)^3 + cos(x)^3)",
  "x": 1.5,
  "h": 1e-20
}
```

**Sintaxis soportada en `expresion`:**
- Operadores: `+`, `-`, `*`, `/`, `^`, paréntesis y multiplicación implícita (`2x`, `3sin(x)`)
- Variable y constantes: `x`, `pi`, `e`
- Funciones: `sin`/`sen`, `cos`, `tan`, `asin`, `acos`, `atan`, `sinh`, `cosh`, `tanh`, `exp`, `ln`/`log`, `log10`, `sqrt`, `abs`

---

## Manejo de errores

Todas las excepciones son interceptadas por `GlobalExceptionHandler` y devuelven un JSON uniforme:

```json
{
  "timestamp": "2026-12-06T23:45:00",
  "status": 422,
  "error": "Unprocessable Content",
  "code": "MATHEMATICAL_ERROR",
  "message": "Division entre cero durante la evaluacion de la funcion",
  "path": "/derivadas/paso-complejo"
}
```

---

## Crear un nuevo módulo hexagonal

```bash
./scripts/new-module.sh <NombreModulo>              # Solo carpetas
./scripts/new-module.sh <NombreModulo> --tests      # Incluye espejo en src/test/java
./scripts/new-module.sh <NombreModulo> --gitkeep    # Agrega .gitkeep en carpetas vacías
```
