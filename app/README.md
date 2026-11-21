# VX MUSIC V2

Aplicación Android desarrollada en Kotlin que permite buscar y explorar canciones utilizando la API de iTunes. Incluye un sistema de favoritos y almacenamiento local para poder consultar canciones guardadas incluso cuando no hay conexión a Internet.

## Características principales

- **Búsqueda de canciones:** consulta canciones mediante la API de iTunes.
- **Exploración musical:** muestra los resultados con su título, artista y portada.
- **Detalle de canciones:** permite consultar información adicional y reproducir una vista previa cuando está disponible.
- **Favoritos:** permite guardar y quitar canciones de favoritos.
- **Almacenamiento local:** utiliza Room para conservar canciones y favoritos.
- **Modo sin conexión:** permite consultar canciones almacenadas previamente que coincidan con la búsqueda.
- **Interfaz Android:** desarrollada mediante Kotlin y layouts XML.

## Tecnologías utilizadas

- Kotlin
- Android Studio
- XML
- Retrofit
- Gson
- Corrutinas de Kotlin
- Room
- Glide
- ViewModel
- StateFlow
- MediaPlayer

## Arquitectura del proyecto

El proyecto está organizado para separar las distintas responsabilidades:

- **api:** contiene la configuración de Retrofit y la interfaz para comunicarse con iTunes.
- **modelo:** contiene los modelos de datos y los componentes de Room, como las entidades, el DAO y la base de datos.
- **repositorio:** gestiona la comunicación entre la API y la base de datos local.
- **viewmodel:** administra los datos de la interfaz y los estados de carga y error.
- **adaptador:** se encarga de mostrar las canciones en las listas.
- **Activities:** gestionan las diferentes pantallas de la aplicación.

## API utilizada

La aplicación utiliza la API pública de búsqueda de iTunes:

`https://itunes.apple.com/search`

Se realiza una petición HTTP GET con parámetros como:

| Parámetro | Descripción |
|---|---|
| `term` | Término de búsqueda. |
| `country` | País de búsqueda (`es`). |
| `entity` | Tipo de contenido (`song`). |
| `limit` | Número máximo de resultados (20). |

La respuesta se recibe en formato JSON y se procesa mediante Gson.

## Cómo ejecutar el proyecto

1. Clona o descarga este repositorio.
2. Abre el proyecto desde Android Studio.
3. Espera a que Gradle sincronice las dependencias.
4. Ejecuta la aplicación en un dispositivo Android o emulador.
5. Para realizar búsquedas online, el dispositivo debe tener conexión a Internet.

## Documentación

En la carpeta `Documentacion` se incluyen los siguientes documentos:

- `Documentación_VXMusicV2.pdf`: documentación de la API utilizada.
- `MemoriaTecnica_VXMusicV2.pdf`: memoria técnica del proyecto.

---

**VX MUSIC V2** — Proyecto de desarrollo de aplicaciones multiplataforma (DAM).