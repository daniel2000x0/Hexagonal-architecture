# Backend Hexagonal Arquitecture

![Java](https://img.shields.io/badge/Java-25-ED8B00?logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.1-6DB33F?logo=springboot)
![Spring Security](https://img.shields.io/badge/Spring_Security-7.x-6DB33F?logo=springsecurity)
![JWT](https://img.shields.io/badge/JWT-JJWT_0.12-FF4081?logo=jsonwebtokens)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-17-4169E1?logo=postgresql)
![License](https://img.shields.io/badge/license-MIT-green)

API REST con **arquitectura hexagonal** (ports & adapters), autenticación **JWT stateless**, y autorización por rol usando Spring Boot 4.1, Spring Security 7.x y JPA.

---

## Stack

| Tecnología | Versión |
|---|---|
| Java | 25 |
| Spring Boot | 4.1.0 |
| Spring Security | 7.x |
| JPA / Hibernate | 7.x |
| H2 (dev/test) | 2.4 |
| PostgreSQL (prod) | 17 |
| JJWT | 0.12.6 |
| Lombok | — |
| Springdoc OpenAPI | 2.8.6 |
| Maven Wrapper | — |

---

## Prerequisitos

- JDK 25+
- Maven 3.9+ (o usar `mvnw`)
- Docker + Docker Compose (opcional, para PostgreSQL)

---

## Empezar

```bash
# clonar
git clone <repo-url>
cd BackendTestHexagonalArquitecture

# desarrollo con H2 en memoria
./mvnw spring-boot:run

# compilar
./mvnw clean compile

# tests
./mvnw clean test
```

### Consola H2

`http://localhost:8080/h2-console` — JDBC URL: `jdbc:h2:mem:hexagonal`

### Swagger UI

`http://localhost:8080/swagger-ui.html`

### Docker (PostgreSQL)

```bash
docker compose up --build
```

Con `SPRING_PROFILES_ACTIVE=prod` usa PostgreSQL 17. La app escucha en `http://localhost:8080`.

---

## Arquitectura Hexagonal

```
src/main/java/com/hexagonal/spring/
├── domain/                          ← Núcleo del negocio (sin dependencias externas)
│   ├── enums/                        EstadoRolPago, EstadoUsuario, TipoDetalleRol
│   ├── exception/                    CredencialesInvalidasException, CorreoDuplicadoException,
│   │                                 UsuarioNoEncontradoException, RolNoEncontradoException,
│   │                                 RolPagoNoEncontradoException
│   └── model/                        Usuario, Rol, RolPago, RolPagoDetalle
│
├── application/                      ← Casos de uso (depende solo de domain)
│   ├── ports/
│   │   ├── input/                     AutenticarUsuarioUseCase, RegistrarUsuarioUseCase,
│   │   │                              BuscarUsuarioUseCase, CrearUsuarioUseCase,
│   │   │                              ActualizarUsuarioUseCase, RolUseCase, RolPagoUseCase
│   │   └── output/                    UsuarioRepositoryPort, TokenPort, PasswordEncoderPort,
│   │                                  EmailSenderPort, RolRepositoryPort, RolPagoRepositoryPort
│   └── services/                      AuthService, UsuarioService, RolService, RolPagoService
│
└── infrastructure/                    ← Adaptadores (implementaciones concretas)
    ├── config/                        BeanConfiguration, SecurityConfig, GlobalExceptionHandler
    │   └── seeder/DataSeeder.java
    └── adapters/
        ├── input/rest/
        │   ├── AuthController, UsuarioController, RolController, RolPagoController
        │   ├── dto/                    AuthRequestDTO, AuthResponseDTO, RegisterRequestDTO,
        │   │                           UsuarioDTO, ActualizarUsuarioDTO, RolDTO,
        │   │                           RolPagoDTO, RolPagoDetalleDTO, CrearRolPagoDTO
        │   ├── filter/JwtAuthenticationFilter
        │   └── mapper/                 AuthRestMapper, UsuarioRestMapper, RolRestMapper,
        │                               RolPagoRestMapper
        └── output/
            ├── email/EmailSenderAdapter
            ├── persistence/            JPA entities, repos, adapters, mappers
            └── security/               JwtTokenAdapter, PasswordEncoderAdapter,
                                        UserDetailsServiceImpl
```

**Principio**: el dominio y la capa de aplicación *no dependen* de Spring, JPA, ni de ningún framework externo. Las dependencias apuntan hacia adentro (regla de dependencia de Clean Architecture).

---

## API Endpoints

### Autenticación (`/api/auth`)

| Método | Ruta | Auth | Descripción |
|---|---|---|---|
| POST | `/api/auth/register` | No | Registrar nuevo usuario |
| POST | `/api/auth/login` | No | Iniciar sesión → devuelve JWT |

### Usuarios (`/api/usuarios`)

| Método | Ruta | Auth | Descripción |
|---|---|---|---|
| GET | `/api/usuarios` | Cualquier token autenticado | Listar todos los usuarios |
| GET | `/api/usuarios/{id}` | Cualquier token autenticado | Buscar usuario por ID |
| POST | `/api/usuarios` | Token requerido | Crear usuario |
| PUT | `/api/usuarios/{id}` | Token requerido | Actualizar usuario |
| DELETE | `/api/usuarios/{id}` | Token requerido | Eliminar usuario |

### Roles (`/api/roles`)

| Método | Ruta | Auth | Descripción |
|---|---|---|---|
| GET | `/api/roles` | Token requerido | Listar todos los roles |
| GET | `/api/roles/{id}` | Token requerido | Buscar rol por ID |
| POST | `/api/roles` | Token requerido | Crear rol |
| PUT | `/api/roles/{id}` | Token requerido | Actualizar rol |
| DELETE | `/api/roles/{id}` | Token requerido | Eliminar rol |

### Nóminas (`/api/nominas`)

| Método | Ruta | Auth | Descripción |
|---|---|---|---|
| GET | `/api/nominas` | Token requerido | Listar todas las nóminas |
| GET | `/api/nominas/{id}` | Token requerido | Buscar nómina por ID |
| GET | `/api/nominas/usuario/{id}` | Token requerido | Nóminas por usuario |
| POST | `/api/nominas` | Token requerido | Crear nómina con detalles |
| DELETE | `/api/nominas/{id}` | Token requerido | Eliminar nómina |

> **Auth**: requests sin token → `401 Unauthorized`.  
> La autorización por rol (ADMIN/USER/RH) está en desarrollo — actualmente cualquier token autenticado tiene acceso.

---

## Flujo de autenticación

```
                          ┌──────────────────────┐
                          │   SecurityConfig      │
                          │  .httpBasic()         │
                          │  + JwtAuthFilter      │
                          └──────┬───────────────┘
                                 │
┌──────────┐    JWT    ┌────────▼────────┐    loadUserByUsername    ┌──────────────┐
│  Cliente  │ ────────►│ JwtAuthFilter   │ ──────────────────────► │ UserDetails   │
│ (Bearer)  │◄──────── │ (valida token)  │◄────────────────────── │ ServiceImpl   │
└──────────┘           └────────┬────────┘                        └──────┬───────┘
                                │                                        │
                         ┌──────▼──────┐                          ┌──────▼───────┐
                         │ Controller   │                          │ UsuarioRepo  │
                         │ (endpoints)  │                          │ (hexagonal)  │
                         └─────────────┘                          └──────────────┘
```

1. **Register** → `POST /api/auth/register` → `AuthService.registrar()` codifica la contraseña con BCrypt via `PasswordEncoderPort` y guarda el usuario.
2. **Login** → `POST /api/auth/login` → `AuthService.autenticar()` busca por email, verifica la contraseña contra el hash, y genera un JWT via `TokenPort`.
3. **Requests protegidos** → `JwtAuthenticationFilter` extrae el token del header `Authorization: Bearer <jwt>`, lo valida via `TokenPort`, carga `UserDetails` via `UserDetailsServiceImpl`, y establece el contexto de seguridad en Spring Security.
4. **Sin token** → la cadena de filtros devuelve `401 Unauthorized`.

---

## Datos semilla (DataSeeder)

Al arrancar la app con BD vacía, se crean:

| Usuario | Correo | Contraseña | Roles |
|---|---|---|---|
| Admin Sistema | `admin@hexagonal.com` | `admin123` | ADMIN, USER |
| Juan Pérez | `juan@example.com` | `123456` | USER |

Además se generan 2 nóminas demo (Junio 2026 y Mayo 2026) con ingresos y egresos para Juan Pérez.

---

## Tests

```bash
# todas las pruebas
./mvnw clean test

# solo unitarias
./mvnw test -pl . -Dtest="com.hexagonal.spring.unit.*"

# solo integración
./mvnw test -pl . -Dtest="com.hexagonal.spring.integration.*"
```

### Suite de pruebas

| Tipo | Clase | Tests | Descripción |
|---|---|---|---|
| Unitario | `AuthServiceTest` | 4 | Login exitoso, correo inexistente, password incorrecto, registro |
| Unitario | `UsuarioServiceTest` | 7 | CRUD completo con validaciones |
| Unitario | `AuthRestMapperTest` | 2 | Mapeo auth request/response con/sin roles |
| Unitario | `UsuarioRestMapperTest` | 3 | Mapeo DTO ↔ dominio |
| Unitario | `RolServiceTest` | 10 | CRUD de roles con excepciones |
| Unitario | `RolPagoServiceTest` | 10 | CRUD de nóminas con cálculos |
| Unitario | `RolRestMapperTest` | 2 | Mapeo DTO ↔ dominio de roles |
| Unitario | `RolPagoRestMapperTest` | 3 | Mapeo DTO ↔ dominio de nóminas |
| Integración | `AuthIntegrationTest` | 22 | Endpoints REST (registro, login, CRUD, autorización) |
| Integración | `DataSeederTest` | 4 | Verifica datos iniciales |
| Carga | `LoadTest` | 1 | 200 requests concurrentes a `/api/auth/login` |

**Total: ~65 tests** entre unitarios, integración y carga.

---

## Variables de entorno

| Variable | Defecto | Descripción |
|---|---|---|
| `JWT_SECRET` | `YWJjZGVm...` (256-bit HMAC-SHA Base64) | Clave secreta para firmar JWTs |
| `JWT_EXPIRATION` | `86400000` (24h) | Expiración del JWT en milisegundos |
| `DB_URL` | `jdbc:h2:mem:hexagonal` | URL de conexión a la BD |
| `DB_USERNAME` | `sa` | Usuario de BD |
| `DB_PASSWORD` | *(vacío)* | Contraseña de BD |
| `SPRING_PROFILES_ACTIVE` | `default` | Perfil activo (`dev`, `prod`, `test`) |

---

## Perfiles

| Perfil | BD | Propósito |
|---|---|---|
| `default` | H2 en memoria | Desarrollo local |
| `dev` | H2 en memoria | Desarrollo (ídem default) |
| `test` | H2 en memoria (`create-drop`) | Tests de integración |
| `prod` | PostgreSQL via Docker | Producción |

---

## Documentación

| Recurso | URL |
|---|---|
| Swagger UI | `http://localhost:8080/swagger-ui.html` |
| OpenAPI JSON | `http://localhost:8080/v3/api-docs` |
| Postman | `postman_collection.json` (raíz del proyecto) |

---

## Notas técnicas

- **Spring Security 7.x**: no incluye `UsernamePasswordAuthenticationFilter` por defecto. Se usa `.httpBasic()` para posicionar `JwtAuthenticationFilter` antes de `BasicAuthenticationFilter` en la cadena.
- **BCrypt**: las contraseñas se almacenan hasheadas con BCrypt via `PasswordEncoderPort`.
- **JaCoCo**: incompatible con Java 25 (classfile v70); eliminado del `pom.xml` hasta que haya una versión compatible.
- **Lombok**: se usa `@Data`, `@Builder`, etc. con precaución para evitar referencias circulares en entidades JPA.
- **CORS**: permitido desde cualquier origen (configurable en `SecurityConfig`).
