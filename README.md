# Mi Biblioteca

App Android para llevar el control de los libros que lees: cuáles tienes pendientes, en qué página vas y qué te parecieron. Tiene su propia API y base de datos. Proyecto final de Desarrollo de Software VI, Universidad Tecnológica de Panamá, 2026, hecho con apoyo de herramientas de IA.

| Inicio | Biblioteca | Detalle | Administrador |
| --- | --- | --- | --- |
| ![Inicio](docs/inicio.png) | ![Biblioteca](docs/biblioteca.png) | ![Detalle](docs/detalle.png) | ![Administrador](docs/administrador.png) |

## Funcionalidades

- Registro e inicio de sesión contra MySQL.
- Sesión local persistente en Android.
- Inicio con estadísticas reales de lectura.
- Búsqueda por título, autor o ISBN en Google Books.
- Incorporación de resultados de Google Books indicando su estado.
- Control de duplicados por ISBN y por título/autor.
- Alta manual de libros.
- Biblioteca filtrable por estado y favoritos.
- Detalle, edición, progreso, valoración, notas y eliminación de libros.
- Perfil editable, estadísticas y foto local por usuario.
- Panel administrativo visible según el rol.
- CRUD de usuarios desde el panel administrativo.

## Tecnologías

| Parte | Herramienta |
| --- | --- |
| App | Java, Android Studio, XML |
| Conexión | Retrofit y Gson |
| API | Node.js y Express |
| Base de datos | MySQL |
| Búsqueda de libros | API de Google Books |

![Navegación de la app](docs/navegacion.png)

## Estructura

```text
app/        Aplicación Android
servidor/   API REST y script de creación de MySQL
```

La aplicación Android utiliza Retrofit para sus dos servicios:

- Google Books: `https://www.googleapis.com/books/v1/`
- API local desde el emulador: `http://10.0.2.2:3000/api/`

En un teléfono físico debe reemplazarse `10.0.2.2` en
`RetrofitClient.java` por la dirección IP local del equipo que ejecuta Node.

Google Books permite búsquedas públicas sin clave. Para disponer de una cuota
asociada a un proyecto de Google, se puede definir opcionalmente
`GOOGLE_BOOKS_API_KEY=tu_clave` en `~/.gradle/gradle.properties` o como variable
de entorno antes de compilar. La clave no debe escribirse en el repositorio.

## Preparar MySQL

1. Abrir MySQL Workbench.
2. Ejecutar `servidor/init_db.sql`.
3. Copiar `servidor/.env.example` como `servidor/.env`.
4. Completar en `.env` la conexión local:

```dotenv
DB_HOST=localhost
DB_USER=tu_usuario
DB_PASSWORD=tu_contraseña
DB_NAME=mibiblioteca
DB_PORT=3306
PORT=3000
```

`init_db.sql` recrea completamente la base de datos. Debe utilizarse solamente
cuando se quiera reinicializar los datos de demostración.

Las cuentas creadas por el script son:

| Rol | Correo | Contraseña |
|---|---|---|
| Administrador | `admin@biblioteca.com` | `admin123` |
| Lector | `lector@biblioteca.com` | `lector123` |

También se puede crear un lector nuevo desde la pantalla de registro.

## Ejecutar el servidor

Desde la carpeta `servidor`:

```powershell
npm install
npm start
```

La ruta `http://localhost:3000/` debe responder que la API está funcionando.

## Ejecutar Android

1. Mantener MySQL y el servidor Node encendidos.
2. Abrir el proyecto raíz en Android Studio.
3. Iniciar un emulador Android.
4. Ejecutar la configuración `app`.
5. Iniciar sesión o registrar un lector nuevo.

Para generar el APK desde PowerShell:

```powershell
.\gradlew.bat assembleDebug
```

El resultado se genera en:

```text
app/build/outputs/apk/debug/app-debug.apk
```

## Endpoints utilizados

```text
POST   /api/auth/register
POST   /api/auth/login

GET    /api/libros?usuario_id={id}
GET    /api/libros/{id}
POST   /api/libros
PUT    /api/libros/{id}
DELETE /api/libros/{id}

GET    /api/usuarios
POST   /api/usuarios
PUT    /api/usuarios/{id}
DELETE /api/usuarios/{id}
```

Los campos de MySQL escritos con guion bajo, como `usuario_id`,
`total_paginas`, `pagina_actual` y `portada_color`, se mapean explícitamente en
el modelo Android.

## Recorrido recomendado para la demostración

1. Registrar un lector e iniciar sesión.
2. Verificar las estadísticas de Inicio.
3. Buscar un libro por título, autor e ISBN.
4. Agregarlo como Por leer, Leyendo o Leído.
5. Abrir Biblioteca y probar sus filtros.
6. Editar progreso, valoración, favorito y notas.
7. Cerrar y volver a abrir la aplicación para comprobar persistencia.
8. Entrar como administrador y crear, editar y eliminar un usuario.

## Validación realizada

- Compilación Android y generación del APK: correcta.
- Lint Android: 0 errores; quedan advertencias visuales no bloqueantes.
- Sintaxis de todos los archivos Node: correcta.
- Prueba REST real con MySQL:
  registro, login, edición de usuario, creación, consulta, edición y eliminación
  de libro, y limpieza de los datos temporales.

El proyecto no contiene todavía pruebas unitarias ni instrumentadas. La
validación actual combina compilación, Lint, revisión de código y una prueba
integral directa contra la API y MySQL.

## Cambios después de la entrega

- Las contraseñas se guardan como hash con bcrypt.
- Se agregó `servidor/.env.example`.

Tras el cambio se probaron con una base de datos real el registro, el inicio de sesión, la creación de libros y la eliminación de usuarios.

## Equipo

Diego González, Eliecer González, Melany González, Isaac Vega y Paola Patricio.
