# Itinerario actualizado del equipo — Sistema Escolar Pro

## Objetivo

Mantener un solo repositorio compartido con el código Java y la documentación del Sistema Escolar Pro. Cada integrante tendrá una responsabilidad y una rama de trabajo. Los cambios se registrarán con commits y se integrarán mediante Pull Requests revisados.

## Base del proyecto

La carpeta localizada que contiene el selector de perfiles es `~/Descargas/MAURO/SistemaEscolarPro_3_0`. Antes de publicarla, Daniel debe comprobar que abre correctamente y que se incluyan los archivos fuente Java. La carpeta `~/Descargas/MAURO2/SistemaEscolarPro_Windows11` no debe sustituirla automáticamente: en la revisión realizada no aparecía el selector de Tutor, Docente y Alumno.

**Importante sobre versiones:** la carpeta elegida tiene el nombre `SistemaEscolarPro_3_0`. No se debe anunciar como una versión 3.5.0 totalmente integrada hasta comparar e incorporar, con pruebas, las mejoras que existan en los respaldos o paquetes posteriores.

## Integrantes y responsabilidades

### Daniel — coordinación, núcleo Java y Windows

- Crear el repositorio privado `SistemaEscolarPro` bajo su cuenta de GitHub.
- Hacer respaldo de la carpeta fuente y subir la primera versión funcional que contiene los perfiles Tutor, Docente y Alumno.
- Mantener el núcleo Java y coordinar cambios en `src/` para evitar que dos personas editen a la vez las mismas clases.
- Preparar y probar el inicio en Windows (`.bat`) y mantener el README con instrucciones verificadas.
- Revisar Pull Requests, resolver conflictos y fusionar a `main` después de probar.
- Registrar las mejoras que se integren desde respaldos o versiones posteriores.

**Rama sugerida:** `daniel/nucleo-windows`

**Entregables:** código fuente Java base, instrucciones generales, lanzador Windows probado y registro de integración.

### Zuri — distribución y pruebas Linux

- Clonar el repositorio compartido y trabajar en `zuri/linux`.
- Revisar los lanzadores Linux que ya existan antes de crear otros; evitar duplicar scripts.
- Preparar o ajustar el lanzador Linux (`.sh`) y documentar dependencias y pasos de ejecución.
- Probar el sistema en Linux y registrar distribución, versión de Java, comandos y resultado real.
- Mantener sus cambios principalmente en `distribuciones/linux/` y `docs/PRUEBAS_LINUX.md`.
- Abrir Pull Request para que Daniel revise e integre.

**Rama sugerida:** `zuri/linux`

**Entregables:** lanzador Linux probado, instrucciones de instalación/ejecución y evidencia de pruebas.

### Abdiel — adaptación Android

- Clonar el mismo repositorio y trabajar en `abdiel/android`.
- Revisar si ya existe `android-app/` antes de crear o duplicar el módulo.
- Desarrollar la adaptación Android como proyecto Android independiente dentro de `android-app/`; la aplicación Swing de escritorio no se convierte automáticamente en APK.
- Documentar versión de Android Studio, JDK, SDK, pasos de compilación y pruebas.
- No afirmar que existe un APK terminado hasta compilarlo y probarlo realmente en emulador o dispositivo.
- Mantener los cambios del módulo Android y `docs/PRUEBAS_ANDROID.md`.
- Abrir Pull Request para revisión.

**Rama sugerida:** `abdiel/android`

**Entregables:** código fuente Android, instrucciones de compilación y resultados de pruebas; APK en una publicación de GitHub cuando esté generado y probado.

## Etapas de trabajo

1. **Respaldo y selección de base:** Daniel guarda una copia íntegra de la carpeta base y verifica el selector de perfiles.
2. **Repositorio compartido:** Daniel crea el repositorio privado vacío y sube el proyecto base. Comprueba que `src/` y los recursos necesarios estén presentes.
3. **Acceso del equipo:** Daniel invita a Zuri y Abdiel como colaboradores; cada uno acepta la invitación.
4. **Trabajo independiente:** cada integrante clona el repositorio y crea únicamente su rama asignada.
5. **Pruebas y documentación:** cada integrante llena su archivo de pruebas sin inventar resultados.
6. **Pull Request:** cada integrante explica qué cambió, qué probó y qué queda pendiente.
7. **Revisión e integración:** Daniel revisa los archivos modificados, solicita correcciones si hacen falta y fusiona a `main`.
8. **Cierre:** el equipo revisa que `main` abra y que las instrucciones correspondan a los archivos reales. Se registra la versión integrada.

## Reglas del equipo

- No trabajar directamente sobre `main`.
- No subir cambios de otra persona sin avisarle.
- Antes de empezar a editar, actualizar la rama local desde `main`.
- Hacer commits pequeños con mensajes descriptivos.
- No subir datos personales reales de estudiantes, contraseñas, tokens, archivos `.env` ni bases locales.
- No borrar ni reemplazar código de otra plataforma sin revisión del equipo.
- No marcar una prueba como exitosa si no se ejecutó.

## Criterio de terminado

Una tarea se considera terminada cuando el código está en la rama del responsable, tiene documentación suficiente, sus pruebas están registradas y el Pull Request fue revisado e integrado en `main`.
