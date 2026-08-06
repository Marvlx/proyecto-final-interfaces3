# Colegio Génesis - frontend Angular

SPA Angular 22 para usuarios, cursos y procesos académicos. Se simplificó como
aplicación de navegador: no incluye el servidor SSR generado que el producto no
necesita.

## Ejecución

Requiere Node.js 24.15+, Node.js 22.22.3 LTS o Node.js 26.

```powershell
npm install
npm start
```

Abrir `http://localhost:4200`. La aplicación usa `/api` y el proxy de Angular
la dirige a `http://localhost:9090`; el backend debe estar en ejecución.

## Arquitectura

```text
src/app/
├── core/
│   ├── config/          # ruta base relativa de la API
│   ├── guards/          # AuthGuard, LoginGuard y RoleGuard
│   ├── interceptors/    # JWT y control global de 401
│   ├── models/          # contratos tipados, incluida la sesión
│   ├── validators/      # validaciones asíncronas reutilizables
│   └── services/        # servicio HTTP por entidad
├── features/            # auth, dashboard, usuarios, cursos y académico
│   └── */               # lógica .ts y plantilla .html por pantalla
├── layout/              # shell del área autenticada
└── shared/              # pipe, directiva, iconos y utilidades
```

La organización conserva el patrón del proyecto Angular de referencia: modelos,
servicios, guards, interceptores y validadores viven en `core`; cada pantalla
mantiene separadas su lógica TypeScript y su plantilla HTML. Los estilos visuales
continúan centralizados en `src/styles.css` para preservar exactamente el diseño.

La sesión se conserva en `localStorage`. `AuthService` valida la expiración y
decodifica correctamente Base64URL; el interceptor evita tratar un 401 del
propio login como una sesión vencida.

## Verificación

```powershell
npm test -- --watch=false
npm run build
```

Resultado verificado el 5 de agosto de 2026: 7 pruebas en 4 archivos y
compilación SPA correctas. Las pruebas cubren arranque, pipe, promedio ponderado
y sesión JWT.
