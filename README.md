# ErasMate Android

Esta es la versión Android de **ErasMate**, una app que estoy haciendo para estudiantes Erasmus que vienen a Canarias. La idea es que tengan en un mismo sitio lugares útiles: trámites, transporte, ocio, playas y restaurantes.

La he hecho para el módulo de **PGL** (Programación multimedia y dispositivos móviles) dentro del proyecto interdisciplinar de 2º DAM. No tiene base de datos propia: usa el mismo backend en Spring Boot que la versión web, que está en [erasmate-backend](https://github.com/danilogar019-dotcom/erasmate-backend).

Daniel García López · 2º DAM-T · IES El Rincón · curso 2026-2027

## Qué se puede hacer en la app

- **Iniciar sesión** con email y contraseña. El backend devuelve un token que guardo en `SharedPreferences`, así que si cierras la app y la vuelves a abrir no tienes que entrar otra vez. El token dura 10 minutos; cuando caduca, la app te devuelve al login y te avisa.
- **Gestionar lugares** (el CRUD):
  - Ver la lista de lugares y buscar por texto.
  - Añadir un lugar nuevo con su nombre, descripción, precio, ciudad y categoría.
  - Editar un lugar con el mismo formulario.
  - Borrar un lugar, con un diálogo que pregunta antes si estás seguro.
- **Guardar favoritos**: desde la lista puedes marcar un lugar como favorito, y en "Mis favoritos" ves los tuyos y puedes quitarlos. En el backend esto es la relación muchos a muchos entre usuario y lugar.

## Pantallas

La app tiene 4 actividades. Tres están hechas con XML y la de favoritos con Jetpack Compose:

| Actividad | Cómo está hecha | Para qué sirve |
|---|---|---|
| `LoginActivity` | XML con ConstraintLayout | Iniciar sesión |
| `LugaresActivity` | XML con ConstraintLayout y RecyclerView | Ver, buscar y borrar lugares, y añadirlos a favoritos |
| `FormLugarActivity` | XML con ScrollView, LinearLayout y Spinner | Crear y editar lugares |
| `FavoritosActivity` | Jetpack Compose | Ver y quitar favoritos (LazyColumn, Card y AlertDialog) |

## Cómo está organizado el código

He seguido el patrón **MVVM**. Cada pantalla tiene su `Activity` y su `ViewModel`:

- La **Activity** es la vista. Recoge lo que hace el usuario, se lo pasa al ViewModel y observa su estado (`StateFlow`) para pintar la pantalla.
- El **ViewModel** valida los datos, le pide la información al repositorio y guarda el estado de la pantalla. No toca ninguna vista, así que no hay `findViewById` ni `TextView` dentro.
- El **modelo** son las `data class` de `model/` y todo lo de `data/`, que es lo que habla con el backend usando Retrofit.

```
app/src/main/java/es/ieselrincon/dani/erasmate/
├── model/          Lugar, Ciudad, Categoria, Usuario y Login
├── data/           ApiService, RetrofitClient, ErasMateRepository y SesionManager
└── ui/
    ├── login/      LoginActivity y LoginViewModel
    ├── lugares/    LugaresActivity, LugaresViewModel y LugarAdapter
    ├── detalle/    FormLugarActivity y FormLugarViewModel
    └── favoritos/  FavoritosActivity, FavoritosViewModel y FavoritosPantalla (Compose)
```

Los textos, colores y medidas no están escritos a mano en las pantallas, sino en `res/values` (`strings.xml`, `colors.xml` y `dimens.xml`).

## Tecnologías

- Kotlin y Android Studio (minSdk 26, targetSdk 35)
- XML Views y Jetpack Compose, las dos con Material 3
- ViewModel, StateFlow y corrutinas
- Retrofit con Gson para llamar a la API
- SharedPreferences para guardar la sesión

## Cómo ponerla en marcha

1. Arranca el backend `erasmate-backend`: MariaDB en XAMPP y Spring Boot en el puerto **8081**. La primera vez carga unos datos de prueba.
2. Abre este proyecto en Android Studio y espera a que termine el Gradle sync.
3. Crea un emulador desde el Device Manager (yo he usado un Pixel 7) y pulsa **Run 'app'**.
4. Entra con el usuario de prueba:
   - Email: `demo@erasmate.com`
   - Contraseña: `erasmate2026`

La app se conecta a `http://10.0.2.2:8081/`, que es como el emulador ve el PC. Como es `http` sin cifrar, Android no lo deja pasar por defecto, así que lo he permitido solo para esa dirección en `res/xml/network_security_config.xml`. Si quieres probarla en un móvil de verdad, tienes que cambiar `BASE_URL` en `data/RetrofitClient.kt` por la IP de tu PC en la red local.

Una cosa que me pasó: con `targetSdk` 37, Android no dejaba a la app conectarse a `10.0.2.2` porque las versiones nuevas bloquean las conexiones a la red local. Por eso lo dejé en 35.

## Endpoints del backend que usa

| Método | Ruta | Para qué |
|---|---|---|
| POST | `/api/usuarios/login` | Iniciar sesión (devuelve el token y el usuario) |
| GET | `/api/lugares?texto=` | Listar y buscar lugares |
| GET | `/api/lugares/{id}` | Cargar un lugar para editarlo |
| POST | `/api/lugares` | Crear un lugar |
| PUT | `/api/lugares/{id}` | Editar un lugar |
| DELETE | `/api/lugares/{id}` | Borrar un lugar |
| GET | `/api/ciudades` y `/api/categorias` | Rellenar los desplegables del formulario |
| GET | `/api/usuarios/{id}/favoritos` | Ver los favoritos (con token) |
| POST | `/api/usuarios/{id}/favoritos/{idLugar}` | Añadir un favorito (con token) |
| DELETE | `/api/usuarios/{id}/favoritos/{idLugar}` | Quitar un favorito (con token) |
