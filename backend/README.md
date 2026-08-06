# Colegio Génesis API

API REST Spring Boot con JPA sobre MySQL, validación, seguridad JWT, autorización por roles,
errores JSON uniformes y documentación OpenAPI.

## Ejecución

Requiere Java 17+ y Maven 3.9+. Desde esta carpeta:

```powershell
mvn spring-boot:run
```

La aplicación usa por defecto `jdbc:mysql://localhost:3306/bd_colegio_genesis`,
usuario `root` y contraseña `admin`. Hibernate crea/actualiza las tablas y
`DataInitializer` carga los roles y registros de demostración cuando la base está vacía.

Se puede personalizar `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET`,
`JWT_EXPIRATION_MINUTES` y `CORS_ALLOWED_ORIGINS` mediante variables de entorno.

## Direcciones y credenciales

- API: `http://localhost:9090/api`
- Swagger UI: `http://localhost:9090/swagger-ui.html`
- OpenAPI JSON: `http://localhost:9090/v3/api-docs`

| Perfil | DNI | Contraseña |
| --- | --- | --- |
| Administrador | `12345678` | `Admin123` |
| Profesor | `68125470` | `Docente1` |
| Estudiante | `75190346` | `Alumno1` |

## Verificación

```powershell
mvn test
mvn package -DskipTests
```

Las pruebas de integración usan una instancia H2 aislada y comprueban
autenticación, persistencia, CRUD, validaciones, permisos y Swagger.
