# MacroWater

Aplicación móvil de control de macronutrientes y agua para Android, desarrollada con Kotlin y Jetpack Compose. Permite registrar alimentos y consumo de agua por comida y por día, configurar metas nutricionales personalizadas y consultar el progreso diario, con autenticación y almacenamiento en la nube mediante Firebase.

## Características

* Autenticación con correo y contraseña (Firebase Authentication), con pantallas de inicio de sesión y registro.
* Catálogo de alimentos personalizado: alta, edición y eliminación de alimentos con su información nutricional base (calorías, proteínas, carbohidratos y grasas por 100 g).
* Registro de consumo por comida (desayuno, almuerzo, comida y cena), con cálculo proporcional de macronutrientes según los gramos realmente consumidos.
* Buscador en tiempo real para filtrar alimentos por nombre, tanto en el catálogo como al agregar un alimento a una comida.
* Requerimientos personalizables: el usuario define sus propias metas diarias de calorías, proteínas, carbohidratos, grasas y agua, reemplazando los valores por defecto.
* Registro de agua consumida durante el día, con la posibilidad de eliminar un registro individual y recalcular el total automáticamente.
* Historial navegable día por día, mostrando lo consumido de comida y agua en cada fecha, comparado contra las metas configuradas.
* Modo oscuro / claro configurable manualmente, o siguiendo el tema del sistema por defecto.
* Perfil de usuario con nombre, edad, peso y estatura.

## Reglas de negocio

* Cada alimento del catálogo guarda sus valores nutricionales por cada 100 g; al registrarlo en una comida, los macronutrientes se calculan de forma proporcional a los gramos capturados.
* Eliminar un alimento del catálogo no afecta los consumos ya registrados en días anteriores, ya que cada consumo guarda una copia de los valores nutricionales al momento de registrarse.
* Si el usuario no ha configurado sus requerimientos, la aplicación utiliza metas por defecto hasta que las personalice.
* El historial solo permite navegar hasta el día actual, sin acceso a fechas futuras.
* Cada usuario únicamente puede ver y modificar su propia información (alimentos, consumos, metas, agua y perfil), identificada mediante su `uid` de Firebase.

## Stack técnico

* Kotlin
* Jetpack Compose
* Arquitectura MVVM con Hilt (inyección de dependencias)
* Firebase Authentication
* Cloud Firestore
* Jetpack Navigation Compose
* Kotlin Coroutines y Flow
* SharedPreferences (preferencia local de modo oscuro)

## Estructura del proyecto

```
app/src/main/java/com/example/multistoreapp1001/
├── data/
│   ├── local/        # Preferencias locales (modo oscuro)
│   └── repository/    # Repositorios de acceso a Firebase (alimentos, consumos, metas, agua, perfil, auth)
├── di/                # Módulos de inyección de dependencias (Hilt)
├── domain/
│   ├── calculo/       # Cálculo de macronutrientes y resúmenes diarios
│   ├── model/         # Modelos de dominio (Alimento, Consumo, Metas, Perfil, etc.)
│   └── validacion/    # Validadores de formularios
├── navigation/         # Rutas y grafo de navegación (NavHost)
├── presentation/       # Un paquete por pantalla (ViewModel + Composable)
│   ├── auth/ login/ selectRole/ registerCustomer/ registerSeller/ registerStore/
│   ├── home/ alimentos/ comida/ requerimientos/ historial/ perfil/
│   └── component/     # Composables reutilizables (buscador, anillos de progreso, etc.)
└── ui/theme/           # Colores, tipografía y tema de Compose
```

Cada pantalla sigue el mismo patrón: un `ViewModel` (anotado con `@HiltViewModel`) que expone el estado mediante `StateFlow`, y un `Composable` que lo consume y dispara las acciones del usuario.

## Requisitos previos

* Android Studio con soporte para Kotlin `2.4.20` y Jetpack Compose.
* `compileSdk 37`, `minSdk 24`, `targetSdk 35`.
* Proyecto de Firebase con Authentication (correo/contraseña) y Cloud Firestore habilitados.
* Archivo `google-services.json` propio dentro de la carpeta `app/`, generado desde la consola de Firebase (no incluido en el repositorio).

## Puesta en marcha

```
1. Clonar este repositorio.
2. Abrir el proyecto en Android Studio.
3. Agregar tu archivo google-services.json dentro de app/.
4. Sincronizar Gradle.
5. Ejecutar la aplicación en un emulador o dispositivo físico con Android.
```

## Autor

Aldair Roman Barrera — Ingeniería en Desarrollo y Gestión de Software, Universidad Tecnológica de la Región Norte de Guerrero.
