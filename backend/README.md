# Backend de Master Martini Aprende

Cinco aplicaciones Spring Boot independientes, Java 21, API REST, validación Jakarta, Spring Data JPA, JWT y H2 para desarrollo local. Cada servicio tiene su propio puerto y almacén; no comparte tablas ni accede directamente a las bases de los otros.

## Servicios y responsabilidades

| Servicio | Puerto local | Responsabilidad | Archivo H2 en AWS |
|---|---:|---|---|
| `usuarios-service` | 8081 | Registro, login, perfil, roles y recuperación | `/mnt/mm-usuarios/usuarios` |
| `catalogo-service` | 8082 | Cursos con contenido de clases/recetas y solicitudes de productos | `/mnt/mm-catalogo/catalogo` |
| `inscripciones-service` | 8083 | Inscripción y cancelación por usuario | `/mnt/mm-inscripciones/inscripciones` |
| `progreso-service` | 8084 | Marcar y consultar clases completadas | `/mnt/mm-progreso/progreso` |
| `resultados-service` | 8085 | Resultados y comunidad: fotos, comentarios y "Me gusta" | `/mnt/mm-resultados/resultados` |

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
| POST, PUT, DELETE | `/api/courses`, `/api/courses/{id}` | Instructor o administrador; cada curso lleva clases con pasos y contenido de receta |
| POST | `/api/contact/requests` | Usuario autenticado; guarda productos, cantidades y datos de contacto |
| GET | `/api/contact/requests/admin` | Instructor o administrador; consulta solicitudes |
| PATCH | `/api/contact/requests/admin/{id}/estado` | Instructor o administrador; marca seguimiento o cierre |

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
| DELETE | `/api/results/community/comments/{id}` | Instructor o administrador; moderar y eliminar comentario |
| GET | `/api/results/community/photos/{filename}` | Usuario autenticado; obtiene foto publicada |

Las fotos de resultados personales siguen guardadas en el teléfono. Las fotos compartidas en Comunidad sí se cargan al servicio de resultados y se guardan en `COMMUNITY_MEDIA_DIR`, por defecto `./data/comunidad` dentro de `resultados-service`. El formulario de productos guarda una solicitud para seguimiento; no envía un correo automáticamente. El instructor o administrador puede abrir el correo o teléfono registrado desde la app.

## Perfil AWS: persistencia en EBS

El perfil `aws` usa una base H2 en archivo dentro del volumen EBS dedicado a cada microservicio. Monta los cinco volúmenes antes de iniciar los servicios y usa estos puntos de montaje:

| Servicio | Archivo H2 | Volumen EBS |
|---|---|---|
| `usuarios-service` | `/mnt/mm-usuarios/usuarios` | `mm-usuarios` |
| `catalogo-service` | `/mnt/mm-catalogo/catalogo` | `mm-catalogo` |
| `inscripciones-service` | `/mnt/mm-inscripciones/inscripciones` | `mm-inscripciones` |
| `progreso-service` | `/mnt/mm-progreso/progreso` | `mm-progreso` |
| `resultados-service` | `/mnt/mm-resultados/resultados` | `mm-resultados` |

El servicio de resultados guarda las fotos de Comunidad en `/mnt/mm-resultados/comunidad`; se puede cambiar con `COMMUNITY_MEDIA_DIR`. Cada volumen debe estar formateado, montado y ser escribible por el usuario que ejecuta Spring Boot. Las entradas UUID en `/etc/fstab` permiten volver a montar los volúmenes al reiniciar la EC2.

EBS aporta almacenamiento en bloque; en esta implementación cada microservicio ejecuta H2 y guarda sus archivos de base de datos en su propio volumen. No se necesita RDS ni un servidor MySQL. El perfil desactiva H2 Console, crea/actualiza el esquema con `ddl-auto: update` y no expone el código de recuperación.

Configura `SPRING_PROFILES_ACTIVE=aws` y define un `TOKEN_SECRET` fuerte en el host antes de iniciar los servicios. No subas secretos ni archivos de llaves al repositorio. La recuperación de contraseña aún requiere integrar un proveedor de correo; el código local solo sirve para la demostración.

La aplicación Android admite configurar el host del backend durante la compilación con `-PbackendHost=http://<IP_ELASTICA>`; en modo debug usa HTTP. Para distribuir una versión release se debe configurar HTTPS.

## Pruebas y cobertura

Desde la raíz del proyecto:

```powershell
.\gradlew.bat -p backend test
```

El comando ejecuta pruebas de integración HTTP con una base H2 efímera para cada servicio, además de pruebas de JWT y permisos en `security-common`. Produce reportes JaCoCo HTML bajo `backend/<módulo>/build/reports/jacoco/test/html/index.html`. Revisa el porcentaje real en esos reportes antes de afirmar el umbral de cobertura exigido por la evaluación.
