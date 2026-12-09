# Estado de entrega — Sistema Escolar Pro 3.5.0

Fecha de preparación del paquete: 9 de diciembre de 2026.

## Contenido comprobado

- Está incluido el código fuente de escritorio en `src/main/java/`.
- En `SistemaEscolarPro.java` está el selector de perfiles con el texto «¿Qué tipo de usuario eres?».
- `Autenticacion.java` declara los perfiles `TUTOR`, `DOCENTE` y `ALUMNO`.
- Están incluidos los recursos de `src/main/resources/`, los catálogos CSV de demostración y los lanzadores de Windows, Linux y macOS.
- Está incluido el módulo fuente Android inicial en `android-app/`.
- Se integraron los itinerarios, las tareas individuales, las plantillas de pruebas y el formato de Pull Request para el equipo.

## Verificación realizada al preparar esta carpeta

- La compilación del código de escritorio se ejecutó con `BUILD_UNIX.sh` y terminó mostrando `Compilación correcta: dist/SistemaEscolarPro.jar`.
- El script compila con `javac --release 17` y genera `dist/SistemaEscolarPro.jar` desde el código fuente incluido.

## Pendiente de comprobar por el equipo

- Abrir la interfaz Swing en la laptop Linux y comprobar visualmente los tres perfiles.
- Probar inicio, cierre y persistencia en cada sistema operativo objetivo.
- Ejecutar la compilación y las pruebas de Windows en el equipo Windows.
- Sincronizar Gradle, compilar, instalar y probar la adaptación Android con Android Studio y un dispositivo o emulador.
- Registrar los resultados reales en `docs/PRUEBAS_LINUX.md`, `docs/PRUEBAS_WINDOWS.md` y `docs/PRUEBAS_ANDROID.md`.

La compilación de escritorio no significa que todas las pantallas hayan sido probadas en todos los sistemas. El informe histórico `PRUEBAS_REALIZADAS_3.5.0.md` se conserva como documentación previa; cada integrante debe repetir y registrar las pruebas en su plataforma.

## Limitaciones conocidas

- No se ha generado ni validado un APK final en esta preparación.
- No existe sincronización automática de datos entre dispositivos.
- Las credenciales listadas son cuentas de demostración, no accesos institucionales.
