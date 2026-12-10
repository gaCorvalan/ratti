# Instalar Ratti en el celular

Esta guía deja Ratti en tu Android y la actualiza cuando hay un release. Obtainium mira los GitHub Releases de https://github.com/gaCorvalan/ratti e instala el APK. No usa Play Store ni otra tienda.

Al terminar tenés una clave de firma guardada, cinco secrets en GitHub, un cliente Android nuevo en Google Cloud, y Obtainium apuntando a este repo.

## 1. Crear la clave, una sola vez

Android acepta una actualización solo si el APK nuevo está firmado con la misma clave que el que ya está instalado.

Guardá el archivo del keystore y la contraseña fuera de este repo. Un gestor de contraseñas sirve. Si perdés la clave, el celular rechaza el APK nuevo. Hay que desinstalar Ratti, instalar de cero y volver a entrar con Google.

`*.keystore` ya está en `.gitignore`. No lo commitees. No pegues la contraseña en el repo, en un issue ni en un chat.

En la raíz del repo:

```
./scripts/crear-keystore.sh
```

El script pide la contraseña y crea `ratti-release.keystore`. Al final imprime el alias `ratti`, la línea SHA1 y el keystore en base64.

| Dato | Dónde queda |
| --- | --- |
| `ratti-release.keystore` | En tu máquina, fuera de git |
| Contraseña | Secrets `RATTI_KEYSTORE_PASSWORD` y `RATTI_KEY_PASSWORD`. Es la misma |
| Alias `ratti` | Secret `RATTI_KEY_ALIAS` |
| Texto base64 | Secret `RATTI_KEYSTORE_BASE64` |

## 2. Cargar los secrets

En GitHub, abrí el repo, **Settings**, **Secrets and variables**, **Actions**, **New repository secret**.

Cargá estos cinco. El nombre tiene que coincidir.

| Nombre | Valor |
| --- | --- |
| `RATTI_KEYSTORE_BASE64` | El texto base64 que imprimió el script, en una sola línea |
| `RATTI_KEYSTORE_PASSWORD` | La contraseña del keystore |
| `RATTI_KEY_ALIAS` | `ratti` |
| `RATTI_KEY_PASSWORD` | La misma contraseña |
| `GOOGLE_WEB_CLIENT_ID` | El ID de cliente web. Es el mismo de `local.properties` y termina en `.apps.googleusercontent.com` |

No cargues el secreto del cliente de Google. Ese valor no se usa. El ID de cliente web no es una contraseña. Igual va como secret para que el release lo compile sin `local.properties`.

En tu máquina no cambia el flujo de debug. `./gradlew installDebug` sigue leyendo `local.properties`. Si las variables de firma no están, el build de debug y el CI siguen igual.

## 3. Agregar el SHA-1 de release en Google Cloud

Entrar con Google depende del paquete `com.gacorvalan.ratti` y de la huella SHA-1 del certificado. La clave de release tiene otra huella que la de debug. Si no la agregás, el APK del celular dice que Google no reconoció la app.

Seguí [docs/google-cloud.md](google-cloud.md), en la sección del cliente Android. Creá un cliente nuevo. No edites el de debug. La Mac lo sigue usando.

1. En Google Auth Platform, entrá a **Clientes**.
2. **Crear cliente**.
3. Tipo: **Android**.
4. Nombre: `Ratti Android release`.
5. Nombre del paquete: `com.gacorvalan.ratti`
6. Huella SHA-1: la línea SHA1 que imprimió `./scripts/crear-keystore.sh`.
7. **Crear**.

Si ya no tenés esa salida, en la carpeta del keystore:

```
keytool -list -v -alias ratti -keystore ratti-release.keystore
```

`keytool` pide la contraseña. Copiá la línea **SHA1**, con los dos puntos. No uses la línea SHA256. Tiene esta forma:

```
SHA1: AB:CD:EF:01:23:45:67:89:AB:CD:EF:01:23:45:67:89:AB:CD:EF:01
```

Si la Terminal no encuentra `keytool`, usá el de Android Studio, como en `docs/google-cloud.md`.

## 4. Sacar un release

`versionName` sale del tag. El tag `v0.2.0` publica `0.2.0`. `versionCode` es la cantidad de commits de ese tag. Cada tag nuevo, sobre un commit posterior, tiene un `versionCode` más alto, y Android acepta la actualización. Correr de nuevo el mismo tag deja el mismo `versionCode`.

Con el repo al día, en el commit que querés publicar:

```
git tag v0.2.0
git push origin v0.2.0
```

Eso corre el workflow **Release**. Arma el APK firmado y lo adjunta al GitHub Release `v0.2.0` con el nombre `ratti-v0.2.0.apk`.

El tag tiene que empezar con `v`. El primero puede ser `v0.2.0`.

Para repetir un release que falló, en GitHub abrí **Actions**, **Release**, **Run workflow**, y elegí ese tag. Si lo corrés desde la rama `main`, completá la versión sin la `v`. Por ejemplo, `0.2.0`. Esa corrida crea el release `v0.2.0`.

## 5. La app de debug y la del celular

`./gradlew installDebug` firma con la clave de debug de tu Mac. El release firma con la clave de la sección 1. Android no reemplaza una app por otra si las firmas no coinciden.

Desinstalá una vez la app de debug en el celular, antes de instalar la release. El paquete sigue siendo `com.gacorvalan.ratti`, así que el inicio de sesión de debug no cambia. El cliente Android de debug en Google Cloud sigue sirviendo en la Mac y en el emulador.

Las dos instalaciones no conviven en el mismo celular. Para volver a `installDebug` ahí, desinstalá la release y volvé a instalar la debug.

## 6. Obtainium en el celular

1. Instalá Obtainium desde https://github.com/ImranR98/Obtainium/releases. Bajá el APK de la última versión.
2. Android pide permiso para instalar desde el navegador. Aceptalo.
3. Si en el celular está la Ratti de debug, desinstalala. La sección 5 dice por qué.
4. Abrí Obtainium y tocá **+**.
5. Pegá `https://github.com/gaCorvalan/ratti`.
6. Obtainium elige la fuente GitHub. Confirmá.
7. Cuando aparezca el release, instalá Ratti.
8. Aceptá el permiso para instalar apps desde Obtainium.

Obtainium avisa cuando hay un tag nuevo. También podés actualizar la lista tirando hacia abajo.
