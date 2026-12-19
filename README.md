# Addons-MC

Aplicación Android para explorar un catálogo de addons de Minecraft y descargar archivos `.mcaddon` o `.mcpack`.

## Descargar la aplicación

Las versiones públicas estarán disponibles en [Releases](https://github.com/desafimc-svg/Addons-MC/releases). Para generar una versión, crea y publica una etiqueta con el formato `v1.0.0`; GitHub Actions compilará el APK e incluirá `Addons-MC.apk` en esa versión.

También puedes descargar el APK de depuración desde **Actions → Build APK → Artifacts**. Esta versión sirve para pruebas y no es una publicación firmada para Google Play.

## Catálogo de addons

El catálogo está en `app/src/main/assets/addons.json`. Añade entradas con enlaces HTTPS directos a archivos que tengas permiso para distribuir:

```json
[
  {
    "title": "Nombre del addon",
    "description": "Descripción breve",
    "category": "Supervivencia",
    "fileUrl": "https://example.com/addon.mcaddon"
  }
]
```

La app muestra el catálogo y descarga el archivo elegido usando el administrador de descargas de Android. Los archivos descargados aparecen en **Descargas** y pueden importarse en Minecraft si el dispositivo tiene Minecraft instalado.

## Compilar localmente

Requisitos: JDK 17, Android SDK (API 35) y Gradle 8.9.

```bash
gradle assembleDebug
```

El APK se genera en `app/build/outputs/apk/debug/app-debug.apk`.

## Contenido y atribuciones

Los addons enlazados pertenecen a sus respectivos autores; añade solo contenido que puedas distribuir y conserva las atribuciones y condiciones de cada autor.
