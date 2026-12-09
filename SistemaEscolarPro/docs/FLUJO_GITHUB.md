# Guía práctica de GitHub para el equipo

## 1. Crear el repositorio (Daniel)

1. Entrar a GitHub e iniciar sesión.
2. Pulsar `+` y elegir `New repository`.
3. Nombre: `SistemaEscolarPro`.
4. Descripción: `Sistema escolar en Java con perfiles de Tutor, Docente y Alumno; trabajo multiplataforma del equipo.`
5. Elegir **Private** para que el código del equipo no sea público mientras trabajan.
6. Para subir una carpeta que ya contiene archivos, crear el repositorio **vacío**: dejar sin marcar README, `.gitignore` y licencia. Así se evitan conflictos con archivos locales existentes.
7. Pulsar `Create repository`.

Documentación oficial: https://docs.github.com/en/repositories/creating-and-managing-repositories/quickstart-for-repositories

## 2. Preparar y subir la carpeta base desde Linux (Daniel)

La carpeta candidata que contiene el selector de perfiles es:

```bash
cd ~/Descargas/MAURO/SistemaEscolarPro_3_0
```

Primero haz respaldo (si ya existe un respaldo con ese nombre, utiliza otro nombre):

```bash
cp -a ~/Descargas/MAURO/SistemaEscolarPro_3_0 \
  ~/Descargas/SistemaEscolarPro_3_0_RESPALDO_GITHUB
```

Revisa que estás en la carpeta correcta y qué se va a subir:

```bash
pwd
ls -la
git status --short
find . -type f \( -iname 'alumnos.csv' -o -iname 'usuarios.csv' \
  -o -iname '.env' -o -iname '*.jks' -o -iname '*.keystore' \) -print
```

Si `git status` responde que no es un repositorio, inicializa Git:

```bash
if [ ! -d .git ]; then git init; fi
```

Antes de agregar todos los archivos, revisa que no se incluyan datos privados, cuentas reales, tokens, archivos locales de alumnos ni contraseñas. No elimines archivos del proyecto solo por ser CSV: algunos CSV pueden ser recursos de demostración necesarios. Revisa cada caso.

Después de crear el repositorio vacío en GitHub, copia la URL HTTPS del repositorio y reemplaza `USUARIO` por el nombre de cuenta de Daniel:

```bash
git add .
git status
```

Revisa la lista que aparecerá. Si es correcta:

```bash
git commit -m "Subir versión base con selector de perfiles"
git branch -M main
git remote add origin https://github.com/USUARIO/SistemaEscolarPro.git
git push -u origin main
```

Si `git remote add origin` dice que `origin` ya existe, no lo repitas: revisa primero con `git remote -v` y corrige la URL solo si corresponde.

GitHub puede pedir autenticación en el navegador o un token. Nunca pegues contraseñas ni tokens en el chat ni los guardes dentro del código.

## 3. Invitar a Zuri y Abdiel (Daniel)

En el repositorio: `Settings` → `Collaborators` (o `Collaborators and teams`) → `Add people`. Busca el nombre de usuario exacto de GitHub de cada compañero y envía la invitación. Cada uno debe aceptarla.

Guía oficial: https://docs.github.com/en/repositories/managing-your-repositorys-settings-and-features/repository-access-and-collaboration/inviting-collaborators-to-a-personal-repository

## 4. Clonar el proyecto (Zuri y Abdiel)

Cada colaborador ejecuta una vez:

```bash
git clone https://github.com/USUARIO/SistemaEscolarPro.git
cd SistemaEscolarPro
```

Cambiar `USUARIO` por la cuenta propietaria del repositorio. En Windows también se puede clonar desde GitHub Desktop.

Configura la identidad de Git en cada computadora, usando el nombre del integrante y el correo asociado a su cuenta GitHub:

```bash
git config --global user.name "Nombre del integrante"
git config --global user.email "CORREO-ASOCIADO-A-GITHUB"
```

Cada integrante debe escribir sus propios datos; no uses la cuenta ni el correo de Daniel para los demás. Así los commits pueden atribuirse correctamente.

## 5. Crear una rama personal

Daniel:

```bash
git switch -c daniel/nucleo-windows
```

Zuri:

```bash
git switch -c zuri/linux
```

Abdiel:

```bash
git switch -c abdiel/android
```

Cada persona debe crear su rama una sola vez. No cree una segunda rama con el mismo nombre.

## 6. Guardar cambios y publicarlos

Después de editar y probar:

```bash
git status
git add ruta/del/archivo
 git commit -m "Describir el cambio realizado"
git push -u origin NOMBRE-DE-LA-RAMA
```

Ejemplos de mensajes:

- `Documentar inicio y pruebas en Linux`
- `Agregar módulo inicial de Android`
- `Corregir selector de perfiles en escritorio`
- `Actualizar lanzador de Windows`

Para cambios posteriores en una rama ya publicada, basta con `git push`.

## 7. Abrir Pull Request

1. En GitHub, abrir `Pull requests` → `New pull request`.
2. Seleccionar como base `main` y como comparación la rama del integrante.
3. Explicar qué archivos cambió y qué pruebas ejecutó.
4. Asignar a Daniel como revisor si la opción está disponible.
5. Crear el Pull Request. No pulsar `Merge` hasta que el cambio haya sido revisado.

Guía oficial del flujo con ramas y Pull Requests: https://docs.github.com/en/pull-requests/concepts/writing-code-for-a-project

## 8. Actualizar la rama principal

Después de que un Pull Request se integre, cada integrante puede actualizar su copia local:

```bash
git switch main
git pull origin main
```

Antes de cambiar de rama, guarda o confirma tus cambios locales para no perderlos.

## 9. Ver el registro de modificaciones

Historial resumido:

```bash
git log --oneline --decorate --graph --all
```

Ver qué cambió en el último commit:

```bash
git show --stat
```

Git registra automáticamente autor, fecha, mensaje y diferencias de cada commit. Además, el archivo `docs/REGISTRO_CAMBIOS.md` sirve para explicar en lenguaje sencillo las mejoras importantes.
