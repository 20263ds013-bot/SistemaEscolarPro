# Kit de trabajo compartido — Sistema Escolar Pro

Este kit contiene instrucciones y archivos de organización para trabajar entre Daniel, Zuri y Abdiel en **un solo repositorio de GitHub**.

## Antes de subir el proyecto

1. La carpeta localizada que contiene el selector de Tutor, Docente y Alumno es `~/Descargas/MAURO/SistemaEscolarPro_3_0`.
2. La carpeta `~/Descargas/MAURO2/SistemaEscolarPro_Windows11` fue identificada como una versión distinta que no contiene ese selector. No la uses como base principal sin comparar primero sus cambios.
3. Haz una copia de seguridad de la carpeta base antes de inicializar Git o mover archivos.
4. Sube el **proyecto fuente** (especialmente `src/`), documentación y scripts necesarios. No subas datos reales de alumnos, contraseñas reales, tokens ni archivos privados.
5. No reemplaces un `README.md`, `.gitignore` o configuración que ya exista sin revisar su contenido. Integra las plantillas de este kit con los archivos actuales.

## Archivos incluidos

- `docs/ITINERARIO_EQUIPO.md`: itinerario actualizado de los tres integrantes.
- `docs/FLUJO_GITHUB.md`: creación del repositorio, ramas, commits y Pull Requests.
- `docs/REGISTRO_CAMBIOS.md`: registro humano de cambios importantes; Git conserva además el historial automático.
- `docs/PRUEBAS_LINUX.md`, `docs/PRUEBAS_WINDOWS.md`, `docs/PRUEBAS_ANDROID.md`: plantillas para documentar pruebas reales.
- `equipo/DANIEL.md`, `equipo/ZURI.md`, `equipo/ABDIEL.md`: responsabilidades y entregables individuales.
- `plantillas/PLANTILLA_PULL_REQUEST.md`: formato de revisión antes de integrar cambios.
- `plantillas/gitignore-java-sugerido.txt`: reglas sugeridas; revisar y combinar con el `.gitignore` existente, no reemplazarlo a ciegas.

## Regla principal

Cada integrante trabaja en su propia rama y abre un Pull Request. Daniel revisa y coordina la integración a `main`. Nadie debe sobrescribir directamente el trabajo de otra persona.
