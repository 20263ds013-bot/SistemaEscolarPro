package mx.sistemaescolarpro.modelo;

import java.util.Locale;

/** Administra los datos escolares mediante arreglos y métodos de trabajo. */
public final class GestorEscolar {
    private Estudiante[] estudiantes = new Estudiante[10];
    private Materia[] materias = new Materia[10];
    private Calificacion[] calificaciones = new Calificacion[20];
    private int totalEstudiantes, totalMaterias, totalCalificaciones;

    public int getTotalEstudiantes() { return totalEstudiantes; }
    public int getTotalMaterias() { return totalMaterias; }
    public int getTotalCalificaciones() { return totalCalificaciones; }
    public Estudiante getEstudiante(int i) { validarIndice(i, totalEstudiantes); return estudiantes[i]; }
    public Materia getMateria(int i) { validarIndice(i, totalMaterias); return materias[i]; }
    public Calificacion getCalificacion(int i) { validarIndice(i, totalCalificaciones); return calificaciones[i]; }

    private static void validarIndice(int i, int total) {
        if (i < 0 || i >= total) throw new IndexOutOfBoundsException("Selecciona un registro válido.");
    }

    public Estudiante[] getEstudiantes() { Estudiante[] r = new Estudiante[totalEstudiantes]; for (int i=0;i<totalEstudiantes;i++) r[i]=estudiantes[i]; return r; }
    public Materia[] getMaterias() { Materia[] r = new Materia[totalMaterias]; for (int i=0;i<totalMaterias;i++) r[i]=materias[i]; return r; }
    public Calificacion[] getCalificaciones() { Calificacion[] r = new Calificacion[totalCalificaciones]; for (int i=0;i<totalCalificaciones;i++) r[i]=calificaciones[i]; return r; }

    public void registrarEstudiante(Estudiante e) {
        if (buscarEstudiante(e.getMatricula()) >= 0) throw new IllegalArgumentException("La matrícula ya está registrada.");
        asegurarEstudiantes(); estudiantes[totalEstudiantes++] = e;
    }
    public void actualizarEstudiante(String matriculaOriginal, Estudiante nuevo) {
        int i = buscarEstudiante(matriculaOriginal);
        if (i < 0) throw new IllegalArgumentException("No se encontró el estudiante.");
        int otro = buscarEstudiante(nuevo.getMatricula());
        if (otro >= 0 && otro != i) throw new IllegalArgumentException("La matrícula ya pertenece a otro estudiante.");
        String vieja = estudiantes[i].getMatricula(); estudiantes[i] = nuevo;
        for (int j=0;j<totalCalificaciones;j++) if (calificaciones[j].getMatricula().equals(vieja)) {
            Calificacion c=calificaciones[j]; calificaciones[j]=new Calificacion(nuevo.getMatricula(),c.getUnidad(),c.getMateria(),c.getCalificacion());
        }
    }
    public Estudiante eliminarEstudiante(String matricula) {
        int i=buscarEstudiante(matricula); if(i<0) throw new IllegalArgumentException("No se encontró el estudiante.");
        Estudiante eliminado=estudiantes[i]; for(int j=i;j<totalEstudiantes-1;j++) estudiantes[j]=estudiantes[j+1]; estudiantes[--totalEstudiantes]=null;
        for(int j=totalCalificaciones-1;j>=0;j--) if(calificaciones[j].getMatricula().equals(eliminado.getMatricula())) eliminarCalificacion(j);
        return eliminado;
    }
    public int buscarEstudiante(String matricula) { if(matricula==null)return -1; for(int i=0;i<totalEstudiantes;i++) if(estudiantes[i].getMatricula().equalsIgnoreCase(matricula.trim()))return i; return -1; }
    public Estudiante[] buscarEstudiantes(String texto) {
        String q=limpiar(texto); Estudiante[] tmp=new Estudiante[totalEstudiantes]; int n=0;
        for(int i=0;i<totalEstudiantes;i++){Estudiante e=estudiantes[i];String s=(e.getMatricula()+" "+e.getNombreCompleto()+" "+e.getCorreo()+" "+e.getGrupo()+" "+e.getGrado()+" "+e.getCarrera()+" "+e.getCuatrimestre()).toLowerCase(Locale.ROOT);if(q.isEmpty()||s.contains(q))tmp[n++]=e;}
        Estudiante[] r=new Estudiante[n];for(int i=0;i<n;i++)r[i]=tmp[i];return r;
    }

