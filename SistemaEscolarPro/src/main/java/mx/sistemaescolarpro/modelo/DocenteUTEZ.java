package mx.sistemaescolarpro.modelo;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/** Personal y asignaturas transcritos del horario de grupo aportado por el usuario.
 * Los usuarios y contraseñas del programa son locales de demostración, no credenciales UTEZ. */
public final class DocenteUTEZ {
    private DocenteUTEZ() {}

    public record Perfil(String nombre, String materias, String carrera, String grupo,
                         String turno, String division, String periodo) {}

    public static final String CARRERA = "TSU en Desarrollo de Software Multiplataforma";
    public static final String GRUPO = "1°A-DS";
    public static final String TURNO = "Matutino";
    public static final String PERIODO = "Septiembre–Diciembre 2026";
    public static final String DIRECTORA_DIVISION = "Dra. Martha Fabiola Wences Díaz";

    private static final Map<String, Perfil> PERFILES = new LinkedHashMap<>();
    static {
        PERFILES.put("docente1", new Perfil("Claudia Mónica García Ramos",
                "Tutoría; Fundamentos matemáticos", CARRERA, GRUPO, TURNO, "DATID", PERIODO));
        PERFILES.put("docente2", new Perfil("Jonathan Emmanuel Zárate Ramos",
                "Física", CARRERA, GRUPO, TURNO, "DATID", PERIODO));
        PERFILES.put("docente3", new Perfil("Mauro Bahena Castro",
                "Fundamentos de programación", CARRERA, GRUPO, TURNO, "DATID", PERIODO));
        PERFILES.put("docente4", new Perfil("José Luis González Lara",
                "Fundamentos de redes", CARRERA, GRUPO, TURNO, "DATID", PERIODO));
        PERFILES.put("docente5", new Perfil("Juan Bernardo Clara Aragón",
                "Comunicación y habilidades digitales", CARRERA, GRUPO, TURNO, "DATID", PERIODO));
        PERFILES.put("docente6", new Perfil("Ruby Lizet Ríos Díaz",
                "Desarrollo humano y valores", CARRERA, GRUPO, TURNO, "DATID", PERIODO));
        PERFILES.put("docente7", new Perfil("Julio César Jiménez Ocampo",
                "Inglés I", CARRERA, GRUPO, TURNO, "DATID", PERIODO));
    }

    public static Perfil buscar(String usuario) {
        return usuario == null ? null : PERFILES.get(usuario.trim().toLowerCase(Locale.ROOT));
    }
    public static Map<String, Perfil> todos() { return java.util.Collections.unmodifiableMap(PERFILES); }
    public static String nombrePara(String usuario) {
        Perfil p = buscar(usuario);
        return p == null ? null : p.nombre();
    }
}
