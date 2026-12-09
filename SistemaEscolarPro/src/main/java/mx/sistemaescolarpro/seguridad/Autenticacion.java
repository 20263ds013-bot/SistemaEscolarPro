package mx.sistemaescolarpro.seguridad;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.*;
import java.util.*;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/** Gestiona cuentas por perfil; las contraseñas se almacenan con PBKDF2 y sal aleatoria. */
public final class Autenticacion {
    public enum Rol { TUTOR, DOCENTE, ALUMNO }
    public static final String PASSWORD_TUTOR_INICIAL = "Tutor123!";
    public static final String PASSWORD_ALUMNO_INICIAL = "Alumno123!";
    private static final int ITERACIONES = 150_000;
    private static final int BITS = 256;
    private final Path archivo;
    private final Map<String, Cuenta> cuentas = new LinkedHashMap<>();
    private final SecureRandom random = new SecureRandom();

    public Autenticacion(Path carpeta) throws IOException {
        this(carpeta, Autenticacion.class.getResourceAsStream("/UTEZ_DOCENTES_DEMO_HASH.csv"));
    }

    /** Permite que Android entregue el catálogo de cuentas desde sus assets internos. */
    public Autenticacion(Path carpeta, InputStream docentesDemo) throws IOException {
        Files.createDirectories(carpeta);
        archivo=carpeta.resolve("usuarios.csv");
        cargar();
        migrarDocentesAlRolPropio();
        cargarDocentesDemo(docentesDemo);
        crearPredeterminadas();
    }

    public synchronized Cuenta autenticar(String usuario,char[] password,Rol rol) {
        if(usuario==null||password==null)return null;
        String claveUsuario=usuario.trim().toLowerCase(Locale.ROOT);
        // Las cuentas docentes solo entran por el perfil DOCENTE y deben estar en el horario.
        if(rol==Rol.DOCENTE && mx.sistemaescolarpro.modelo.DocenteUTEZ.buscar(claveUsuario)==null)return null;
        // El perfil TUTOR queda reservado para la cuenta administrativa general.
        if(rol==Rol.TUTOR && !"tutor1".equals(claveUsuario))return null;
        Cuenta c=cuentas.get(claveUsuario);
        if(c==null||c.rol()!=rol)return null;
        byte[] calculado=derivar(password,c.sal());
        return MessageDigest.isEqual(calculado,c.hash())?c:null;
    }

    public synchronized void cambiarPassword(String usuario,char[] actual,char[] nueva) throws IOException {
        String key=normalizarUsuario(usuario);
        Cuenta c=cuentas.get(key);
        if(c==null||actual==null||!MessageDigest.isEqual(derivar(actual,c.sal()),c.hash()))
            throw new IllegalArgumentException("La contraseña actual no es correcta.");
        if(nueva==null||nueva.length<8)throw new IllegalArgumentException("La nueva contraseña debe tener al menos 8 caracteres.");
        byte[] sal=new byte[16];random.nextBytes(sal);
        cuentas.put(key,new Cuenta(c.usuario(),c.rol(),sal,derivar(nueva,sal),c.matricula()));
        guardar();
    }

    public synchronized void asignarAccesoAlumno(String usuario,char[] password,String matricula) throws IOException {
        String key=normalizarUsuario(usuario);
        if(key.trim().isEmpty()||!key.matches("[a-z0-9._-]{3,30}"))throw new IllegalArgumentException("El usuario debe tener entre 3 y 30 caracteres y usar letras minúsculas, números, punto, guion o guion bajo.");
        Cuenta anterior=cuentas.get(key);
        if(anterior!=null&&anterior.rol()!=Rol.ALUMNO)throw new IllegalArgumentException("Ese usuario ya pertenece a otro perfil.");
        byte[] sal,hash;
        if(password==null||password.length==0){
            if(anterior==null)throw new IllegalArgumentException("Escribe una contraseña para la nueva cuenta.");
            sal=anterior.sal();hash=anterior.hash();
        }else{
            if(password.length<8)throw new IllegalArgumentException("La contraseña debe tener al menos 8 caracteres.");
            sal=new byte[16];random.nextBytes(sal);hash=derivar(password,sal);
        }
        cuentas.put(key,new Cuenta(key,Rol.ALUMNO,sal,hash,matricula.trim().toUpperCase(Locale.ROOT)));
        guardar();
    }

    public synchronized void actualizarMatricula(String matriculaAnterior, String matriculaNueva) throws IOException {
        boolean cambio=false;
        for(var e:new ArrayList<>(cuentas.entrySet())){
            Cuenta c=e.getValue();
            if(c.rol()==Rol.ALUMNO&&c.matricula().equalsIgnoreCase(matriculaAnterior)){
                cuentas.put(e.getKey(),new Cuenta(c.usuario(),c.rol(),c.sal(),c.hash(),matriculaNueva.trim().toUpperCase(Locale.ROOT)));
                cambio=true;
            }
        }
        if(cambio)guardar();
    }

    public synchronized void desvincularMatricula(String matricula) throws IOException {
        boolean cambio=false;
        for(var e:new ArrayList<>(cuentas.entrySet())){Cuenta c=e.getValue();if(c.rol()==Rol.ALUMNO&&c.matricula().equalsIgnoreCase(matricula)){cuentas.put(e.getKey(),new Cuenta(c.usuario(),c.rol(),c.sal(),c.hash(),""));cambio=true;}}
        if(cambio)guardar();
    }

