# Pruebas realizadas · Sistema Escolar Pro 3.3.0

- Compilación Java con `javac --release 17`: correcta.
- Autenticación `docente1` a `docente7` con la contraseña temporal `123`: correcta.
- Los perfiles docentes muestran nombre, materias y clases correspondientes al horario transcrito: correcto.
- Conteo de horas de horario por docente: 8 para Claudia (Tutoría + Matemáticas), 6 Física, 4 Programación, 4 Redes, 5 Comunicación, 4 Desarrollo humano y 5 Inglés.
- Cuenta general `tutor1` / `Tutor123!`: correcta.
- Cuenta de alumno `alumno1` / `Alumno123!`: correcta (requiere vinculación a matrícula para consultar datos).
- Cuentas de demostración `docente8` en adelante: bloqueadas para evitar los registros ficticios de paquetes previos que no corresponden al horario.
- Horario semanal cargado: 36 bloques con asignatura, docente, hora y aula/clave.
- El catálogo inicial de materias se precarga en 4 unidades de evaluación cuando no existen materias guardadas.
- Los promedios se calculan a partir de notas registradas; nunca se precarga una calificación inventada.

La prueba visual de apertura en el equipo final del usuario debe realizarse en su instalación Ubuntu.
