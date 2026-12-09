package mx.sistemaescolarpro.modelo;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/** Horario del grupo 1°A-DS transcrito de la imagen aportada por el usuario. */
public final class HorarioUTEZ {
    private HorarioUTEZ() {}
    public record Clase(String dia, String hora, String materia, String docente, String aula) {}

    private static final List<Clase> CLASES = new ArrayList<>();
    static {
        // Lunes
        add("Lunes","07:00–08:00","Fundamentos de redes","CC7/D2");
        add("Lunes","08:00–09:00","Fundamentos de redes","CC7/D2");
        add("Lunes","09:00–10:00","Fundamentos matemáticos","A2/D1");
        add("Lunes","10:00–11:00","Inglés I","A2/D1");
        add("Lunes","11:00–12:00","Física","A6/D1");
        add("Lunes","12:00–13:00","Física","A6/D1");
        // Martes
        add("Martes","07:00–08:00","Fundamentos matemáticos","A5/D1");
        add("Martes","08:00–09:00","Fundamentos matemáticos","A5/D1");
        add("Martes","09:00–10:00","Desarrollo humano y valores","A6/D1");
        add("Martes","10:00–11:00","Comunicación y habilidades digitales","A6/D1");
        add("Martes","11:00–12:00","Inglés I","A9/D1");
        add("Martes","12:00–13:00","Fundamentos de programación","CC10/CECADEC");
        add("Martes","13:00–14:00","Fundamentos de programación","CC10/CECADEC");
        add("Martes","14:00–15:00","Física","Cable. Estruct (CECADEC)");
        // Miércoles
        add("Miércoles","07:00–08:00","Fundamentos matemáticos","A1/D1");
        add("Miércoles","08:00–09:00","Fundamentos matemáticos","A1/D1");
        add("Miércoles","09:00–10:00","Fundamentos de programación","CC7/D2");
        add("Miércoles","10:00–11:00","Fundamentos de programación","CC7/D2");
        add("Miércoles","11:00–12:00","Comunicación y habilidades digitales","CC7/D2");
        add("Miércoles","12:00–13:00","Comunicación y habilidades digitales","CC7/D2");
        add("Miércoles","13:00–14:00","Física","A6/D1");
        add("Miércoles","14:00–15:00","Desarrollo humano y valores","Cable. Estruct (CECADEC)");
        // Jueves
        add("Jueves","07:00–08:00","Fundamentos matemáticos","A8/D1");
        add("Jueves","08:00–09:00","Fundamentos matemáticos","A8/D1");
        add("Jueves","09:00–10:00","Comunicación y habilidades digitales","A16/D1");
        add("Jueves","10:00–11:00","Inglés I","A16/D1");
        add("Jueves","11:00–12:00","Inglés I","A16/D1");
        add("Jueves","12:00–13:00","Desarrollo humano y valores","Cable. Estruct (CECADEC)");
        add("Jueves","13:00–14:00","Física","A5/D1");
        add("Jueves","14:00–15:00","Física","A5/D1");
        // Viernes
        add("Viernes","08:00–09:00","Tutoría","Aula 2 - CECADEC");
        add("Viernes","09:00–10:00","Fundamentos de redes","Cable. Estruct (CECADEC)");
        add("Viernes","10:00–11:00","Fundamentos de redes","Cable. Estruct (CECADEC)");
        add("Viernes","11:00–12:00","Inglés I","A1/D1");
        add("Viernes","12:00–13:00","Comunicación y habilidades digitales","A6/D1");
        add("Viernes","13:00–14:00","Desarrollo humano y valores","A6/D1");
    }

    private static void add(String dia, String hora, String materia, String aula) {
        String docente = docenteParaMateria(materia);
        CLASES.add(new Clase(dia, hora, materia, docente, aula));
    }
    public static String docenteParaMateria(String materia) {
        String m = normalizar(materia);
        if (m.equals("tutoria") || m.equals("fundamentos matematicos")) return DocenteUTEZ.nombrePara("docente1");
        if (m.equals("fisica")) return DocenteUTEZ.nombrePara("docente2");
        if (m.equals("fundamentos de programacion")) return DocenteUTEZ.nombrePara("docente3");
        if (m.equals("fundamentos de redes")) return DocenteUTEZ.nombrePara("docente4");
        if (m.equals("comunicacion y habilidades digitales")) return DocenteUTEZ.nombrePara("docente5");
        if (m.equals("desarrollo humano y valores")) return DocenteUTEZ.nombrePara("docente6");
        if (m.equals("ingles i")) return DocenteUTEZ.nombrePara("docente7");
        return "Sin asignar";
    }
    public static List<Clase> todas() { return Collections.unmodifiableList(new ArrayList<>(CLASES)); }
    public static List<Clase> paraDocente(String usuario) {
        DocenteUTEZ.Perfil p = DocenteUTEZ.buscar(usuario);
        if (p == null) return todas();
        String[] materias = p.materias().split(";");
        List<Clase> resultado = new ArrayList<>();
        for (Clase c : CLASES) {
            for (String materia : materias) {
                if (normalizar(c.materia()).equals(normalizar(materia))) {
                    resultado.add(c);
                    break;
                }
            }
        }
        return Collections.unmodifiableList(new ArrayList<>(resultado));
    }
    private static String normalizar(String texto) {
        String n = Normalizer.normalize(texto == null ? "" : texto, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        return n.toLowerCase(Locale.ROOT).trim();
    }
}