    public synchronized Cuenta cuentaDeMatricula(String matricula){for(Cuenta c:cuentas.values())if(c.rol()==Rol.ALUMNO&&c.matricula().equalsIgnoreCase(matricula))return c;return null;}
    public synchronized Cuenta cuentaPorUsuario(String usuario){return usuario==null?null:cuentas.get(usuario.trim().toLowerCase(Locale.ROOT));}
    public synchronized String usuarioAlumno(String matricula){Cuenta c=cuentaDeMatricula(matricula);return c==null?null:c.usuario();}

    private void crearPredeterminadas() throws IOException {
        if(!cuentas.containsKey("tutor1"))cuentas.put("tutor1",crear("tutor1",Rol.TUTOR,PASSWORD_TUTOR_INICIAL,""));
        if(!cuentas.containsKey("alumno1"))cuentas.put("alumno1",crear("alumno1",Rol.ALUMNO,PASSWORD_ALUMNO_INICIAL,""));
        guardar();
    }

    /** Convierte las cuentas docenteN antiguas (rol TUTOR) al nuevo perfil DOCENTE sin cambiar sus hashes. */
    private void migrarDocentesAlRolPropio() throws IOException {
        boolean cambio=false;
        for (Map.Entry<String, Cuenta> entry : new ArrayList<>(cuentas.entrySet())) {
            Cuenta c=entry.getValue();
            if (c.usuario().matches("docente[1-7]") && c.rol()==Rol.TUTOR) {
                cuentas.put(entry.getKey(), new Cuenta(c.usuario(), Rol.DOCENTE, c.sal(), c.hash(), c.matricula()));
                cambio=true;
            }
        }
        if(cambio)guardar();
    }

    private void cargarDocentesDemo(InputStream docentesDemo) throws IOException {
        // Los hashes PBKDF2 se precalculan al construir el paquete para no retrasar
        // el primer inicio con cientos de derivaciones de contraseña. El mismo
        // flujo permite cargar el archivo como recurso Java o como asset Android.
        if(docentesDemo==null)return;
        try(InputStream in=docentesDemo;
            BufferedReader r=new BufferedReader(new InputStreamReader(in,StandardCharsets.UTF_8))){
            String linea=r.readLine(); // encabezado
            while((linea=r.readLine())!=null){
                if(linea.trim().isEmpty())continue;
                String[] p=linea.split(",",-1);
                if(p.length!=5)continue;
                String usuario=p[0].trim().toLowerCase(Locale.ROOT);
                if(cuentas.containsKey(usuario))continue; // respetar una cuenta ya existente
                try{
                    Rol rol=Rol.valueOf(p[1]);
                    byte[] sal=Base64.getDecoder().decode(p[2]);
                    byte[] hash=Base64.getDecoder().decode(p[3]);
                    cuentas.put(usuario,new Cuenta(usuario,rol,sal,hash,p[4]));
                }catch(Exception ignorado){ /* omitir solo la fila inválida */ }
            }
        }
    }
    private Cuenta crear(String u,Rol r,String p,String m){byte[]s=new byte[16];random.nextBytes(s);return new Cuenta(u,r,s,derivar(p.toCharArray(),s),m);}
    private void cargar() throws IOException {
        if(!Files.exists(archivo))return;
        try(BufferedReader r=Files.newBufferedReader(archivo,StandardCharsets.UTF_8)){String l;boolean head=true;while((l=r.readLine())!=null){if(head){head=false;continue;}if(l.trim().isEmpty())continue;try{String[]p=l.split(",",-1);if(p.length!=5)continue;String u=p[0].toLowerCase(Locale.ROOT);Rol rol=Rol.valueOf(p[1]);cuentas.put(u,new Cuenta(u,rol,Base64.getDecoder().decode(p[2]),Base64.getDecoder().decode(p[3]),p[4]));}catch(Exception ignored){}}}
    }
    private void guardar() throws IOException {
        Path tmp=archivo.resolveSibling(archivo.getFileName()+".tmp");
        try(BufferedWriter w=Files.newBufferedWriter(tmp,StandardCharsets.UTF_8)){w.write("usuario,rol,sal,hash,matricula\n");for(Cuenta c:cuentas.values())w.write(c.usuario()+","+c.rol()+","+Base64.getEncoder().encodeToString(c.sal())+","+Base64.getEncoder().encodeToString(c.hash())+","+c.matricula()+"\n");}
        try{Files.move(tmp,archivo,StandardCopyOption.REPLACE_EXISTING,StandardCopyOption.ATOMIC_MOVE);}catch(IOException ex){Files.move(tmp,archivo,StandardCopyOption.REPLACE_EXISTING);}
    }
    private byte[] derivar(char[] password,byte[] sal){PBEKeySpec spec=new PBEKeySpec(password,sal,ITERACIONES,BITS);try{return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();}catch(GeneralSecurityException ex){throw new IllegalStateException("No se pudo comprobar la contraseña.",ex);}finally{spec.clearPassword();}}
    private static String normalizarUsuario(String s){return s==null?"":s.trim().toLowerCase(Locale.ROOT);}

    public record Cuenta(String usuario,Rol rol,byte[] sal,byte[] hash,String matricula){
        public Cuenta{sal=sal.clone();hash=hash.clone();matricula=matricula==null?"":matricula;}
        @Override public byte[] sal(){return sal.clone();}
        @Override public byte[] hash(){return hash.clone();}
    }
}
