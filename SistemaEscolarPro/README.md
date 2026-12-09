# Sistema Escolar Pro 3.5.0

Sistema escolar desarrollado principalmente en **Java** con interfaz gráfica Swing. El programa inicia con una pantalla para elegir el perfil **Tutor, Docente o Alumno** y después muestra el acceso correspondiente.

Este repositorio reúne el código fuente, los recursos necesarios, los lanzadores de escritorio, una adaptación Android inicial y la documentación de colaboración del equipo.

## Código fuente Java

El código editable se encuentra en:

```text
src/main/java/
```

Los recursos de la aplicación están en `src/main/resources/`. El proyecto incluye `pom.xml` y scripts de compilación para construir el JAR desde los archivos `.java`.

## Perfiles de usuario

- **Tutor:** administración general de estudiantes, grupos, materias y calificaciones.
- **Docente:** consulta de materias y horario asignados y captura de calificaciones según su perfil.
- **Alumno:** consulta de su expediente y calificaciones cuando su cuenta está vinculada a una matrícula.

Las cuentas escritas en la documentación son únicamente para demostración. No son credenciales institucionales reales. No uses datos personales reales de estudiantes en este repositorio.

## Requisitos de escritorio

- JDK 17 o posterior.
- Windows, Linux o macOS con entorno gráfico compatible con Java Swing.

### Linux

Desde la carpeta raíz del proyecto:

```bash
chmod +x BUILD_UNIX.sh INICIAR_LINUX.sh
./BUILD_UNIX.sh
./INICIAR_LINUX.sh
```

### Windows

1. Instala un JDK 17 o posterior.
2. Abre una terminal nueva y comprueba `java -version` y `javac -version`.
3. Ejecuta `BUILD_WINDOWS.bat` para compilar o `INICIAR_WINDOWS.bat` para abrir el JAR ya generado.

### macOS

Con un JDK 17 o posterior instalado, permite la ejecución del lanzador y ejecútalo desde la carpeta del proyecto:

```bash
chmod +x INICIAR_MAC.command
./INICIAR_MAC.command
```

## Android

`android-app/` contiene una adaptación nativa inicial en Java para abrirse con Android Studio. No es una conversión automática de la aplicación Swing y **este paquete no incluye un APK final certificado como probado**. Consulta `android-app/README_ANDROID.md` y `docs/PRUEBAS_ANDROID.md`.

## Datos y sincronización

La aplicación de escritorio guarda sus datos localmente en el equipo del usuario. Android usa su almacenamiento privado. Actualmente no hay sincronización automática de registros entre Windows, Linux, macOS y Android. No subas al repositorio archivos locales con información real de alumnos, usuarios o calificaciones.

## Trabajo colaborativo

El repositorio está preparado para el trabajo de Daniel, Zuri y Abdiel:

- `equipo/DANIEL.md`: coordinación, núcleo Java y Windows.
- `equipo/ZURI.md`: distribución y pruebas Linux.
- `equipo/ABDIEL.md`: adaptación y pruebas Android.
- `docs/ITINERARIO_EQUIPO.md`: etapas y reglas comunes.
- `docs/FLUJO_GITHUB.md`: ramas, commits, push y Pull Requests.
- `docs/REGISTRO_CAMBIOS.md`: registro resumido de modificaciones.
- `docs/PRUEBAS_*.md`: plantillas para registrar las pruebas de cada plataforma.

Cada integrante debe trabajar en su rama y proponer sus cambios mediante un Pull Request. Daniel revisa e integra a `main`.

## Documentos principales

- `docs/ESTADO_DE_ENTREGA.md`: alcance y verificaciones de este paquete.
- `docs/SUBIR_A_GITHUB.md`: primera publicación desde Linux.
- `docs/COMPARTIR_CON_PROFESOR.md`: cómo compartir el repositorio con el profesor.
- `docs/ARQUITECTURA_MULTIPLATAFORMA.md`: organización de las plataformas.
- `CONTRIBUTING.md`: reglas para contribuir.