    public void registrarMateria(Materia m) { if(buscarMateria(m.getNombre(),m.getUnidad())>=0)throw new IllegalArgumentException("La materia ya está registrada en esa unidad.");asegurarMaterias();materias[totalMaterias++]=m; }
    public void actualizarMateria(String nombreOriginal,int unidadOriginal,Materia nueva) {
        int i=buscarMateria(nombreOriginal,unidadOriginal);if(i<0)throw new IllegalArgumentException("No se encontró la materia.");
        int otro=buscarMateria(nueva.getNombre(),nueva.getUnidad());if(otro>=0&&otro!=i)throw new IllegalArgumentException("Ya existe esa materia en la unidad indicada.");
        String viejo=materias[i].getNombre();int viejaUnidad=materias[i].getUnidad();
        for(int j=0;j<totalCalificaciones;j++){
            Calificacion c=calificaciones[j];
            if(c.getMateria().equalsIgnoreCase(viejo)&&c.getUnidad()==viejaUnidad){
                int duplicado=buscarCalificacion(c.getMatricula(),nueva.getNombre(),nueva.getUnidad());
                if(duplicado>=0 && !(calificaciones[duplicado].getMateria().equalsIgnoreCase(viejo)&&calificaciones[duplicado].getUnidad()==viejaUnidad))
                    throw new IllegalArgumentException("El cambio produciría calificaciones duplicadas para un estudiante.");
            }
        }
        materias[i]=nueva;
        for(int j=0;j<totalCalificaciones;j++){Calificacion c=calificaciones[j];if(c.getMateria().equalsIgnoreCase(viejo)&&c.getUnidad()==viejaUnidad)calificaciones[j]=new Calificacion(c.getMatricula(),nueva.getUnidad(),nueva.getNombre(),c.getCalificacion());}
    }
    public Materia eliminarMateria(int i){validarIndice(i,totalMaterias);Materia m=materias[i];for(int j=totalCalificaciones-1;j>=0;j--)if(calificaciones[j].getMateria().equalsIgnoreCase(m.getNombre())&&calificaciones[j].getUnidad()==m.getUnidad())eliminarCalificacion(j);for(int j=i;j<totalMaterias-1;j++)materias[j]=materias[j+1];materias[--totalMaterias]=null;return m;}
    public int buscarMateria(String nombre,int unidad){if(nombre==null)return -1;for(int i=0;i<totalMaterias;i++)if(materias[i].getNombre().equalsIgnoreCase(nombre.trim())&&materias[i].getUnidad()==unidad)return i;return -1;}
    public Materia[] buscarMaterias(String texto){String q=limpiar(texto);Materia[]tmp=new Materia[totalMaterias];int n=0;for(int i=0;i<totalMaterias;i++){Materia m=materias[i];if(q.isEmpty()||m.getNombre().toLowerCase(Locale.ROOT).contains(q)||("unidad "+m.getUnidad()).contains(q))tmp[n++]=m;}Materia[]r=new Materia[n];for(int i=0;i<n;i++)r[i]=tmp[i];return r;}

