# FM93 Online · App Android (sin publicidad)

App nativa (Kotlin + Jetpack Compose) con el rediseño aprobado: radio en vivo, programación y contacto.
No incluye ninguna librería, permiso ni identificador publicitario.

## Qué hay que completar antes de publicar

Todo está en `app/src/main/java/uy/fm93/radio/`:

| Archivo | Qué hacer |
|---|---|
| `Config.kt` | WhatsApp, correo, sitio web e Instagram ya cargados desde fm93.uy. Falta la **URL de la política de privacidad** (obligatoria en Google Play). Lo que quede vacío no se muestra. |
| `Schedule.kt` | Cargada con lo que publica fm93.uy/programacion.html. La web no muestra la grilla completa: revisar si hay programas de fin de semana o nuevos y agregarlos. |
| `app/build.gradle.kts` | Elegir el `applicationId` definitivo (hoy `uy.fm93.radio`). **No se puede cambiar después de subir la app.** Si cambia, actualizar también `PLAY_STORE_URL` en `Config.kt`. |
| `res/drawable-nodpi/logo_badge.png`, `logo_wide.png` | Los dos logos de la radio. Para cambiarlos, reemplazar los archivos manteniendo el nombre. |

## Probar la app en tu teléfono (APK de prueba)

Guía completa para GitHub, paso a paso: **`GUIA_GITHUB.md`**.
Con Android Studio también se puede: `Build > Build APK(s)`.

## Cómo generar el archivo para Google Play (.aab)

1. Instalar [Android Studio](https://developer.android.com/studio) y abrir esta carpeta (`File > Open`). Dejar que sincronice Gradle; si propone actualizar versiones de librerías, aceptar.
2. Probar en un teléfono o emulador: reproducir, pausar, bloquear la pantalla, cerrar la app y comprobar que sigue sonando con su notificación.
3. `Build > Generate Signed App Bundle / APK > Android App Bundle`.
4. En «Create new» crear el **keystore** (archivo de firma). Guardarlo y guardar sus contraseñas en un lugar seguro y con copia de respaldo.
5. Elegir la variante `release`. Se genera `app-release.aab`.
6. Subir el `.aab` en Google Play Console (ver `FICHA_GOOGLE_PLAY.md`).

### Firma en GitHub (alternativa)

El flujo `extras/compilar-aab-firmado.yml.txt` genera el `.aab` firmado desde GitHub. Para usarlo: crear la llave con
`keytool -genkeypair -v -keystore fm93.keystore -alias fm93 -keyalg RSA -keysize 2048 -validity 10000`,
guardar el archivo y las contraseñas con copia de respaldo, convertirlo a texto (`base64 -w0 fm93.keystore`, o en PowerShell
`[Convert]::ToBase64String([IO.File]::ReadAllBytes("fm93.keystore"))`) y cargar en GitHub (`Settings > Secrets and variables > Actions`)
los secretos `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS` y `KEY_PASSWORD`. Luego crear el archivo
`.github/workflows/compilar-aab-firmado.yml` con el contenido de ese `.txt`. En cada versión nueva subir `versionCode` en `app/build.gradle.kts`.
Nunca subas el archivo `.keystore` de publicación ni las contraseñas al repositorio.

## Lista de verificación para Google Play

- Cuenta de desarrollador de Google Play activa. Si es una cuenta personal nueva, Google puede exigir una **prueba cerrada con testers** antes de la publicación: confirmarlo en Play Console.
- Nivel de API objetivo 36 (ya configurado). Google lo exige para apps nuevas desde el 31 de agosto de 2026.
- **Política de privacidad** publicada en una URL pública (modelo en `privacidad.html`).
- Formulario **Seguridad de los datos**: la app no recopila ni comparte datos. Declarar «no recopila datos».
- **Anuncios**: marcar «La app no contiene anuncios».
- Clasificación de contenido: completar el cuestionario (categoría Música y audio).
- Declaración de **servicio en primer plano** (tipo reproducción de contenido multimedia): es el que mantiene el audio sonando con la pantalla apagada.
- Capturas de pantalla de teléfono (mínimo 2), icono de 512 px y gráfico destacado de 1024×500: los dos últimos están en `store-assets/`.

## Qué se eliminó respecto de la app anterior

- Las 7 redes publicitarias (AppLovin, Unity, StartApp, AdColony, AppNext, ironSource, Wortise), el permiso de identificador publicitario y los anuncios a pantalla completa.
- Facebook SDK, Firebase y los módulos de plantilla que una radio no usa (tienda, mapa, QR, pagos con criptomonedas, perfiles de usuario, chat de usuarios).

## Fuera de la primera versión

Noticias, videos, galería y chat necesitan un servidor o feed propio. Se pueden sumar en una versión 1.1.
Tampoco incluye recordatorios por programa ni control de volumen propio (se usan los botones del teléfono).

## Importante

El código **no se pudo compilar** en el entorno donde se generó, porque no tenía acceso al SDK de Android. Al abrirlo en Android Studio puede pedir ajustes menores de versiones. Revisar en un dispositivo real antes de publicar.
