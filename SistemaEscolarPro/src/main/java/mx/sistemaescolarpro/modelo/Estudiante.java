package mx.sistemaescolarpro.modelo;

public final class Estudiante {
    private final String matricula;
    private final String nombre;
    private final String apellidos;
    private final String correo;
    private final String telefono;
    private final String carrera;
    private final String grado;
    private final String cuatrimestre;
    private final String grupo;

    /** Constructor compatible con registros de versiones anteriores. */
    public Estudiante(String matricula, String nombre, String apellidos, String correo,
                      String telefono, String grado, String grupo) {
        this(matricula, nombre, apellidos, correo, telefono,
             "Sin especificar", grado, cuatrimestreLegado(grado), grupo);
    }

    public Estudiante(String matricula, String nombre, String apellidos, String correo,
                      String telefono, String carrera, String grado,
                      String cuatrimestre, String grupo) {
        this.matricula = requerido(matricula, "La matrícula").toUpperCase();
        this.nombre = requerido(nombre, "El nombre");
        this.apellidos = requerido(apellidos, "Los apellidos");
        this.correo = requerido(correo, "El correo").toLowerCase();
        this.telefono = requerido(telefono, "El teléfono");
        this.carrera = requerido(carrera, "La carrera");
        this.grado = requerido(grado, "El nivel académico");
        this.cuatrimestre = normalizarCuatrimestre(cuatrimestre);
        this.grupo = requerido(grupo, "El grupo").toUpperCase();
    }

    private static String cuatrimestreLegado(String v) {
        String n = v == null ? "" : v.trim();
        return n.matches("(?:[1-9]|1[0-2])") ? n : "1";
    }

    private static String normalizarCuatrimestre(String v) {
        String n = requerido(v, "El cuatrimestre");
        if (!n.matches("(?:[1-9]|1[0-2])")) {
            throw new IllegalArgumentException("El cuatrimestre debe estar entre 1 y 12.");
        }
        return n;
    }

    private static String requerido(String v, String campo) {
        if (v == null || v.trim().isEmpty()) throw new IllegalArgumentException(campo + " es obligatorio.");
        return v.trim().replaceAll("\\s+", " ");
    }

    public String getMatricula() { return matricula; }
    public String getNombre() { return nombre; }
    public String getApellidos() { return apellidos; }
    public String getCorreo() { return correo; }
    public String getTelefono() { return telefono; }
    public String getCarrera() { return carrera; }
    public String getGrado() { return grado; }
    public String getCuatrimestre() { return cuatrimestre; }
    public String getGrupo() { return grupo; }
    public String getNombreCompleto() { return nombre + " " + apellidos; }
}
