# MPAZ Ticket

Aplicación móvil Android para registrar y hacer seguimiento a las solicitudes de mantención de la **Escuela Escritora Marcela Paz** (San Bernardo). Reemplaza el aviso verbal de problemas de infraestructura, mobiliario y tecnología por un registro centralizado con número de ticket, estado, prioridad y responsable.

> Proyecto académico — DSY1105 Desarrollo de Aplicaciones Móviles, Duoc UC.
> Todos los datos de prueba (usuarios, tickets, fotos) son ficticios.

## Repositorios

| Parte | Repositorio |
|---|---|
| App móvil (este repositorio) | https://github.com/peraltastevenryo/mpaztickets |
| Microservicios Spring Boot | https://github.com/JavierCalquin/mpaztickets-backend |

## Integrantes

| Nombre | Rol en el desarrollo |
|---|---|
| Steven peralta | Base de datos , ViewModels, login/registro, cámara y galería |
| Javier Calquin | Validaciones de formularios, componentes reutilizables, animaciones, tema Material 3 |

## Funcionalidades implementadas

**Usuarios y roles**
- Registro e inicio de sesión con tres perfiles: **Usuario** (solicitante), **Responsable** (TI / auxiliar) y **Admin** (encargado de TI).
- Cada rol ve una pantalla distinta: el solicitante ve sus tickets, el responsable solo los asignados y el admin todos.

**Tickets**
- Creación de ticket con título, descripción, categoría, ubicación, prioridad y fotografía opcional.
- Número único de ticket (`#id`) y estado visible con etiqueta de color.
- El admin asigna el ticket a un responsable; el responsable actualiza el estado (Pendiente, Revisado, Asignado, En Proceso, Solucionado, Cerrado).
- Ordenamiento de la lista por prioridad (admin y responsable).
- Vista de detalle con foto ampliable.
- Operaciones CRUD completas contra los microservicios (crear, listar, editar, eliminar).

**Integración con microservicios**
- La app consume dos microservicios propios desarrollados en Spring Boot con **Retrofit** y Gson.
- Los datos de usuarios y tickets se guardan en **MySQL**, no en el teléfono.

**API externa**
- Consumo de la API pública **Open-Meteo** con Retrofit para mostrar el clima actual (temperatura, estado del cielo y viento) en una tarjeta de la app. Es independiente de los microservicios propios y maneja los estados de carga y error.

**Formularios validados**
- Validación por campo con borde rojo, ícono de error/correcto y mensaje animado.
- Lógica de validación separada de la interfaz (`validacion/Validaciones.kt`).

**Recursos nativos**
- **Cámara**: captura de foto del problema, con solicitud de permiso en tiempo de ejecución.
- **Galería**: selección de una imagen existente.

**Persistencia local**

**Animaciones**
- Mensajes de error que aparecen/desaparecen (`AnimatedVisibility`).
- Cambio de color animado del estado (`animateColorAsState`).
- Reordenamiento animado de la lista (`animateItem`).
- Transiciones entre pantallas (`ActivityOptions.makeCustomAnimation`).
- Vista previa animada de la foto con bordes redondeados.

## Arquitectura (MVVM)

```
Cliente (app Android)                         Servidor
─────────────────────                         ────────────────────────────
Screen → ViewModel → Repository → Retrofit ──► usuarios-service (:8081) ─┐
                                          ├──► tickets-service  (:8082) ─┼─► MySQL
                                          └──► Open-Meteo (API externa)  ┘
```

```
app/src/main/java/com/example/mpaztickets/
├── data/                 Model + acceso a datos
│  
│   └── Catalogos.kt                   Listas de categorías, ubicaciones y prioridades
├── validacion/
│   └── Validaciones.kt                Reglas de validación (sin dependencia de la UI)
├── ui/
│   ├── TicketViewModel.kt, UsuarioViewModel.kt, ClimaViewModel.kt
│   ├── *Screen.kt                     Pantallas Composable
│   ├── componentes/                   Composables reutilizables
│   └── theme/                         Tema Material 3
└── *Activity.kt                       Una Activity por pantalla, navegación con Intent
```


## Tecnologías

**App móvil**
- Kotlin + Jetpack Compose + Material 3

- ViewModel, StateFlow, Coroutines
- Coil (carga de imágenes)
- Activity Result API (cámara, galería y permisos)

**Microservicios**
- Java 21 + Spring Boot (Web, Data JPA, Validation, Lombok)
- MySQL / MariaDB (XAMPP)

## Endpoints

### Microservicio de usuarios — `http://localhost:8081`

| Método | Ruta | Descripción |
|---|---|---|
| POST | `/usuarios/registro` | Registra un usuario (responde 409 si el correo ya existe) |
| POST | `/usuarios/login` | Inicia sesión con `correo` y `contrasena` |
| GET | `/usuarios` | Lista todos los usuarios |
| GET | `/usuarios/rol/{rol}` | Lista usuarios por rol (por ejemplo `Responsable`) |
| GET | `/usuarios/buscar?correo=` | Busca un usuario por correo |
| GET | `/usuarios/{id}` | Obtiene un usuario |
| PUT | `/usuarios/{id}` | Actualiza un usuario |
| DELETE | `/usuarios/{id}` | Elimina un usuario |

