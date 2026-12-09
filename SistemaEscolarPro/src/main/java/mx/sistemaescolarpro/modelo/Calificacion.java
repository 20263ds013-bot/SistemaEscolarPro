package mx.sistemaescolarpro.modelo;

public final class Calificacion {
    private final String matricula;
    private final int unidad;
    private final String materia;
    private final double calificacion;

    public Calificacion(String matricula, int unidad, String materia, double calificacion) {
        if (matricula == null || matricula.trim().isEmpty()) throw new IllegalArgumentException("La matrícula es obligatoria.");
        if (materia == null || materia.trim().isEmpty()) throw new IllegalArgumentException("La materia es obligatoria.");
        if (unidad < 1 || unidad > 4) throw new IllegalArgumentException("La unidad debe estar entre 1 y 4.");
        if (!Double.isFinite(calificacion) || calificacion < 0 || calificacion > 10) {
            throw new IllegalArgumentException("La calificación debe estar entre 0 y 10.");
        }
        this.matricula = matricula.trim().toUpperCase();
        this.unidad = unidad;
        this.materia = materia.trim().replaceAll("\\s+", " ");
        this.calificacion = Math.round(calificacion * 100.0) / 100.0;
    }

    public String getMatricula() { return matricula; }
    public int getUnidad() { return unidad; }
    public String getMateria() { return materia; }
    public double getCalificacion() { return calificacion; }
    public String getClave() { return matricula + "|" + materia.toLowerCase() + "|" + unidad; }
}
