# Iron Strong (app Android nativa)

App nativa en Kotlin con Jetpack Compose. Guarda tus datos en el propio teléfono.

## Obtener el APK sin instalar nada (GitHub Actions)

1. Crea un repositorio privado o público en GitHub, por ejemplo `iron-strong`.
2. Sube todo el contenido de esta carpeta a la raíz del repositorio (incluida la carpeta `.github`).
3. Entra en la pestaña **Actions**. Se ejecuta sola al subir; si no, pulsa **Run workflow**.
4. Cuando termine en verde, abre la ejecución y descarga el artefacto **iron-strong-apk**. Dentro está `app-debug.apk`.
5. Pásalo a tu teléfono e instálalo. Android pedirá permiso para instalar apps de fuentes desconocidas; acéptalo.

## Abrirlo en Android Studio (opcional)

Abre la carpeta del proyecto con Android Studio (Ladybug o más reciente), espera a que sincronice Gradle y pulsa Run.

## Notas

- Los datos se guardan en el teléfono. Si desinstalas la app, se pierden.
- La versión de depuración no se publica en Play Store. Para eso se necesita una cuenta de desarrollador de Google (pago único).
