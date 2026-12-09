# Arquitectura multiplataforma

## Componentes compartidos

El núcleo Java conserva los modelos, reglas de negocio, validaciones, autenticación y persistencia CSV. La aplicación Swing sigue siendo el cliente de escritorio. El nuevo proyecto Android evita compilar el paquete Swing y reutiliza las clases del núcleo desde `src/main/java`.

## Clientes

- **Windows:** Java Swing, ejecutado mediante `INICIAR_WINDOWS.bat`.
- **Linux:** Java Swing, ejecutado mediante `INICIAR_LINUX.sh`.
- **Android:** Activity nativa Java, compilada con Android Gradle Plugin 8.7.3 y SDK 35.

## Datos

La aplicación de escritorio utiliza el directorio local del usuario. Android utiliza `Context.getFilesDir()` para guardar CSV en el almacenamiento privado de la aplicación. Cada instalación mantiene su propia copia de datos.

## Límite actual: no hay sincronización

No se ha implementado API, servidor ni base de datos central. Por ello, un registro creado en Windows no aparece automáticamente en Android o Linux. Para conseguir sincronización se debe diseñar una capa backend, autenticación por usuario, transporte HTTPS, políticas de autorización por rol, migración de datos y estrategia de conflictos.

## Seguridad

Las cuentas incluidas son solo de demostración. Antes de producción deben cambiarse las credenciales iniciales, retirar cualquier contraseña de demostración y revisar políticas de respaldo, cifrado, acceso y privacidad.
