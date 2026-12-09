package mx.sistemaescolarpro.modelo;

/** Oferta académica publicada por la UTEZ; las cohortes y grupos se capturan según asignación oficial. */
public final class CatalogoUTEZ {
    private CatalogoUTEZ() { }

    public static final String[] CARRERAS = {
        "Licenciatura en Negocios y Mercadotecnia",
        "Licenciatura en Diseño Digital y Producción Audiovisual",
        "Licenciatura en Contaduría",
        "Licenciatura en Administración",
        "Licenciatura en Gestión del Bienestar",
        "Licenciatura en Terapia Física",
        "Ingeniería en Tecnologías de la Información e Innovación Digital",
        "Ingeniería en Diseño Textil y Moda",
        "Ingeniería Industrial",
        "Ingeniería Mecatrónica",
        "Ingeniería en Mantenimiento Industrial",
        "Ingeniería en Nanotecnología"
    };

    public static final String[] NIVELES = {"TSU", "Ingeniería", "Licenciatura"};
    public static final String[] CUATRIMESTRES = {
        "1","2","3","4","5","6","7","8","9","10","11","12"
    };

    public static String divisionDe(String carrera) {
        if (carrera == null) return "Por asignar";
        String c = carrera.toLowerCase(java.util.Locale.ROOT);
        if (c.contains("terapia física") || c.contains("gestión del bienestar")) return "DATEFI";
        if (c.contains("negocios") || c.contains("contaduría") || c.contains("administración")) return "DACEA";
        if (c.contains("nanotecnología") || c.contains("mecatrónica") || c.contains("industrial") || c.contains("mantenimiento")) return "DAMI";
        if (c.contains("diseño") || c.contains("tecnologías de la información")) return "DATID";
        return "Por asignar";
    }
}
