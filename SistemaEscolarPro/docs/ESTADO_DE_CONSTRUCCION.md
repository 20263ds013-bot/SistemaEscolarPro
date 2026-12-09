# Estado de construcción y validación

## Escritorio Java

- La fuente del escritorio se compiló con `javac --release 17` mediante `BUILD_UNIX.sh`.
- La prueba de humo de autenticación con almacenamiento temporal verificó los perfiles Tutor, Docente y Alumno y la separación entre roles.
- El JAR generado está en `dist/SistemaEscolarPro.jar`.
- La comprobación final de interfaz debe hacerse en una sesión gráfica del equipo de destino con Java 17 o posterior.

## Android

- Se creó el proyecto fuente `android-app/` y se vinculó con las clases compartidas del núcleo Java.
- El entorno de creación no tiene Android SDK ni Gradle instalados, por lo que aquí no se generó ni se ejecutó un APK.
- La sincronización de Gradle, compilación del APK y pruebas en emulador/dispositivo quedan como pasos obligatorios del equipo antes de declarar Android validado.

## Sincronización de datos

Los datos son locales por instalación. No se ha construido backend ni sincronización entre los tres sistemas.
