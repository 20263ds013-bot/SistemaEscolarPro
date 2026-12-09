# Cliente Android - Sistema Escolar Pro

Este módulo es una adaptación Android inicial del sistema escolar. Está escrito en Java para Android y reutiliza los archivos de dominio del proyecto de escritorio mediante el source set compartido configurado en `app/build.gradle.kts`.

## Qué reutiliza

- Modelos `Estudiante`, `Materia` y `Calificacion`.
- `GestorEscolar` y sus reglas de validación.
- Autenticación PBKDF2 con los perfiles Tutor, Docente y Alumno.
- Catálogo de docentes y horario del grupo de demostración.
- Persistencia CSV mediante `RepositorioCSV`.

El archivo `UTEZ_DOCENTES_DEMO_HASH.csv` se carga desde `app/src/main/assets`. `Autenticacion` cuenta con un constructor que permite recibir ese flujo de datos, sin duplicar contraseñas en texto plano.

## Funciones incluidas en esta base

- Inicio de sesión por perfil.
- Tutor: resumen, alta y consulta/eliminación de estudiantes, vinculación de una cuenta de alumno y consulta general de materias/calificaciones.
- Docente: datos del perfil, consulta del horario asignado y captura de calificaciones únicamente en las materias asignadas.
- Alumno: consulta del expediente y calificaciones al tener su cuenta vinculada a una matrícula.

La interfaz móvil es una primera adaptación. Todavía deben completarse y probarse en Android todas las operaciones CRUD y los flujos avanzados que existen en escritorio.

## Requisitos

- Android Studio.
- JDK 17.
- Android SDK Platform 35.
- Gradle 8.9 o una versión compatible con Android Gradle Plugin 8.7.3 con desugaring de bibliotecas Java.
- Android 8.0 (API 26) o posterior.

## Abrir y compilar

1. Abre la carpeta `android-app` en Android Studio.
2. Selecciona JDK 17 como Gradle JDK.
3. Permite la sincronización de Gradle e instala Android SDK 35 cuando se solicite.
4. Ejecuta la app en un emulador o dispositivo conectado.
5. Para crear el APK, usa **Build > Build Bundle(s) / APK(s) > Build APK(s)**.

El APK de depuración debe aparecer en `app/build/outputs/apk/debug/app-debug.apk` después de que la compilación finalice correctamente.

## Prueba inicial sugerida

- Tutor: `tutor1` / `Tutor123!`
- Docente: `docente1` / `123`
- Alumno: `alumno1` / `Alumno123!`

La cuenta `alumno1` inicia sin matrícula vinculada. Desde el perfil Tutor, registra un estudiante y vincula la cuenta del Alumno con su matrícula para comprobar la consulta del expediente.

## Almacenamiento

Los CSV se guardan en el almacenamiento privado de la app (`filesDir`). Los datos Android son independientes de los archivos del escritorio. No se ha añadido conexión a Internet ni servidor de sincronización.

## Importante

Este repositorio contiene el **código fuente Android**, no un APK precompilado. La generación del APK requiere Android SDK y una compilación local. Antes de una entrega formal, prueba inicio de sesión, altas, bajas, captura de calificaciones, persistencia tras cerrar la app y comportamiento en varios tamaños de pantalla.
