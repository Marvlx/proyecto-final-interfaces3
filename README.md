# Colegio Génesis

Sistema académico compuesto por una SPA Angular 22 y una API REST Spring Boot 3.
Incluye autenticación JWT, autorización por roles, persistencia JPA sobre MySQL,
documentación OpenAPI y pruebas automatizadas.

## Estructura

```text
Proyecto_final/
├── backend/   API REST, seguridad, reglas de negocio y H2
├── frontend/  interfaz Angular
└── docs/      informe vigente, rúbrica y colección de Postman
```

## Requisitos

- Java 17 o superior, Maven 3.9 o superior y MySQL 8.
- Node.js 24.15+, Node.js 22.22.3 LTS o Node.js 26; npm 10+.

Por defecto el backend usa `bd_colegio_genesis` en MySQL con el usuario `root` y
la contraseña `admin`, igual que el proyecto de ejemplo. La base se crea al iniciar
si el usuario tiene permisos. También se pueden definir `DB_URL`, `DB_USERNAME` y
`DB_PASSWORD` antes de ejecutar Maven.

## Iniciar el proyecto

Backend:

```powershell
cd backend
mvn spring-boot:run
```

Frontend, en otra terminal:

```powershell
cd frontend
npm install
npm start
```

Direcciones disponibles:

- Aplicación: `http://localhost:4200`
- API: `http://localhost:9090/api`
- Swagger UI: `http://localhost:9090/swagger-ui.html`
- OpenAPI JSON: `http://localhost:9090/v3/api-docs`

Angular consume la ruta relativa `/api`; el proxy de desarrollo la dirige al
backend.

| Perfil | DNI | Contraseña |
| --- | --- | --- |
| Administrador | `12345678` | `Admin123` |
| Profesor | `68125470` | `Docente1` |
| Estudiante | `75190346` | `Alumno1` |

## Funciones principales

- Administrador: gestiona usuarios, cursos, secciones, asignaciones, matrículas
  y calificaciones.
- Profesor: consulta sus cursos y registra notas únicamente en los cursos que
  tiene asignados.
- Estudiante: consulta su matrícula y sus calificaciones.

La autorización se comprueba tanto en las rutas Angular como en la API Spring.

## Verificación

```powershell
cd backend
mvn test
mvn package -DskipTests

cd ../frontend
npm test -- --watch=false
npm run build
```

Para probar la API manualmente, importa
`docs/postman/Colegio_Genesis.postman_collection.json`.

La arquitectura y las decisiones vigentes están resumidas en
`docs/INFORME_TECNICO.md`.
