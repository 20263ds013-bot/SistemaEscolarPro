package mx.sistemaescolarpro.datos;

import mx.sistemaescolarpro.modelo.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

/** Persistencia local en CSV: los arreglos permanecen en GestorEscolar. */
public final class RepositorioCSV {
    private final Path carpeta;
    public RepositorioCSV(Path carpeta) { this.carpeta = carpeta; }
    public Path getCarpeta() { return carpeta; }

    public int cargar(GestorEscolar g) throws IOException {
        Files.createDirectories(carpeta); int omitidos=0;
        Path est=carpeta.resolve("estudiantes.csv");
        if(Files.exists(est)) try(BufferedReader r=Files.newBufferedReader(est,StandardCharsets.UTF_8)){
            String l;boolean head=true;while((l=r.readLine())!=null){if(head){head=false;continue;}if(l.trim().isEmpty())continue;try{List<String>c=parse(l);if(c.size()>=9)g.registrarEstudiante(new Estudiante(c.get(0),c.get(1),c.get(2),c.get(3),c.get(4),c.get(7),c.get(5),c.get(8),c.get(6)));else g.registrarEstudiante(new Estudiante(c.get(0),c.get(1),c.get(2),c.get(3),c.get(4),c.get(5),c.get(6)));}catch(Exception ex){omitidos++;}}
        }
        Path mat=carpeta.resolve("materias.csv");
        if(Files.exists(mat)) try(BufferedReader r=Files.newBufferedReader(mat,StandardCharsets.UTF_8)){
            String l;boolean head=true;while((l=r.readLine())!=null){if(head){head=false;continue;}if(l.trim().isEmpty())continue;try{List<String>c=parse(l);g.registrarMateria(new Materia(c.get(0),Integer.parseInt(c.get(1))));}catch(Exception ex){omitidos++;}}
        }
        Path cal=carpeta.resolve("calificaciones.csv");
        if(Files.exists(cal)) try(BufferedReader r=Files.newBufferedReader(cal,StandardCharsets.UTF_8)){
            String l;boolean head=true;while((l=r.readLine())!=null){if(head){head=false;continue;}if(l.trim().isEmpty())continue;try{List<String>c=parse(l);g.registrarCalificacion(new Calificacion(c.get(0),Integer.parseInt(c.get(1)),c.get(2),Double.parseDouble(c.get(3))));}catch(Exception ex){omitidos++;}}
        }
        return omitidos;
    }

    public void guardarTodo(GestorEscolar g) throws IOException {
        Files.createDirectories(carpeta);
        escribir("estudiantes.csv", "matricula,nombre,apellidos,correo,telefono,nivel,grupo,carrera,cuatrimestre", w -> {
            for(Estudiante e:g.getEstudiantes()) w.write(csv(e.getMatricula())+","+csv(e.getNombre())+","+csv(e.getApellidos())+","+csv(e.getCorreo())+","+csv(e.getTelefono())+","+csv(e.getGrado())+","+csv(e.getGrupo())+","+csv(e.getCarrera())+","+csv(e.getCuatrimestre())+"\n");
        });
        escribir("materias.csv", "nombre,unidad,promedio_general", w -> {
            for(Materia m:g.getMaterias()) w.write(csv(m.getNombre())+","+m.getUnidad()+","+String.format(Locale.ROOT,"%.2f",g.promedioMateria(m.getNombre()))+"\n");
        });
        escribir("calificaciones.csv", "matricula,unidad,materia,calificacion", w -> {
            for(Calificacion c:g.getCalificaciones()) w.write(csv(c.getMatricula())+","+c.getUnidad()+","+csv(c.getMateria())+","+String.format(Locale.ROOT,"%.2f",c.getCalificacion())+"\n");
        });
    }

    private void escribir(String nombre,String encabezado,Escritor bloque)throws IOException{
        Path destino=carpeta.resolve(nombre),tmp=carpeta.resolve(nombre+".tmp");
        try(BufferedWriter w=Files.newBufferedWriter(tmp,StandardCharsets.UTF_8)){w.write(encabezado);w.newLine();bloque.escribir(w);}
        try{Files.move(tmp,destino,StandardCopyOption.REPLACE_EXISTING,StandardCopyOption.ATOMIC_MOVE);}catch(IOException ex){Files.move(tmp,destino,StandardCopyOption.REPLACE_EXISTING);}
    }
    @FunctionalInterface private interface Escritor{void escribir(BufferedWriter w)throws IOException;}
    private static String csv(String s){return "\""+s.replace("\"","\"\"")+"\"";}
    private static List<String> parse(String linea){List<String>out=new ArrayList<>();StringBuilder b=new StringBuilder();boolean q=false;for(int i=0;i<linea.length();i++){char c=linea.charAt(i);if(c=='\"'){if(q&&i+1<linea.length()&&linea.charAt(i+1)=='\"'){b.append('\"');i++;}else q=!q;}else if(c==','&&!q){out.add(b.toString());b.setLength(0);}else b.append(c);}if(q)throw new IllegalArgumentException("CSV incorrecto");out.add(b.toString());return out;}
}
