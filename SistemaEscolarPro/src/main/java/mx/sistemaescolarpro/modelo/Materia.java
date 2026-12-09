package mx.sistemaescolarpro.modelo;

public final class Materia {
    private final String nombre;
    private final int unidad;

    public Materia(String nombre, int unidad) {
        if (nombre == null || nombre.trim().isEmpty()) throw new IllegalArgumentException("El nombre de la materia es obligatorio.");
        if (unidad < 1 || unidad > 4) throw new IllegalArgumentException("La unidad debe estar entre 1 y 4.");
        this.nombre = nombre.trim().replaceAll("\\s+", " ");
        this.unidad = unidad;
    }

    public String getNombre() { return nombre; }
    public int getUnidad() { return unidad; }
    public String getClave() { return nombre.toLowerCase() + "|" + unidad; }
}
