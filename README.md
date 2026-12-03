# ErasMate Android

App Android de **ErasMate**, una guía para estudiantes Erasmus en Canarias (trámites, transporte, ocio, playas y restaurantes).
Forma parte del proyecto interdisciplinar de 2º DAM (módulo **PGL**, Programación multimedia y dispositivos móviles) y usa el mismo backend Spring Boot que la versión web ([erasmate-backend](https://github.com/danilogar019-dotcom/erasmate-backend)).

Autor: Daniel García López, 2º DAM-T, IES El Rincón, curso 2026-2027.

## Funcionalidades

- **Login** con email y contraseña contra el backend. La sesión (token JWT) se guarda en `SharedPreferences`, así que no hace falta volver a entrar al abrir la app. Si el token caduca (10 minutos), la app vuelve al login y avisa al usuario.
- **CRUD de lugares**:
  - **Read**: lista de lugares con buscador por texto.
  - **Create**: formulario para añadir un lugar nuevo (nombre, descripción, precio, ciudad y categoría).
  - **Update**: el mismo formulario sirve para editar un lugar existente.
  - **Delete**: borrar un lugar con diálogo de confirmación.
- **Favoritos** del usuario (relación N:M usuario-lugar): añadir desde la lista y consultar o quitar en la pantalla "Mis favoritos".

## Pantallas (4 actividades)

| Actividad | Interfaz | Descripción |
|---|---|---|
| `LoginActivity` | XML (ConstraintLayout) | Inicio de sesión |
| `LugaresActivity` | XML (ConstraintLayout + RecyclerView) | Lista, búsqueda, borrar y añadir a favoritos |
| `FormLugarActivity` | XML (ScrollView + LinearLayout + Spinner) | Crear y editar lugares |
| `FavoritosActivity` | **Jetpack Compose** | Lista de favoritos con LazyColumn, Card y AlertDialog |

## Arquitectura: MVVM

Cada pantalla tiene su `Activity` (la vista) y su `ViewModel`:

- La **Activity** recoge las acciones del usuario y se las pasa al ViewModel, y observa su estado (`StateFlow`) para actualizar la interfaz.
- El **ViewModel** valida los datos, pide la información al repositorio y expone el estado. No conoce las vistas (no usa `findViewById` ni `TextView`).
- El **modelo** son las `data class` de `model/` y el acceso a datos de `data/` (Retrofit + repositorio).

```
app/src/main/java/es/ieselrincon/dani/erasmate/
├── model/          Lugar, Ciudad, Categoria, Usuario, Login (data class)
├── data/           ApiService (Retrofit), RetrofitClient, ErasMateRepository, SesionManager
└── ui/
    ├── login/      LoginActivity + LoginViewModel
    ├── lugares/    LugaresActivity + LugaresViewModel + LugarAdapter
    ├── detalle/    FormLugarActivity + FormLugarViewModel
    └── favoritos/  FavoritosActivity + FavoritosViewModel + FavoritosPantalla (Compose)
```

Los textos, colores y medidas están en `res/values` (`strings.xml`, `colors.xml`, `dimens.xml`).

## Tecnologías

- Kotlin, Android Studio, minSdk 26, targetSdk 35
- XML Views con Material 3 y Jetpack Compose (Material 3)
- ViewModel, StateFlow y corrutinas
- Retrofit + Gson para consumir la API REST
- SharedPreferences para guardar la sesión

## Instalación y ejecución

1. Arrancar el backend `erasmate-backend` (MariaDB en XAMPP y Spring Boot en el puerto **8081**). Al arrancar por primera vez carga datos de prueba.
2. Abrir este proyecto en Android Studio y esperar a que termine el Gradle sync.
3. Crear un emulador (Device Manager, por ejemplo un Pixel 7) y pulsar **Run 'app'**.
4. Entrar con el usuario de prueba:
   - Email: `demo@erasmate.com`
   - Contraseña: `erasmate2026`

La app se conecta a `http://10.0.2.2:8081/`, que es la dirección del PC visto desde el emulador. El tráfico `http` sin cifrar solo está permitido hacia esa dirección (`res/xml/network_security_config.xml`). Para usar un móvil real hay que cambiar `BASE_URL` en `data/RetrofitClient.kt` por la IP del PC en la red local.

## Endpoints que usa

| Método | Ruta | Uso |
|---|---|---|
| POST | `/api/usuarios/login` | Login (devuelve token y usuario) |
| GET | `/api/lugares?texto=` | Listar y buscar lugares |
| GET | `/api/lugares/{id}` | Cargar un lugar para editarlo |
| POST | `/api/lugares` | Crear lugar |
| PUT | `/api/lugares/{id}` | Editar lugar |
| DELETE | `/api/lugares/{id}` | Borrar lugar |
| GET | `/api/ciudades`, `/api/categorias` | Desplegables del formulario |
| GET | `/api/usuarios/{id}/favoritos` | Favoritos del usuario (con token) |
| POST | `/api/usuarios/{id}/favoritos/{idLugar}` | Añadir favorito (con token) |
| DELETE | `/api/usuarios/{id}/favoritos/{idLugar}` | Quitar favorito (con token) |
