package mx.sistemaescolarpro.seguridad;

public final class Validador {
    private Validador() { }
    private static final String PALABRAS = "[\\p{L}]+(?:[ '\\-][\\p{L}]+)*";
    public static String validarEstudiante(String matricula,String nombre,String apellidos,String correo,String telefono,String grado,String grupo){
        return validarEstudiante(matricula,nombre,apellidos,correo,telefono,"Sin especificar",grado,
                grado != null && grado.matches("(?:[1-9]|1[0-2])") ? grado : "1",grupo);
    }
    public static String validarEstudiante(String matricula,String nombre,String apellidos,String correo,String telefono,String carrera,String grado,String cuatrimestre,String grupo){
        if(matricula==null || !matricula.matches("[A-Za-z0-9._-]{3,25}"))return "La matrícula debe tener entre 3 y 25 caracteres y usar letras o números.";
        if(nombre==null || !nombre.trim().matches(PALABRAS))return "El nombre solo puede contener letras, espacios, apóstrofes o guiones.";
        if(apellidos==null || !apellidos.trim().matches(PALABRAS))return "Los apellidos solo pueden contener letras, espacios, apóstrofes o guiones.";
        if(correo==null || !correo.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"))return "Escribe un correo electrónico válido.";
        if(telefono==null)return "El teléfono es obligatorio.";
        String digits=telefono.replaceAll("\\D","");if(digits.length()<10||digits.length()>15||!telefono.matches("[0-9+() .-]+"))return "El teléfono debe contener entre 10 y 15 dígitos.";
        if(carrera==null||carrera.trim().isEmpty())return "La carrera es obligatoria.";
        if(grado==null||grado.trim().isEmpty())return "El nivel académico es obligatorio.";
        if(cuatrimestre==null||!cuatrimestre.matches("(?:[1-9]|1[0-2])"))return "Selecciona un cuatrimestre entre 1 y 12.";
        if(grupo==null||grupo.trim().isEmpty())return "El grupo es obligatorio.";
        return null;
    }
    public static String validarMateria(String nombre,int unidad){if(nombre==null||!nombre.trim().matches("[\\p{L}0-9][\\p{L}0-9 .'-]*"))return "Escribe un nombre de materia válido.";if(unidad<1||unidad>4)return "La unidad debe estar entre 1 y 4.";return null;}
    public static String validarCalificacion(double n){if(!Double.isFinite(n)||n<0||n>10)return "La calificación debe estar entre 0 y 10.";return null;}
}
