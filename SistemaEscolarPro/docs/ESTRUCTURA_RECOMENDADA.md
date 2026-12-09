# Estructura recomendada del repositorio

Esta es una guía para ordenar el repositorio gradualmente. No mover carpetas existentes sin comprobar primero sus dependencias y lanzadores.

```text
SistemaEscolarPro/
├── README.md
├── CONTRIBUTING.md
├── src/                       # código Java de escritorio/núcleo actual
├── docs/
│   ├── ITINERARIO_EQUIPO.md
│   ├── FLUJO_GITHUB.md
│   ├── REGISTRO_CAMBIOS.md
│   ├── PRUEBAS_WINDOWS.md
│   ├── PRUEBAS_LINUX.md
│   └── PRUEBAS_ANDROID.md
├── equipo/
│   ├── DANIEL.md
│   ├── ZURI.md
│   └── ABDIEL.md
├── distribuciones/
│   ├── windows/
│   └── linux/
└── android-app/                # proyecto Android independiente
```

La estructura real puede tener otros paquetes, recursos, scripts o archivos de construcción. Conserva los archivos necesarios del proyecto actual. `android-app/` debe contener un módulo Android real cuando Abdiel lo desarrolle; no se debe crear solo para aparentar compatibilidad.
