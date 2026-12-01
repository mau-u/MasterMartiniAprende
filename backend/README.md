# Backend de Master Martini Aprende

Cinco aplicaciones Spring Boot independientes, Java 21, API REST, validación Jakarta, Spring Data JPA, JWT y H2 para desarrollo local. Cada servicio tiene su propio puerto y almacén; no comparte tablas ni accede directamente a las bases de los otros.

## Servicios y responsabilidades

| Servicio | Puerto local | Responsabilidad | Variable JDBC AWS |
|---|---:|---|---|
| `usuarios-service` | 8081 | Registro, login, perfil, roles y recuperación | `USUARIOS_DB_URL` |
| `catalogo-service` | 8082 | Cursos y solicitudes de productos | `CATALOGO_DB_URL` |
| `inscripciones-service` | 8083 | Inscripción y cancelación por usuario | `INSCRIPCIONES_DB_URL` |
| `progreso-service` | 8084 | Marcar y consultar clases completadas | `PROGRESO_DB_URL` |
| `resultados-service` | 8085 | Resultados y comunidad: fotos, comentarios y "Me gusta" | `RESULTADOS_DB_URL` |

En local, cada servicio usa H2 en `./data/` y crea sus tablas al arrancar. Los datos de demo solo se agregan con el perfil `local`. El perfil `aws` usa MySQL y valida el esquema ya creado.

## Levantar localmente

Desde la raíz del repositorio, abre cinco terminales PowerShell y ejecuta una línea distinta en cada una:

```powershell
.\gradlew.bat -p backend :usuarios-service:bootRun
.\gradlew.bat -p backend :catalogo-service:bootRun
.\gradlew.bat -p backend :inscripciones-service:bootRun
.\gradlew.bat -p backend :progreso-service:bootRun
.\gradlew.bat -p backend :resultados-service:bootRun
```

El inicio está listo cuando Gradle muestra `Started ...Application`. Las credenciales locales de demo son las cuatro listadas en el README raíz, todas con contraseña `Demo1234!`. El catálogo añade cursos de demostración que todavía no existan.

## Rutas principales

Todas las rutas salvo registro, login y recuperación requieren `Authorization: Bearer <token>`.

### Usuarios — `http://localhost:8081`

| Método | Ruta | Acceso |
|---|---|---|
| POST | `/api/auth/register` | Público; registro de aprendiz/emprendedor |
| POST | `/api/auth/login` | Público; devuelve JWT |
| POST | `/api/auth/password/forgot` | Público; solicita recuperación |
| POST | `/api/auth/password/reset` | Público; cambia clave con código |
| GET, PUT | `/api/users/me` | Usuario autenticado |
| GET | `/api/admin/users` | Administrador |
| PATCH, DELETE | `/api/admin/users/{id}/role`, `/api/admin/users/{id}` | Administrador |

### Catálogo — `http://localhost:8082`

| Método | Ruta | Acceso |
|---|---|---|
| GET | `/api/courses`, `/api/courses/{id}` | Usuario autenticado |
| POST, PUT, DELETE | `/api/courses`, `/api/courses/{id}` | Instructor o administrador |
| POST | `/api/contact/requests` | Usuario autenticado; guarda productos, cantidades y datos de contacto |
| GET | `/api/contact/requests/admin` | Administrador; consulta solicitudes |
| PATCH | `/api/contact/requests/admin/{id}/estado` | Administrador; marca seguimiento o cierre |

### Inscripciones — `http://localhost:8083`

| Método | Ruta | Acceso |
|---|---|---|
| GET | `/api/enrollments/me` | Aprendiz o emprendedor |
| POST, DELETE | `/api/enrollments/{cursoId}` | Aprendiz o emprendedor |

### Progreso — `http://localhost:8084`

| Método | Ruta | Acceso |
|---|---|---|
| GET | `/api/progress/me`, `/api/progress/{cursoId}` | Aprendiz o emprendedor |
| PUT | `/api/progress/{cursoId}/lessons/{numero}` | Aprendiz o emprendedor; cuerpo `{"completada":true}` o `false` |

### Resultados — `http://localhost:8085`

