# Master Martini Aprende

Aplicación académica para DSY1105: aprendizaje gastronómico accesible para personas mayores, aprendices y emprendimientos. Combina una app Android con cinco microservicios Spring Boot separados.

## Funciones de la app

- Registro, inicio de sesión, perfil y recuperación de contraseña.
- Roles de aprendiz, emprendedor, instructor y administrador.
- Catálogo de cursos de chocolatería, pastelería y panadería; búsqueda de recetas de una API pública.
- Inscripciones y progreso de clases sincronizados con el backend y guardados localmente con Room.
- Lecciones con fotos paso a paso y video MP4 incluido en la app.
- Guardado de fotos del resultado final con cámara o galería. La imagen queda en el dispositivo; el backend guarda sus metadatos.
- Accesos distintos para aprendiz, emprendedor/vendedor, instructor y administrador.
- El instructor crea y gestiona sus cursos; el administrador organiza todos los cursos y las cuentas de usuario.
- Vitrina informativa de ingredientes Master Martini, lista de interés y consulta al equipo de ventas; no hay pagos dentro de la app.
- Recetas con ingredientes medidos, rendimiento, preparación paso a paso y consejos.
- Comunidad privada para compartir fotos de cursos completados, dar "Me gusta" y comentar.
- Formulario de productos con cantidades y subtotal referencial; el administrador revisa la solicitud y puede abrir el correo o teléfono para responder.
- Diseño de lectura cómoda con paleta crema, cacao, terracota, pistacho y caramelo, botones grandes y navegación inferior.
- Interfaz en Jetpack Compose, navegación inferior y arquitectura MVVM.

## Estructura

```text
app/                         Android: Compose, MVVM, Room y Retrofit
backend/security-common/     JWT y seguridad compartida
backend/usuarios-service/    Usuarios, roles, perfiles y autenticación (8081)
backend/catalogo-service/    Cursos y consultas de productos (8082)
backend/inscripciones-service/ Inscripciones (8083)
backend/progreso-service/    Clases completadas (8084)
backend/resultados-service/  Resultados y comunidad (8085)
```

Cada servicio tiene su propio proyecto Spring Boot y su propia configuración de base de datos. En local usa H2; para AWS puede usar MySQL mediante variables de entorno. Los datos locales de cada H2 se guardan bajo `backend/<servicio>/data/`. Las fotos de Comunidad se guardan por defecto en `backend/resultados-service/data/comunidad/`.

## Ejecutar en Windows

Requisitos: Android Studio con Android SDK y JDK 21. Para usar la app contra el backend, primero levanta los cinco servicios, cada uno en una terminal PowerShell distinta desde la carpeta del proyecto:

```powershell
.\gradlew.bat -p backend :usuarios-service:bootRun
.\gradlew.bat -p backend :catalogo-service:bootRun
.\gradlew.bat -p backend :inscripciones-service:bootRun
.\gradlew.bat -p backend :progreso-service:bootRun
.\gradlew.bat -p backend :resultados-service:bootRun
```

Al clonar el proyecto, la app apunta por defecto al backend de demostración en AWS (`http://184.196.215.138`). La instancia EC2 debe estar encendida, con los cinco servicios activos y el grupo de seguridad permitiendo los puertos 8081-8085. Cada compañero puede ejecutar la app desde Android Studio o instalar un APK debug y registrar su propia cuenta.

Para trabajar con un backend local en el emulador, compila con `-PbackendHost=http://10.0.2.2`; esa dirección del emulador apunta a la computadora. En un teléfono físico conectado a la misma red, usa la IP local de la computadora. La variante debug permite HTTP para la demostración; release requiere HTTPS.

Las cuentas de demostración locales se crean al iniciar `usuarios-service`:

| Rol | Correo | Contraseña |
|---|---|---|
| Aprendiz | `aprendiz@demo.cl` | `Demo1234!` |
| Emprendedor | `emprendedor@demo.cl` | `Demo1234!` |
| Instructor | `instructor@demo.cl` | `Demo1234!` |
| Administrador | `admin@demo.cl` | `Demo1234!` |

## API y almacenamiento

La app usa Retrofit para llamar a las APIs del backend. Cada servicio valida un JWT y expone su documentación de endpoints en [backend/README.md](backend/README.md). La API externa TheMealDB se usa para buscar ideas de recetas. Room funciona como copia local; H2 es la base local de cada microservicio.

En AWS se prevé alojar los cinco servicios en una EC2 y asignar Elastic IP a esa instancia. EBS es almacenamiento en bloque adjunto a EC2; no es una base de datos y el programa no crea ni adjunta volúmenes automáticamente. Si se usa EBS para conservar archivos, hay que montar el volumen y configurar `COMMUNITY_MEDIA_DIR` para apuntar a la carpeta persistente de las fotos. La configuración AWS de los servicios puede conectarse a MySQL mediante variables de entorno; no se incluyen credenciales en Git.

Antes de AWS aún falta desplegar y probar en la cuenta del equipo, configurar HTTPS y un mecanismo de correo real para recuperación de contraseña. En el perfil local el código de recuperación se muestra para facilitar la demostración; el perfil AWS no lo expone.

## Compilación y validación

```powershell
.\gradlew.bat :app:assembleDebug
.\gradlew.bat :app:testDebugUnitTest
.\gradlew.bat :app:jacocoDebugUnitTestReport
.\gradlew.bat -p backend test
```

El APK debug queda en `app/build/outputs/apk/debug/app-debug.apk` y usa la firma de desarrollo de Android. La publicación final para la evaluación debe generarse como APK release firmado con la llave del equipo, que no se debe subir al repositorio.

La documentación completa de los servicios, rutas, perfiles y configuración está en [backend/README.md](backend/README.md). Créditos de fotos y video: [app/src/main/assets/media-credits.txt](app/src/main/assets/media-credits.txt).