Ejemplo de cuerpo para registrar:
```json
{"nombre":"Steven","correo":"steven@test.cl","contrasena":"1234","rol":"Admin"}
```

### Microservicio de tickets — `http://localhost:8082`

| Método | Ruta | Descripción |
|---|---|---|
| POST | `/tickets` | Crea un ticket (estado inicial `Pendiente`) |
| GET | `/tickets` | Lista tickets; admite `?solicitante=` y `?responsable=` |
| GET | `/tickets/{id}` | Obtiene un ticket |
| PUT | `/tickets/{id}` | Actualiza un ticket |
| PUT | `/tickets/{id}/asignar` | Asigna un responsable (`{"responsable":"..."}`) |
| PUT | `/tickets/{id}/estado` | Cambia el estado (`{"estado":"...","comentarios":"..."}`) |
| DELETE | `/tickets/{id}` | Elimina un ticket |

Ejemplo de cuerpo para crear:
```json
{
  "titulo": "Proyector no enciende",
  "descripcion": "El proyector de la sala 3 no prende",
  "categoria": "Tecnología",
  "ubicacion": "Sala de clases",
  "prioridad": "Alta",
  "solicitante": "ana@test.cl"
}
```

### API externa — Open-Meteo

| Método | URL |
|---|---|
| GET | `https://api.open-meteo.com/v1/forecast?latitude=-33.45&longitude=-70.66&current=temperature_2m,weather_code,wind_speed_10m` |

No requiere API key.

## Pasos para ejecutar

### Requisitos
- Android Studio (con un emulador Android 7.0 / API 24 o superior)
- JDK 21
- XAMPP (MySQL/MariaDB)
- Conexión a internet (para la API de clima)

### 1. Base de datos
1. Abrir XAMPP y presionar **Start** en **MySQL**.
2. No hay que crear nada a mano: los microservicios crean las bases `mpaz_usuarios` y `mpaz_tickets` y sus tablas al iniciar.

### 2. Microservicios
1. Clonar el backend:
   ```
   git clone https://github.com/JavierCalquin/mpaztickets-backend.git
   ```
2. Abrir cada servicio en VS Code o IntelliJ y ejecutar su clase principal (o `.\mvnw spring-boot:run` dentro de la carpeta del servicio):
   - `usuarios-service` → puerto **8081**
   - `tickets-service` → puerto **8082**
3. Esperar el mensaje `Started ... Application` en cada consola.

La conexión a MySQL se configura en `src/main/resources/application.properties` de cada servicio (usuario `root`, contraseña vacía, que es la configuración por defecto de XAMPP).

### 3. App móvil
1. Clonar este repositorio:
   ```
   git clone https://github.com/peraltastevenryo/mpaztickets.git
   ```
2. Abrir la carpeta en **Android Studio** (File → Open) y esperar el *Gradle Sync*.
3. Iniciar un **emulador**. La app accede a los microservicios mediante `http://10.0.2.2:8081` y `http://10.0.2.2:8082`, que desde el emulador apuntan al `localhost` del PC.
4. Presionar **Run ▶**.
5. Crear al menos una cuenta de cada rol desde "Crea una aqui" para probar el flujo completo:
   - Un **Usuario** crea un ticket.
   - El **Admin** lo asigna a un responsable.
   - El **Responsable** cambia su estado.

> Si se usa un teléfono físico en lugar del emulador, hay que cambiar `10.0.2.2` por la IP del PC en `data/remote/RetrofitInstance.kt` (ambos dispositivos en la misma red).

## APK firmado

El APK de release está firmado digitalmente con una llave propia (`.jks`).

| Archivo | Ubicación |
|---|---|
| APK firmado | `apk/mpaz-tickets-release.apk` |
| Llave de firma (keystore) | `app/mpaz-release.jks` |
| Configuración de firma | `app/build.gradle.kts` → bloque `signingConfigs` |

Datos de la llave: alias `mpazkey`.

Para generar el APK nuevamente:
```
.\gradlew assembleRelease
```
El resultado queda en `app/build/outputs/apk/release/app-release.apk`.

Para verificar la firma:
```
apksigner verify --verbose app-release.apk
```

### Capturas

<!-- Reemplazar con las capturas reales subidas al repositorio -->
![APK firmado y llave .jks](docs/captura-apk-jks.png)
![Verificación de firma con apksigner](docs/captura-apksigner.png)

## Pruebas unitarias

Pruebas implementadas con **Kotest** y **MockK**, más `kotlinx-coroutines-test`, sobre los Repository y ViewModel. Para ejecutarlas:
```
.\gradlew test
```

## Planificación y trabajo en equipo

- Tablero Trello: https://trello.com/b/WebKpjUk
- Control de versiones: GitHub, con ramas por funcionalidad y pull requests. Los commits de cada integrante se pueden ver en la pestaña *Contributors* de ambos repositorios.
