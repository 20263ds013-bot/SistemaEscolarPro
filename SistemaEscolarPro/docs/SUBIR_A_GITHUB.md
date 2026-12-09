# Primera publicación en GitHub desde Linux — Daniel

## Antes de empezar

1. Descarga y extrae el ZIP de entrega.
2. Abre la carpeta `SistemaEscolarPro` que contiene directamente `README.md`, `pom.xml`, `src/`, `android-app/`, `docs/` y los lanzadores.
3. En GitHub crea un repositorio vacío llamado `SistemaEscolarPro`. Para iniciar, usa visibilidad privada y deja desactivadas las casillas de README, `.gitignore` y licencia: esos archivos ya están en esta carpeta.
4. Copia la URL HTTPS del repositorio, por ejemplo `https://github.com/USUARIO/SistemaEscolarPro.git`, reemplazando `USUARIO` por tu cuenta.

## Publicar el código fuente

Abre una terminal dentro de la carpeta raíz `SistemaEscolarPro` y ejecuta:

```bash
git --version
```

Si Git está disponible, ejecuta:

```bash
git init
git branch -M main
git add .
git status
```

Revisa la lista de archivos que se van a subir. No continúes si aparecen expedientes, listas reales de estudiantes, contraseñas personales, tokens, archivos `.env` o información privada.

Si la lista está correcta, guarda y publica el primer registro:

```bash
git commit -m "Publicar base Java de Sistema Escolar Pro 3.5.0"
git remote add origin https://github.com/USUARIO/SistemaEscolarPro.git
git push -u origin main
```

Sustituye la URL del ejemplo por la URL real de tu repositorio. Si `origin` ya existe, revisa `git remote -v` antes de cambiarlo. GitHub puede abrir el navegador para autenticarte; nunca pongas tu contraseña o token dentro del código ni lo compartas por chat.

## Comprobar la publicación

En GitHub, recarga la página del repositorio. Debes ver en la raíz `README.md`, `pom.xml`, `src/`, `android-app/`, `docs/`, `equipo/` y los lanzadores.

El primer commit quedará visible en el historial. Para ver quién hizo los cambios y cuándo:

```bash
git log --oneline --decorate --graph --all
```

## Invitar al equipo

En GitHub abre `Settings` → `Collaborators` → `Add people`. Busca el usuario exacto de Zuri y Abdiel. Cada integrante debe aceptar la invitación antes de clonar el repositorio.

## Trabajo posterior

Cada integrante debe clonar el repositorio, crear únicamente su rama asignada y hacer commits pequeños. Consulta `docs/FLUJO_GITHUB.md` para los comandos y el flujo de Pull Requests.
