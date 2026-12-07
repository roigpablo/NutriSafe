# NutriSafe

Aplicación Android nativa (Java) que ayuda a personas con celiaquía, alergias alimentarias o diabetes tipo 2 a planificar sus comidas y su compra con seguridad.

Proyecto final del CFGS Desarrollo de Aplicaciones Multiplataforma (DAM).

- **Alumno:** Pablo Roig Pérez
- **Tutor:** Jorge Chaves Cristobal
- **Versión:** entrega final (7 de diciembre de 2026)

## Qué hace

- **Perfil:** datos físicos, condiciones de salud (celiaquía, diabetes tipo 2), alergias (los 14 alérgenos de declaración obligatoria) y objetivo (mantener, perder o ganar peso). Calcula las calorías diarias con la fórmula de Mifflin-St Jeor.
- **Consulta de productos:** por código de barras o por nombre, con datos de Open Food Facts y caché local para usarlos sin conexión.
- **Semáforo de aptitud:** cada producto sale en verde, ámbar, rojo o gris (sin datos) según el perfil, con el motivo explicado. Gana siempre el peor nivel.
- **Umbrales de azúcar editables:** valores por defecto de 5 y 22,5 g por 100 g y límite diario de azúcares, con botón para restaurarlos.
- **Diario:** registro de lo consumido, gráfico circular de macronutrientes, gráfica de la última semana con el objetivo y alerta si se supera el límite de azúcares en perfiles con diabetes.
- **Plan semanal:** productos por día y franja, con el color del peor nivel y aviso de confirmación si un producto es rojo para el perfil.
- **Lista de la compra:** generada a partir del plan, con artículos manuales, casillas de comprado y semáforo por artículo.
- **Uso sin conexión:** diario, plan, lista y productos ya consultados funcionan en modo avión.

## Requisitos

- Android Studio reciente.
- JDK 11.
- Un emulador o un teléfono Android.

## Cómo compilar y ejecutar

1. Clona el repositorio:

   ```
   git clone https://github.com/roigpablo/NutriSafe.git
   ```

2. Ábrelo con Android Studio y espera a que termine la sincronización de Gradle.
3. Selecciona un emulador o un dispositivo y pulsa **Run**.
4. En el primer arranque hay que aceptar el aviso de uso.

## Pruebas

Hay 42 pruebas unitarias JUnit sobre la lógica de dominio: calculadora y objetivos, evaluadores del semáforo, niveles, evaluador del diario, semana y catálogos.

Desde Android Studio: clic derecho en `com.nutrisafe.domain` en `app/src/test` y **Run Tests**. Desde la terminal:

```
gradlew.bat testDebugUnitTest
```

En Linux o macOS: `./gradlew testDebugUnitTest`.

## Estructura del proyecto

Arquitectura por capas con MVVM, en `app/src/main/java/com/nutrisafe`:

| Paquete | Contenido |
|---|---|
| `ui` | Activities y adaptadores |
| `viewmodel` | ViewModels con LiveData |
| `domain` | Reglas de negocio: semáforo, calorías, objetivos, diario y semana (sin dependencias de Android) |
| `data.local` | Base de datos Room (SQLite), entidades y DAO |
| `data.remote` | Cliente Retrofit de Open Food Facts |

Tecnologías: Java, Room, Retrofit, OkHttp, Gson, ViewModel y LiveData, Material Components, MPAndroidChart y Glide.

## Control de versiones

- `main`: versión estable entregada.
- `develop`: integración.
- `feature/Rxx-nombre` y `fix/nombre`: una rama por requisito o corrección.
- Commits con el formato `tipo(código): descripción`, por ejemplo `feat(R03F01T01): evaluador de alérgenos`, para enlazarlos con el RFTP de la memoria.

## Limitaciones

- Los datos de Open Food Facts son colaborativos y pueden estar incompletos o ser erróneos. Revisa siempre la etiqueta del envase.
- El escáner de códigos de barras con la cámara (R02F01T02) no está implementado y se recoge como trabajo futuro. Mientras tanto se puede escribir el código de barras o buscar por nombre.

## Aviso legal

NutriSafe no es un producto sanitario y no sustituye el consejo de un médico o dietista. Los umbrales de azúcares son orientativos.

## Atribución

Datos de productos de [Open Food Facts](https://world.openfoodfacts.org/), disponibles bajo la licencia [ODbL](https://opendatacommons.org/licenses/odbl/1-0/). La aplicación se identifica con el User-Agent `NutriSafe/1.0` y respeta los límites de uso de la API.
