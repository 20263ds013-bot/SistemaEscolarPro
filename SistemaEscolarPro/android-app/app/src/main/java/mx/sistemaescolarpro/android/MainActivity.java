package mx.sistemaescolarpro.android;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import mx.sistemaescolarpro.datos.RepositorioCSV;
import mx.sistemaescolarpro.modelo.Calificacion;
import mx.sistemaescolarpro.modelo.DocenteUTEZ;
import mx.sistemaescolarpro.modelo.Estudiante;
import mx.sistemaescolarpro.modelo.GestorEscolar;
import mx.sistemaescolarpro.modelo.HorarioUTEZ;
import mx.sistemaescolarpro.modelo.Materia;
import mx.sistemaescolarpro.seguridad.Autenticacion;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

/** Cliente Android inicial. Reutiliza el núcleo Java y guarda los CSV en el almacenamiento privado. */
public final class MainActivity extends Activity {
    private static final int AZUL = Color.rgb(23, 49, 75);
    private static final int AZUL_BOTON = Color.rgb(32, 91, 142);
    private static final int FONDO = Color.rgb(244, 247, 250);
    private static final int TEXTO = Color.rgb(35, 48, 62);

    private Autenticacion autenticacion;
    private RepositorioCSV repositorio;
    private GestorEscolar gestor;
    private Autenticacion.Cuenta cuentaActual;
    private String usuarioActual;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(AZUL);
        getWindow().setNavigationBarColor(AZUL);
        try {
            inicializarDatos();
            mostrarLogin();
        } catch (Exception ex) {
            mostrarError("No se pudo preparar la aplicación: " + ex.getMessage());
        }
    }

    private void inicializarDatos() throws Exception {
        repositorio = new RepositorioCSV(getFilesDir().toPath());
        gestor = new GestorEscolar();
        repositorio.cargar(gestor);
        try (InputStream docentes = getAssets().open("UTEZ_DOCENTES_DEMO_HASH.csv")) {
            autenticacion = new Autenticacion(getFilesDir().toPath(), docentes);
        }
        String[] materias = {
                "Tutoría", "Física", "Fundamentos de programación", "Fundamentos de redes",
                "Comunicación y habilidades digitales", "Desarrollo humano y valores",
                "Fundamentos matemáticos", "Inglés I"
        };
        boolean cambio = false;
        for (String materia : materias) {
            for (int unidad = 1; unidad <= 4; unidad++) {
                if (gestor.buscarMateria(materia, unidad) < 0) {
                    gestor.registrarMateria(new Materia(materia, unidad));
                    cambio = true;
                }
            }
        }
        if (cambio) repositorio.guardarTodo(gestor);
    }

    private void mostrarLogin() {
        LinearLayout page = crearPagina("Sistema Escolar Pro", "Acceso móvil · selecciona tu perfil");
        agregarTexto(page, "Perfil de acceso", 14, true, TEXTO);
        Spinner roles = new Spinner(this);
        String[] opciones = {"Tutor", "Docente", "Alumno"};
        roles.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, opciones));
        page.addView(roles, params());

        EditText usuario = agregarCampo(page, "Usuario", "Escribe tu usuario", InputType.TYPE_CLASS_TEXT);
        EditText password = agregarCampo(page, "Contraseña", "Escribe tu contraseña", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        Button entrar = agregarBoton(page, "Iniciar sesión");
        entrar.setOnClickListener(v -> {
            Autenticacion.Rol rol = switch (roles.getSelectedItemPosition()) {
                case 1 -> Autenticacion.Rol.DOCENTE;
                case 2 -> Autenticacion.Rol.ALUMNO;
                default -> Autenticacion.Rol.TUTOR;
            };
            String nombreUsuario = usuario.getText().toString().trim();
            char[] clave = password.getText().toString().toCharArray();
            Autenticacion.Cuenta cuenta = autenticacion.autenticar(nombreUsuario, clave, rol);
            java.util.Arrays.fill(clave, '\0');
            if (cuenta == null) {
                aviso("Usuario, contraseña o perfil incorrectos.");
                return;
            }
            cuentaActual = cuenta;
            usuarioActual = nombreUsuario;
            switch (rol) {
                case TUTOR -> mostrarTutor();
                case DOCENTE -> mostrarDocente();
                case ALUMNO -> mostrarAlumno();
            }
        });
        agregarTexto(page, "Cuentas de demostración: tutor1 / Tutor123! · alumno1 / Alumno123! · docente1 a docente7 / 123", 12, false, Color.DKGRAY);
        agregarTexto(page, "Las cuentas docentes son de demostración y no son accesos institucionales.", 12, false, Color.DKGRAY);
        mostrarPagina(page);
    }

    private void mostrarTutor() {
        LinearLayout page = crearPagina("Panel del tutor", "Administración local del expediente escolar");
        agregarTexto(page, "Estudiantes: " + gestor.getTotalEstudiantes(), 16, true, TEXTO);
        agregarTexto(page, "Materias: " + gestor.getTotalMaterias(), 16, true, TEXTO);
        agregarTexto(page, "Calificaciones: " + gestor.getTotalCalificaciones(), 16, true, TEXTO);
        agregarBoton(page, "Registrar estudiante").setOnClickListener(v -> dialogoNuevoEstudiante());
        agregarBoton(page, "Consultar estudiantes").setOnClickListener(v -> mostrarEstudiantes());
        agregarBoton(page, "Vincular cuenta de alumno").setOnClickListener(v -> dialogoVincularAlumno());
        agregarBoton(page, "Consultar materias y calificaciones").setOnClickListener(v -> mostrarResumenAcademico());
        agregarBoton(page, "Cerrar sesión").setOnClickListener(v -> cerrarSesion());
        mostrarPagina(page);
    }

    private void mostrarEstudiantes() {
        LinearLayout page = crearPagina("Directorio de estudiantes", "Selecciona eliminar solo cuando estés seguro");
        Estudiante[] estudiantes = gestor.getEstudiantes();
        if (estudiantes.length == 0) agregarTexto(page, "Todavía no hay estudiantes registrados.", 14, false, TEXTO);
        for (Estudiante estudiante : estudiantes) {
            LinearLayout fila = new LinearLayout(this);
            fila.setOrientation(LinearLayout.VERTICAL);
            fila.setPadding(dp(12), dp(10), dp(12), dp(10));
            fila.setBackgroundColor(Color.WHITE);
            TextView nombre = texto(estudiante.getNombreCompleto(), 16, true, TEXTO);
            fila.addView(nombre);
            fila.addView(texto("Matrícula: " + estudiante.getMatricula() + " · Grupo: " + estudiante.getGrupo(), 13, false, Color.DKGRAY));
            Button eliminar = new Button(this);
            eliminar.setText("Eliminar registro");
            eliminar.setOnClickListener(v -> new AlertDialog.Builder(this)
                    .setTitle("Eliminar estudiante")
                    .setMessage("Se eliminará el expediente y sus calificaciones. ¿Continuar?")
                    .setNegativeButton("Cancelar", null)
                    .setPositiveButton("Eliminar", (d, w) -> {
                        try {
                            autenticacion.desvincularMatricula(estudiante.getMatricula());
                            gestor.eliminarEstudiante(estudiante.getMatricula());
                            guardarDatos();
                            mostrarEstudiantes();
                        } catch (Exception ex) { aviso(ex.getMessage()); }
                    }).show());
            fila.addView(eliminar);
            LinearLayout.LayoutParams fp = params();
            fp.bottomMargin = dp(10);
            page.addView(fila, fp);
        }
        agregarBoton(page, "Volver al panel").setOnClickListener(v -> mostrarTutor());
        mostrarPagina(page);
    }

    private void dialogoNuevoEstudiante() {
        String[] etiquetas = {"Matrícula", "Nombre", "Apellidos", "Correo", "Teléfono", "Carrera", "Nivel académico", "Cuatrimestre (1 a 12)", "Grupo"};
        int[] tipos = {InputType.TYPE_CLASS_TEXT, InputType.TYPE_CLASS_TEXT, InputType.TYPE_CLASS_TEXT,
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS, InputType.TYPE_CLASS_PHONE,
                InputType.TYPE_CLASS_TEXT, InputType.TYPE_CLASS_TEXT, InputType.TYPE_CLASS_NUMBER, InputType.TYPE_CLASS_TEXT};
        LinearLayout formulario = new LinearLayout(this);
        formulario.setOrientation(LinearLayout.VERTICAL);
        formulario.setPadding(dp(18), dp(8), dp(18), dp(8));
        EditText[] campos = new EditText[etiquetas.length];
        for (int i = 0; i < etiquetas.length; i++) {
            campos[i] = new EditText(this);
            campos[i].setSingleLine(true);
            campos[i].setHint(etiquetas[i]);
            campos[i].setInputType(tipos[i]);
            formulario.addView(campos[i], params());
        }
        ScrollView scroll = new ScrollView(this);
        scroll.addView(formulario);
        new AlertDialog.Builder(this)
                .setTitle("Nuevo estudiante")
                .setView(scroll)
                .setNegativeButton("Cancelar", null)
                .setPositiveButton("Guardar", (d, w) -> {
                    try {
                        Estudiante nuevo = new Estudiante(
                                valor(campos[0]), valor(campos[1]), valor(campos[2]), valor(campos[3]), valor(campos[4]),
                                valor(campos[5]), valor(campos[6]), valor(campos[7]), valor(campos[8]));
                        gestor.registrarEstudiante(nuevo);
                        guardarDatos();
                        aviso("Estudiante guardado.");
                        mostrarTutor();
                    } catch (Exception ex) { aviso(ex.getMessage()); }
                }).show();
    }

    private void dialogoVincularAlumno() {
        LinearLayout formulario = new LinearLayout(this);
        formulario.setOrientation(LinearLayout.VERTICAL);
        formulario.setPadding(dp(18), dp(8), dp(18), dp(8));
        EditText usuario = campo("Usuario del alumno (por ejemplo alumno1)", InputType.TYPE_CLASS_TEXT);
        EditText matricula = campo("Matrícula del estudiante", InputType.TYPE_CLASS_TEXT);
        EditText password = campo("Nueva contraseña (opcional si la cuenta ya existe)", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        formulario.addView(usuario, params()); formulario.addView(matricula, params()); formulario.addView(password, params());
        new AlertDialog.Builder(this).setTitle("Vincular cuenta con expediente").setView(formulario)
                .setNegativeButton("Cancelar", null)
                .setPositiveButton("Vincular", (d, w) -> {
                    try {
                        String u = valor(usuario);
                        char[] p = password.getText().toString().toCharArray();
                        autenticacion.asignarAccesoAlumno(u, p, valor(matricula));
                        java.util.Arrays.fill(p, '\0');
                        aviso("Cuenta vinculada correctamente.");
                    } catch (Exception ex) { aviso(ex.getMessage()); }
                }).show();
    }

    private void mostrarResumenAcademico() {
        LinearLayout page = crearPagina("Resumen académico", "Materias por unidad y calificaciones guardadas");
        for (Materia materia : gestor.getMaterias()) {
            agregarTexto(page, "Unidad " + materia.getUnidad() + " · " + materia.getNombre(), 14, false, TEXTO);
        }
        agregarTexto(page, "", 10, false, TEXTO);
        for (Calificacion calificacion : gestor.getCalificaciones()) {
            agregarTexto(page, calificacion.getMatricula() + " · " + calificacion.getMateria() +
                    " · Unidad " + calificacion.getUnidad() + " · " + calificacion.getCalificacion(), 13, false, TEXTO);
        }
        agregarBoton(page, "Volver al panel").setOnClickListener(v -> mostrarTutor());
        mostrarPagina(page);
    }

    private void mostrarDocente() {
        LinearLayout page = crearPagina("Panel docente", "Consulta de horario y captura de calificaciones");
        DocenteUTEZ.Perfil perfil = DocenteUTEZ.buscar(usuarioActual);
        if (perfil == null) {
            agregarTexto(page, "No se encontró el perfil docente.", 14, false, TEXTO);
        } else {
            agregarTexto(page, perfil.nombre(), 18, true, AZUL);
            agregarTexto(page, "Materias: " + perfil.materias(), 14, false, TEXTO);
            agregarTexto(page, "Carrera: " + perfil.carrera(), 13, false, TEXTO);
            agregarTexto(page, "Grupo: " + perfil.grupo() + " · Turno: " + perfil.turno(), 13, false, TEXTO);
            agregarTexto(page, "Periodo: " + perfil.periodo(), 13, false, TEXTO);
            agregarTexto(page, "Horario asignado", 16, true, AZUL);
            for (HorarioUTEZ.Clase clase : HorarioUTEZ.paraDocente(usuarioActual)) {
                agregarTexto(page, clase.dia() + " · " + clase.hora() + " · " + clase.materia() + " · " + clase.aula(), 13, false, TEXTO);
            }
            agregarBoton(page, "Registrar calificación").setOnClickListener(v -> dialogoCalificacion(perfil));
        }
        agregarBoton(page, "Cerrar sesión").setOnClickListener(v -> cerrarSesion());
        mostrarPagina(page);
    }

    private void dialogoCalificacion(DocenteUTEZ.Perfil perfil) {
        String[] materias = perfil.materias().split(";");
        LinearLayout formulario = new LinearLayout(this);
        formulario.setOrientation(LinearLayout.VERTICAL);
        formulario.setPadding(dp(18), dp(8), dp(18), dp(8));
        EditText matricula = campo("Matrícula del estudiante", InputType.TYPE_CLASS_TEXT);
        EditText unidad = campo("Unidad (1 a 4)", InputType.TYPE_CLASS_NUMBER);
        EditText nota = campo("Calificación (0 a 10)", InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        Spinner materia = new Spinner(this);
        materia.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, materias));
        formulario.addView(matricula, params()); formulario.addView(materia, params());
        formulario.addView(unidad, params()); formulario.addView(nota, params());
        new AlertDialog.Builder(this).setTitle("Capturar calificación").setView(formulario)
                .setNegativeButton("Cancelar", null)
                .setPositiveButton("Guardar", (d, w) -> {
                    try {
                        Calificacion c = new Calificacion(valor(matricula), Integer.parseInt(valor(unidad)),
                                materia.getSelectedItem().toString().trim(), Double.parseDouble(valor(nota)));
                        gestor.registrarCalificacion(c);
                        guardarDatos();
                        aviso("Calificación guardada.");
                    } catch (Exception ex) { aviso(ex.getMessage()); }
                }).show();
    }

    private void mostrarAlumno() {
        LinearLayout page = crearPagina("Mi expediente", "Consulta de datos y calificaciones");
        String matricula = cuentaActual.matricula();
        if (matricula == null || matricula.isBlank() || gestor.buscarEstudiante(matricula) < 0) {
            agregarTexto(page, "Tu cuenta todavía no está vinculada a una matrícula. Solicita al tutor que vincule tu cuenta con tu expediente.", 14, false, TEXTO);
        } else {
            Estudiante estudiante = gestor.getEstudiante(gestor.buscarEstudiante(matricula));
            agregarTexto(page, estudiante.getNombreCompleto(), 18, true, AZUL);
            agregarTexto(page, "Matrícula: " + estudiante.getMatricula(), 14, false, TEXTO);
            agregarTexto(page, "Grupo: " + estudiante.getGrupo() + " · Cuatrimestre: " + estudiante.getCuatrimestre(), 14, false, TEXTO);
            agregarTexto(page, "Calificaciones", 16, true, AZUL);
            boolean tiene = false;
            for (Calificacion c : gestor.getCalificaciones()) {
                if (c.getMatricula().equalsIgnoreCase(matricula)) {
                    tiene = true;
                    agregarTexto(page, c.getMateria() + " · Unidad " + c.getUnidad() + " · " + c.getCalificacion(), 14, false, TEXTO);
                }
            }
            if (!tiene) agregarTexto(page, "Todavía no hay calificaciones registradas.", 13, false, Color.DKGRAY);
            agregarTexto(page, String.format(java.util.Locale.ROOT, "Promedio general: %.2f", gestor.promedioEstudiante(matricula)), 15, true, AZUL);
        }
        agregarBoton(page, "Cerrar sesión").setOnClickListener(v -> cerrarSesion());
        mostrarPagina(page);
    }

    private void cerrarSesion() {
        cuentaActual = null;
        usuarioActual = null;
        mostrarLogin();
    }

    private void guardarDatos() throws Exception {
        repositorio.guardarTodo(gestor);
    }

    private LinearLayout crearPagina(String titulo, String subtitulo) {
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(20), dp(20), dp(20), dp(28));
        page.setBackgroundColor(FONDO);
        TextView encabezado = texto(titulo, 24, true, AZUL);
        page.addView(encabezado, params());
        TextView bajada = texto(subtitulo, 13, false, Color.DKGRAY);
        LinearLayout.LayoutParams bp = params(); bp.bottomMargin = dp(18);
        page.addView(bajada, bp);
        return page;
    }

    private void mostrarPagina(LinearLayout page) {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.addView(page);
        setContentView(scroll);
    }

    private TextView agregarTexto(LinearLayout page, String valor, int size, boolean negrita, int color) {
        TextView view = texto(valor, size, negrita, color);
        LinearLayout.LayoutParams p = params(); p.bottomMargin = dp(8);
        page.addView(view, p);
        return view;
    }

    private TextView texto(String valor, int size, boolean negrita, int color) {
        TextView view = new TextView(this);
        view.setText(valor);
        view.setTextSize(size);
        view.setTextColor(color);
        if (negrita) view.setTypeface(null, android.graphics.Typeface.BOLD);
        return view;
    }

    private EditText agregarCampo(LinearLayout page, String etiqueta, String hint, int tipo) {
        agregarTexto(page, etiqueta, 14, true, TEXTO);
        EditText input = campo(hint, tipo);
        LinearLayout.LayoutParams p = params(); p.bottomMargin = dp(12);
        page.addView(input, p);
        return input;
    }

    private EditText campo(String hint, int tipo) {
        EditText input = new EditText(this);
        input.setSingleLine(true);
        input.setHint(hint);
        input.setInputType(tipo);
        input.setTextSize(15);
        return input;
    }

    private Button agregarBoton(LinearLayout page, String texto) {
        Button button = new Button(this);
        button.setText(texto);
        button.setTextColor(Color.WHITE);
        button.setAllCaps(false);
        button.setBackgroundTintList(ColorStateList.valueOf(AZUL_BOTON));
        LinearLayout.LayoutParams p = params(); p.bottomMargin = dp(10);
        page.addView(button, p);
        return button;
    }

    private LinearLayout.LayoutParams params() {
        return new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
    }

    private int dp(int valor) {
        return Math.round(valor * getResources().getDisplayMetrics().density);
    }

    private String valor(EditText input) {
        return input.getText().toString().trim();
    }

    private void aviso(String mensaje) {
        Toast.makeText(this, mensaje == null ? "Ocurrió un error." : mensaje, Toast.LENGTH_LONG).show();
    }

    private void mostrarError(String mensaje) {
        LinearLayout page = crearPagina("No se pudo iniciar", mensaje);
        agregarBoton(page, "Volver a intentar").setOnClickListener(v -> {
            try { inicializarDatos(); mostrarLogin(); }
            catch (Exception ex) { aviso(ex.getMessage()); }
        });
        mostrarPagina(page);
    }
}
