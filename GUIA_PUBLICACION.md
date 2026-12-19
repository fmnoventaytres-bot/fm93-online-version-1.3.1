# Guía de publicación: actualizar la app FM93 en Google Play (versión 1.3.1)

Esta versión **reemplaza a la app que ya está en Google Play**. No se crea una app nueva. Para que Google la acepte como actualización tienen que coincidir tres cosas: el identificador, la firma y un número de versión mayor.

## 0. Datos de la app actual (según su ficha pública en Google Play)

| Dato | Valor |
|---|---|
| Identificador (applicationId) | `com.fm93.radio` |
| Nombre en la tienda | fm93 Online Grandes Canciones |
| Titular de la cuenta | Florencia Arezo (según la ficha) |
| Última actualización | 8 de junio de 2026 |
| Android mínimo actual | 5.0 |
| Código de versión | **no es público**: hay que verlo en Play Console |

La app nueva ya usa el identificador `com.fm93.radio` y el código de versión **100**, provisorio.

**Comprueba en Play Console el código de versión más alto ya subido** (`Prueba y lanzamiento > Producción`, historial de versiones). El nuevo debe ser mayor. Si 100 no alcanza, avísame y lo cambio.

**Necesitas acceso a esa cuenta de desarrollador.** La ficha figura a nombre de Florencia Arezo. Para subir la actualización hay que entrar a Play Console con esa cuenta, o que su titular te dé acceso (`Usuarios y permisos > Invitar usuarios`, con permiso para publicar versiones).

## 1. Averiguar cómo está firmada la app en Play (paso clave)

Entra en Play Console, abre la app y ve a `Prueba y lanzamiento > Configuración > Integridad de la app > Firma de la app`.

**Caso A: dice que Play App Signing está activo.** Google guarda la llave definitiva. Falta una llave de subida:
- Si tienes todavía la llave original con la que subías las versiones: úsala (paso 2, opción 1).
- Si no la tienes: pulsa **Solicitar restablecimiento de la clave de subida**, sube el certificado de una llave nueva (paso 2, opción 2). Google tarda unos días.

**Caso B: no está activo.** Entonces la app se firma con la llave original y **solo se puede actualizar con esa misma llave**. Hay que conseguir el archivo de esa llave. Si la app se creó con AppCreator24, es probable que la plataforma la haya generado: revisa en tu cuenta de AppCreator24 si ofrece descargar la llave (keystore) y sus contraseñas, o pregúntale a su soporte. Si esa llave no se puede recuperar, la única salida es publicar una app nueva con otro identificador, y los oyentes tendrían que instalarla de nuevo. Eso no lo recomiendo si se puede evitar.

Para saber en cuál caso estás, en esa misma pantalla verás el certificado (SHA-1) de la clave de firma. Anótalo y guárdalo: si tienes la llave original, `keytool -list -v -keystore archivo.keystore` muestra su SHA-1 y debe coincidir.

## 2. Preparar la llave de subida

**Opción 1: ya tienes la llave original (archivo `.jks` o `.keystore`).** Anota su alias y sus dos contraseñas. Salta al paso 3 con ese archivo.

**Opción 2: llave nueva (solo para el caso A con restablecimiento).** En Windows:
1. Instala Java 17 desde [adoptium.net](https://adoptium.net) (Temurin 17, `.msi`).
2. En PowerShell:
   `keytool -genkeypair -v -keystore fm93-subida.keystore -alias fm93 -keyalg RSA -keysize 2048 -validity 10000`
3. Exporta el certificado que pedirá Google:
   `keytool -export -rfc -keystore fm93-subida.keystore -alias fm93 -file certificado-subida.pem`
4. Súbelo en el formulario de restablecimiento. Mientras Google no lo apruebe, no se puede subir la versión nueva.

**Guarda el archivo de la llave y sus contraseñas con copia de respaldo en un lugar seguro.**

## 3. Cargar la llave en GitHub

Convierte el archivo a texto (en PowerShell):
`[Convert]::ToBase64String([IO.File]::ReadAllBytes("RUTA\archivo.keystore")) | Set-Clipboard`

En el repositorio: `Settings > Secrets and variables > Actions > New repository secret`. Crea:

| Nombre | Valor |
|---|---|
| `KEYSTORE_BASE64` | el texto copiado |
| `KEYSTORE_PASSWORD` | contraseña del archivo |
| `KEY_ALIAS` | el alias de la llave |
| `KEY_PASSWORD` | contraseña de la llave |

Nunca subas el archivo de la llave ni las contraseñas al repositorio.

## 4. Generar el archivo .aab

1. Desde la página principal del repositorio: `Add file > Create new file`.
2. Nombre: `.github/workflows/compilar-aab-firmado.yml`.
3. Pega el contenido de `extras/compilar-aab-firmado.yml.txt` y `Commit changes`.
4. Actions > **Compilar AAB firmado para Google Play** > Run workflow.
5. Con el círculo verde, descarga `FM93-Online-AAB`. Contiene el `.aab`.

## 5. Antes de subir: actualizar la ficha de Google Play

La ficha ya existe. Hay que ponerla al día porque la app cambió mucho:
- **Política de privacidad:** publica `privacidad.html` (como en la guía anterior) y cambia la dirección en `Contenido de la app`.
- **Anuncios:** cambia a «La app no contiene anuncios».
- **ID de publicidad:** declara que la app ya **no** lo usa.
- **Seguridad de los datos:** actualiza el formulario. La app nueva no recopila ni comparte datos.
- **Servicio en primer plano:** declara «reproducción de contenido multimedia».
- **Capturas e icono:** reemplázalos por los de la app nueva (`store-assets` tiene el icono y el gráfico destacado).
- **Novedades de esta versión:** hay un texto listo en `FICHA_GOOGLE_PLAY.md`.

## 6. Subir la versión

1. `Prueba y lanzamiento > Producción > Crear versión`.
2. Sube el `.aab`. Play debe aceptarlo si la firma y el código de versión son correctos.
3. Revisa la advertencia de **dispositivos compatibles**. La app nueva pide Android 8 o superior (la actual acepta Android 5.0). Play te dirá cuántos dispositivos dejarían de poder actualizar. Si son demasiados, dímelo y bajo el requisito.
4. Envía a revisión.

Como la app ya está publicada, la exigencia de 12 testers durante 14 días de las cuentas personales nuevas **no debería aplicarse**, porque se refiere al primer acceso a producción. Confírmalo en tu Play Console.

## 7. Qué cambia para los oyentes que ya la tienen

- La app se actualiza sola y mantiene el mismo ícono en el teléfono.
- Se pierden las **notificaciones push** que tenía la app anterior (no están en la nueva).
- Desaparece la publicidad.
- No se pierde ningún dato propio, porque la app no guarda cuentas ni datos personales.

## 8. Revisión final

- [ ] El `applicationId` es `com.fm93.radio` y el código de versión es mayor al ya subido.
- [ ] La firma coincide con lo que Play espera (paso 1).
- [ ] La app suena con Wi-Fi y con datos móviles, y «Ahorro de datos» funciona.
- [ ] La política de privacidad abre desde la app y desde la ficha.
- [ ] La programación es la real, incluidos los fines de semana.
- [ ] «Más» muestra «versión 1.3.1».
- [ ] Copia de seguridad de la llave y de sus contraseñas.