| Método | Ruta | Acceso |
|---|---|---|
| POST | `/api/results` | Aprendiz o emprendedor |
| GET | `/api/results/me` | Aprendiz o emprendedor |
| DELETE | `/api/results/{id}` | Dueño del resultado |
| GET | `/api/results/community/posts` | Usuario autenticado; últimas 50 publicaciones |
| POST | `/api/results/community/posts` | Usuario autenticado; foto JPG, PNG o WebP de hasta 8 MB |
| POST, DELETE | `/api/results/community/posts/{id}/likes` | Usuario autenticado; agregar o quitar "Me gusta" |
| POST | `/api/results/community/posts/{id}/comments` | Usuario autenticado; agregar comentario |
| GET | `/api/results/community/photos/{filename}` | Usuario autenticado; obtiene foto publicada |

Las fotos de resultados personales siguen guardadas en el teléfono. Las fotos compartidas en Comunidad sí se cargan al servicio de resultados y se guardan en `COMMUNITY_MEDIA_DIR`, por defecto `./data/comunidad` dentro de `resultados-service`. El formulario de productos guarda una solicitud para seguimiento administrativo; no envía un correo automáticamente. El administrador puede abrir el correo o teléfono registrado desde la app.

## Perfil AWS: base de datos y EBS

Configura `SPRING_PROFILES_ACTIVE=aws` y variables de entorno en el host. No subas contraseñas, tokens ni archivos de llaves al repositorio.

El perfil `aws` de este proyecto espera una base MySQL. EBS es un volumen de almacenamiento en bloque que se monta en la EC2: no crea una base de datos ni reemplaza al motor MySQL. Si la pauta pide un EBS por microservicio, cada volumen y punto de montaje se configura en AWS; este código no crea ni conecta los volúmenes. Para conservar las fotos de Comunidad, monta el volumen elegido y define `COMMUNITY_MEDIA_DIR` con su ruta. La ruta de almacenamiento para las bases H2 de cada servicio también tendría que configurarse si finalmente deciden mantener H2 en el servidor.

Las siguientes variables muestran la alternativa MySQL que ya admite el perfil `aws`; la arquitectura final debe seguir lo que indicó el profesor sobre persistencia con EBS.

Para cada servicio se requieren `<SERVICIO>_DB_URL`, `<SERVICIO>_DB_USERNAME` y `<SERVICIO>_DB_PASSWORD`, además de `TOKEN_SECRET` compartido. Ejemplo de forma JDBC, reemplazando host y nombre de DB:

```text
USUARIOS_DB_URL=jdbc:mysql://<endpoint-rds>:3306/mastermartini_usuarios
CATALOGO_DB_URL=jdbc:mysql://<endpoint-rds>:3306/mastermartini_catalogo
INSCRIPCIONES_DB_URL=jdbc:mysql://<endpoint-rds>:3306/mastermartini_inscripciones
PROGRESO_DB_URL=jdbc:mysql://<endpoint-rds>:3306/mastermartini_progreso
RESULTADOS_DB_URL=jdbc:mysql://<endpoint-rds>:3306/mastermartini_resultados
```

Si el equipo además decide usar RDS/MySQL, se puede usar un endpoint por servicio o bases lógicas separadas dentro de una instancia compartida. En ambos casos cada microservicio debe conservar credenciales y permisos limitados a su propia base. El grupo de seguridad debe aceptar conexiones solo desde la EC2 de backend; no abras MySQL a `0.0.0.0/0`.

El perfil AWS desactiva H2 Console, usa `ddl-auto: validate` y no expone el código de recuperación. Aún falta integrar un proveedor de correo para que recuperación de contraseña funcione en AWS; el ejemplo local devuelve el código solo para la demostración.

## Pruebas y cobertura

Desde la raíz del proyecto:

```powershell
.\gradlew.bat -p backend test
```

El comando ejecuta pruebas de integración HTTP con una base H2 efímera para cada servicio, además de pruebas de JWT y permisos en `security-common`. Produce reportes JaCoCo HTML bajo `backend/<módulo>/build/reports/jacoco/test/html/index.html`. Revisa el porcentaje real en esos reportes antes de afirmar el umbral de cobertura exigido por la evaluación.
