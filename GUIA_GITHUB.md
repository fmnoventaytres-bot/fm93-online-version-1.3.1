# Guía: compilar la app FM93 en GitHub (repositorio nuevo)

Versión de esta guía: app 1.2.0. Todo el proceso se hace desde el navegador.

## 1. Crear el repositorio

1. En [github.com](https://github.com): `New repository`.
2. Nombre sugerido: `fm93-app-v2`. Déjalo **Private**. No marques ninguna opción de README, .gitignore ni licencia.
3. Pulsa `Create repository`.

## 2. Subir los archivos

1. Descomprime `FM93-App-Nueva.zip`. Entra en la carpeta `fm93-android`.
2. En el repositorio nuevo, pulsa `uploading an existing file`.
3. Selecciona **todo lo que hay dentro** de `fm93-android` (carpetas `app` y `store-assets`, y los archivos sueltos) y arrástralo a la página. No arrastres la carpeta `fm93-android` en sí.
4. Espera a que termine la carga. Debe verse `app/debug.keystore` en la lista. Pulsa `Commit changes`.

## 3. Crear el archivo de compilación

GitHub no siempre sube las carpetas que empiezan con punto. Se crea a mano:

1. Vuelve a la **página principal del repositorio** (el nombre arriba a la izquierda). Es importante estar en la raíz y no dentro de ninguna carpeta.
2. `Add file > Create new file`.
3. En el nombre escribe `.github/workflows/compilar-apk.yml`. Al escribir cada `/` la carpeta se separa sola.
4. Abre `compilar-apk.yml.copia.txt` (viene en el paquete), copia **todo** su contenido y pégalo en el editor.
5. `Commit changes`.

Para comprobar la ubicación: en la lista de archivos debe verse `.github/workflows` y, al entrar, solo `compilar-apk.yml`. Si ves otra carpeta `.github` adentro, quedó mal y hay que borrarla y repetir desde la raíz.

## 4. Compilar y bajar el APK

1. Pestaña **Actions**. Si GitHub pide habilitar los flujos, aceptar.
2. **Compilar APK de prueba > Run workflow > Run workflow**.
3. Espera el círculo verde (5 a 10 minutos). El título de la ejecución dice «APK de prueba, compilación N».
4. Ábrela y baja a **Artifacts**: descarga `FM93-Online-APK-N`. Dentro está `FM93-Online-compilacion-N.apk`. El número N cambia en cada ejecución, así no se confunden las versiones.
5. Pasa el APK al teléfono e instálalo.

Si el círculo sale rojo **no hay APK nuevo**: no instales el anterior. Abre el trabajo `build`, despliega el paso con la ✗ y envíame las últimas líneas.

## 5. Comprobar que es la versión nueva

Abre la app, entra en **Más** y mira abajo de todo. Debe decir
«FM93 Online · versión 1.2.0 · compilación N», con el mismo N de la ejecución.

- La primera vez, desinstala la versión anterior del teléfono. Desde ahora todos los APK de prueba usan la misma llave y se instalan encima sin desinstalar.

## 6. Cambios habituales (desde el navegador)

- Contacto y política de privacidad: `app/src/main/java/uy/fm93/radio/Config.kt`.
- Programación: `app/src/main/java/uy/fm93/radio/Schedule.kt`.
- Se edita con el lápiz del archivo y `Commit changes`. Después, repetir el paso 4.
- **Subir archivos o editarlos no compila nada**: siempre hay que ejecutar `Run workflow`.

## 7. Archivo firmado para Google Play (más adelante)

Está en la carpeta `extras`. Se explica en `LEEME.md`.