    public void registrarCalificacion(Calificacion c){if(buscarEstudiante(c.getMatricula())<0)throw new IllegalArgumentException("La matrícula no corresponde a un estudiante registrado.");if(buscarMateria(c.getMateria(),c.getUnidad())<0)throw new IllegalArgumentException("Primero registra la materia en esa unidad.");if(buscarCalificacion(c.getMatricula(),c.getMateria(),c.getUnidad())>=0)throw new IllegalArgumentException("Ya existe una calificación para ese estudiante, materia y unidad.");asegurarCalificaciones();calificaciones[totalCalificaciones++]=c;}
    public void actualizarCalificacion(String claveOriginal,Calificacion nueva){int i=buscarPorClave(claveOriginal);if(i<0)throw new IllegalArgumentException("No se encontró la calificación.");if(buscarEstudiante(nueva.getMatricula())<0)throw new IllegalArgumentException("La matrícula no está registrada.");if(buscarMateria(nueva.getMateria(),nueva.getUnidad())<0)throw new IllegalArgumentException("La materia no está registrada en esa unidad.");int otro=buscarCalificacion(nueva.getMatricula(),nueva.getMateria(),nueva.getUnidad());if(otro>=0&&otro!=i)throw new IllegalArgumentException("Ya existe esa calificación.");calificaciones[i]=nueva;}
    public Calificacion eliminarCalificacion(int i){validarIndice(i,totalCalificaciones);Calificacion c=calificaciones[i];for(int j=i;j<totalCalificaciones-1;j++)calificaciones[j]=calificaciones[j+1];calificaciones[--totalCalificaciones]=null;return c;}
    public int buscarCalificacion(String matricula,String materia,int unidad){for(int i=0;i<totalCalificaciones;i++){Calificacion c=calificaciones[i];if(c.getMatricula().equalsIgnoreCase(matricula)&&c.getMateria().equalsIgnoreCase(materia)&&c.getUnidad()==unidad)return i;}return -1;}
    public int buscarPorClave(String clave){if(clave==null)return -1;for(int i=0;i<totalCalificaciones;i++)if(calificaciones[i].getClave().equalsIgnoreCase(clave))return i;return -1;}
    public Calificacion[] buscarCalificaciones(String texto){String q=limpiar(texto);Calificacion[]tmp=new Calificacion[totalCalificaciones];int n=0;for(int i=0;i<totalCalificaciones;i++){Calificacion c=calificaciones[i];String e=nombreEstudiante(c.getMatricula());String s=(c.getMatricula()+" "+c.getMateria()+" "+c.getUnidad()+" "+e).toLowerCase(Locale.ROOT);if(q.isEmpty()||s.contains(q))tmp[n++]=c;}Calificacion[]r=new Calificacion[n];for(int i=0;i<n;i++)r[i]=tmp[i];return r;}

    public double promedioEstudiante(String matricula){double suma=0;int n=0;for(int i=0;i<totalCalificaciones;i++)if(calificaciones[i].getMatricula().equalsIgnoreCase(matricula)){suma+=calificaciones[i].getCalificacion();n++;}return n==0?0:suma/n;}
    public double promedioEstudianteMateria(String matricula,String materia){double suma=0;int n=0;for(int i=0;i<totalCalificaciones;i++){Calificacion c=calificaciones[i];if(c.getMatricula().equalsIgnoreCase(matricula)&&c.getMateria().equalsIgnoreCase(materia)){suma+=c.getCalificacion();n++;}}return n==0?0:suma/n;}
    public double promedioMateria(String materia){double suma=0;int n=0;for(int i=0;i<totalCalificaciones;i++)if(calificaciones[i].getMateria().equalsIgnoreCase(materia)){suma+=calificaciones[i].getCalificacion();n++;}return n==0?0:suma/n;}
    public String nombreEstudiante(String matricula){int i=buscarEstudiante(matricula);return i<0?"No encontrado":estudiantes[i].getNombreCompleto();}
    private static String limpiar(String s){return s==null?"":s.trim().toLowerCase(Locale.ROOT);}
    private void asegurarEstudiantes(){if(totalEstudiantes==estudiantes.length){Estudiante[]n=new Estudiante[estudiantes.length*2];for(int i=0;i<totalEstudiantes;i++)n[i]=estudiantes[i];estudiantes=n;}}
    private void asegurarMaterias(){if(totalMaterias==materias.length){Materia[]n=new Materia[materias.length*2];for(int i=0;i<totalMaterias;i++)n[i]=materias[i];materias=n;}}
    private void asegurarCalificaciones(){if(totalCalificaciones==calificaciones.length){Calificacion[]n=new Calificacion[calificaciones.length*2];for(int i=0;i<totalCalificaciones;i++)n[i]=calificaciones[i];calificaciones=n;}}
}
