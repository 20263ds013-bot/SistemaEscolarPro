package mx.sistemaescolarpro.ui;

import mx.sistemaescolarpro.datos.RepositorioCSV;
import mx.sistemaescolarpro.modelo.*;
import mx.sistemaescolarpro.seguridad.Autenticacion;
import mx.sistemaescolarpro.seguridad.Validador;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.IOException;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.LinkedHashSet;

/** Interfaz principal de Sistema Escolar Pro 3.5.0 con navegación y formularios rediseñados. */
public final class SistemaEscolarPro extends JFrame {
    private static final Color NAVY = new Color(24, 43, 66);
    private static final Color BLUE = new Color(35, 104, 149);
    private static final Color TEAL = new Color(24, 133, 128);
    private static final Color BG = new Color(244, 247, 250);
    private static final Color WHITE = Color.WHITE;
    private static final Color TEXT = new Color(42, 57, 72);
    private static final Color MUTED = new Color(112, 127, 143);

    private final GestorEscolar gestor;
    private final RepositorioCSV repositorio;
    private final Autenticacion autenticacion;
    private Autenticacion.Rol rolSeleccionado;
    private Autenticacion.Cuenta cuentaActiva;
    private final CardLayout tarjetas = new CardLayout();
    private final JPanel raiz = new JPanel(tarjetas);

    public SistemaEscolarPro(GestorEscolar gestor, RepositorioCSV repositorio, Autenticacion autenticacion) {
        super("Sistema Escolar Pro | Gestión académica");
        this.gestor=gestor; this.repositorio=repositorio; this.autenticacion=autenticacion;
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(980,680));
        Dimension pantalla = Toolkit.getDefaultToolkit().getScreenSize();
        int ancho = Math.min(1240, Math.max(980, pantalla.width - 60));
        int alto = Math.min(860, Math.max(680, pantalla.height - 80));
        setSize(ancho, alto);
        setLocationRelativeTo(null);
        setContentPane(raiz);
        mostrarVista("perfil", crearSelectorPerfil());
    }

    private JPanel crearSelectorPerfil() {
        JPanel base=new JPanel(new BorderLayout());base.setBackground(BG);
        JPanel hero=new JPanel();hero.setBackground(NAVY);hero.setLayout(new BoxLayout(hero,BoxLayout.Y_AXIS));hero.setBorder(new EmptyBorder(28,34,26,34));
        JLabel marca=label("SISTEMA ESCOLAR PRO",new Font("SansSerif",Font.BOLD,15),new Color(133,211,211));marca.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel titulo=label("Gestión escolar en un solo lugar.",new Font("SansSerif",Font.BOLD,30),WHITE);titulo.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel sub=label("Acceso organizado para tutores, docentes y estudiantes",new Font("SansSerif",Font.PLAIN,16),new Color(214,225,236));sub.setAlignmentX(Component.CENTER_ALIGNMENT);
        hero.add(marca);hero.add(Box.createVerticalStrut(16));hero.add(titulo);hero.add(Box.createVerticalStrut(9));hero.add(sub);
        base.add(hero,BorderLayout.NORTH);

        JPanel centro=new JPanel(new GridBagLayout());centro.setBackground(BG);
        JPanel contenido=new JPanel();contenido.setOpaque(false);contenido.setLayout(new BoxLayout(contenido,BoxLayout.Y_AXIS));
        contenido.setBorder(new EmptyBorder(16,18,18,18));
        JLabel pregunta=label("¿Qué tipo de usuario eres?",new Font("SansSerif",Font.BOLD,25),TEXT);pregunta.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel detalle=label("Selecciona tu perfil para continuar al inicio de sesión.",new Font("SansSerif",Font.PLAIN,14),MUTED);detalle.setAlignmentX(Component.CENTER_ALIGNMENT);
        contenido.add(pregunta);contenido.add(Box.createVerticalStrut(8));contenido.add(detalle);contenido.add(Box.createVerticalStrut(26));
        JPanel opciones=new JPanel(new GridLayout(1,3,16,0));opciones.setOpaque(false);opciones.setPreferredSize(new Dimension(900,225));opciones.setMaximumSize(new Dimension(900,225));
        opciones.add(crearTarjetaPerfil("TUTOR","Administración general:<br>estudiantes, materias,<br>calificaciones y grupos","▤",BLUE,()->seleccionarPerfil(Autenticacion.Rol.TUTOR)));
        opciones.add(crearTarjetaPerfil("DOCENTE","Consulta tus asignaturas,<br>horario y captura calificaciones<br>de tus materias","▦",TEAL,()->seleccionarPerfil(Autenticacion.Rol.DOCENTE)));
        opciones.add(crearTarjetaPerfil("ALUMNO","Consulta únicamente tus datos<br>y resultados académicos","⌂",new Color(111,91,157),()->seleccionarPerfil(Autenticacion.Rol.ALUMNO)));
        contenido.add(opciones);centro.add(contenido);base.add(centro,BorderLayout.CENTER);
        JLabel pie=label("SISTEMA ESCOLAR PRO 3.5.0  •  Aplicación académica multiplataforma",new Font("SansSerif",Font.PLAIN,11),MUTED);pie.setBorder(new EmptyBorder(0,0,18,0));pie.setHorizontalAlignment(SwingConstants.CENTER);base.add(pie,BorderLayout.SOUTH);
        return base;
    }

    private JPanel crearTarjetaPerfil(String titulo,String detalle,String simbolo,Color color,Runnable accion){
        JPanel tarjeta=new JPanel(new BorderLayout(8,12));tarjeta.setBackground(WHITE);tarjeta.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(222,230,237)),new EmptyBorder(19,20,18,20)));
        JLabel icon=label(simbolo,new Font("SansSerif",Font.BOLD,35),color);icon.setHorizontalAlignment(SwingConstants.CENTER);
        JLabel name=label(titulo,new Font("SansSerif",Font.BOLD,17),TEXT);name.setHorizontalAlignment(SwingConstants.CENTER);
        JLabel desc=label("<html><div align='center'>"+detalle+"</div></html>",new Font("SansSerif",Font.PLAIN,12),MUTED);desc.setHorizontalAlignment(SwingConstants.CENTER);desc.setPreferredSize(new Dimension(235,56));desc.setMaximumSize(new Dimension(235,56));
        JButton elegir=boton("Elegir perfil",color);elegir.setPreferredSize(new Dimension(170,42));elegir.addActionListener(e->accion.run());
        JPanel centro=new JPanel();centro.setOpaque(false);centro.setLayout(new BoxLayout(centro,BoxLayout.Y_AXIS));icon.setAlignmentX(Component.CENTER_ALIGNMENT);name.setAlignmentX(Component.CENTER_ALIGNMENT);desc.setAlignmentX(Component.CENTER_ALIGNMENT);elegir.setAlignmentX(Component.CENTER_ALIGNMENT);
        centro.add(icon);centro.add(Box.createVerticalStrut(8));centro.add(name);centro.add(Box.createVerticalStrut(7));centro.add(desc);centro.add(Box.createVerticalStrut(15));centro.add(elegir);
        tarjeta.add(centro,BorderLayout.CENTER);return tarjeta;
    }

    private void mostrarVista(String nombre, JPanel vista) {
        raiz.removeAll();
        raiz.add(vista, nombre);
        tarjetas.show(raiz, nombre);
        raiz.revalidate();
        raiz.repaint();
    }

    private void seleccionarPerfil(Autenticacion.Rol rol){
        rolSeleccionado=rol;
        mostrarLogin();
    }

    private void mostrarLogin(){
        JPanel base=new JPanel(new GridBagLayout());
        base.setBackground(BG);
        JPanel tarjeta=new JPanel(new BorderLayout(0,20));
        tarjeta.setBackground(WHITE);
        tarjeta.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(222,230,237)),
                new EmptyBorder(30,36,30,36)));
        tarjeta.setPreferredSize(new Dimension(500,390));

        JPanel encabezado=new JPanel();
        encabezado.setOpaque(false);
        encabezado.setLayout(new BoxLayout(encabezado,BoxLayout.Y_AXIS));
        JLabel marca=label("SISTEMA ESCOLAR PRO",new Font("SansSerif",Font.BOLD,12),TEAL);
        marca.setAlignmentX(Component.CENTER_ALIGNMENT);
        String perfilTexto=switch(rolSeleccionado){case TUTOR->"Tutor";case DOCENTE->"Docente";case ALUMNO->"Alumno";};
        JLabel titulo=label("Inicio de sesión · "+perfilTexto,
                new Font("SansSerif",Font.BOLD,25),TEXT);
        titulo.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel desc=label("Ingresa tu usuario y contraseña para continuar",new Font("SansSerif",Font.PLAIN,13),MUTED);
        desc.setAlignmentX(Component.CENTER_ALIGNMENT);
        encabezado.add(marca);encabezado.add(Box.createVerticalStrut(12));
        encabezado.add(titulo);encabezado.add(Box.createVerticalStrut(8));encabezado.add(desc);
        tarjeta.add(encabezado,BorderLayout.NORTH);

        JTextField usuario=new JTextField(22);
        JPasswordField password=new JPasswordField(22);
        JPanel campos=new JPanel();campos.setOpaque(false);campos.setLayout(new BoxLayout(campos,BoxLayout.Y_AXIS));
        JPanel campoUsuario=campo("USUARIO",usuario);
        campoUsuario.setAlignmentX(Component.LEFT_ALIGNMENT);
        campoUsuario.setMaximumSize(new Dimension(420,68));
        campos.add(campoUsuario);
        campos.add(Box.createVerticalStrut(12));
        JCheckBox mostrar = new JCheckBox("Mostrar contraseña");
        mostrar.setOpaque(false);
        mostrar.setFont(new Font("SansSerif", Font.PLAIN, 12));
        mostrar.setForeground(MUTED);
        char caracterOculto = password.getEchoChar();
        mostrar.addActionListener(e -> password.setEchoChar(mostrar.isSelected() ? (char) 0 : caracterOculto));
        JPanel bloqueClave = new JPanel(new BorderLayout(0, 6));
        bloqueClave.setOpaque(false);
        bloqueClave.add(campo("CONTRASEÑA", password), BorderLayout.CENTER);
        bloqueClave.add(mostrar, BorderLayout.SOUTH);
        bloqueClave.setAlignmentX(Component.LEFT_ALIGNMENT);
        bloqueClave.setMaximumSize(new Dimension(420,88));
        campos.add(bloqueClave);
        tarjeta.add(campos,BorderLayout.CENTER);

        JPanel acciones=new JPanel(new GridLayout(1,2,12,0));acciones.setOpaque(false);
        JButton volver=botonSecundario("Cambiar perfil");
        JButton entrar=boton("Entrar al sistema",BLUE);
        volver.setToolTipText("Regresar al selector de Tutor, Docente y Alumno.");
        entrar.setToolTipText("Validar tus datos y abrir el panel correspondiente a tu perfil.");
        volver.addActionListener(e->cerrarSeleccionPerfil());
        entrar.addActionListener(e->procesarLogin(usuario.getText(),password.getPassword()));
        password.addActionListener(e->procesarLogin(usuario.getText(),password.getPassword()));
        acciones.add(volver);acciones.add(entrar);tarjeta.add(acciones,BorderLayout.SOUTH);
        base.add(tarjeta);
        mostrarVista("login",base);
        SwingUtilities.invokeLater(usuario::requestFocusInWindow);
        getRootPane().setDefaultButton(entrar);
    }

    private void cerrarSeleccionPerfil(){
        rolSeleccionado=null;
        getRootPane().setDefaultButton(null);
        mostrarVista("perfil",crearSelectorPerfil());
    }

    private JPanel campo(String texto,JComponent entrada){JPanel p=new JPanel(new BorderLayout(0,5));p.setOpaque(false);JLabel l=label(texto,new Font("SansSerif",Font.BOLD,11),MUTED);p.add(l,BorderLayout.NORTH);entrada.setFont(new Font("SansSerif",Font.PLAIN,14));entrada.setFont(new Font("SansSerif",Font.PLAIN,14));
        entrada.setPreferredSize(new Dimension(300,42));
        if (entrada instanceof JTextField campo) {
            campo.setBackground(WHITE);
            campo.setForeground(TEXT);
            campo.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(205,216,226)), new EmptyBorder(8,11,8,11)));
        }
        p.add(entrada,BorderLayout.CENTER);return p;}

    private void procesarLogin(String usuario,char[] password){
        Autenticacion.Cuenta c=autenticacion.autenticar(usuario,password,rolSeleccionado);
        java.util.Arrays.fill(password,'\0');
        if(c==null){JOptionPane.showMessageDialog(this,"Usuario o contraseña incorrectos para el perfil seleccionado.","No fue posible iniciar sesión",JOptionPane.ERROR_MESSAGE);return;}
        cuentaActiva=c;
        switch(c.rol()){
            case TUTOR -> mostrarPanelTutor();
            case DOCENTE -> mostrarPanelDocente();
            case ALUMNO -> mostrarPanelAlumno();
        }
    }

    private void mostrarPanelTutor(){getRootPane().setDefaultButton(null);mostrarVista("tutor",crearPanelTutor());}

    private JPanel crearPanelTutor(){
        JPanel p=new JPanel(new BorderLayout());p.setBackground(BG);
        p.add(crearEncabezadoPanel("Gestión Académica","Administración escolar general",true),BorderLayout.NORTH);
        JTabbedPane tabs=new JTabbedPane(JTabbedPane.TOP);
        tabs.setFont(new Font("SansSerif",Font.BOLD,13));
        tabs.setTabLayoutPolicy(JTabbedPane.SCROLL_TAB_LAYOUT);
        tabs.addTab("Resumen",crearResumen(tabs));
        tabs.addTab("Estudiantes",crearPanelEstudiantes());
        tabs.addTab("Materias",crearPanelMaterias());
        tabs.addTab("Calificaciones",crearPanelCalificaciones());
        tabs.addTab("Docentes y horario",crearPanelOrganizacionDocente());
        tabs.setToolTipTextAt(0,"Indicadores generales y accesos rápidos.");
        tabs.setToolTipTextAt(1,"Registrar, editar, eliminar y localizar expedientes.");
        tabs.setToolTipTextAt(2,"Administrar el catálogo de materias por unidad.");
        tabs.setToolTipTextAt(3,"Capturar, corregir y consultar calificaciones.");
        tabs.setToolTipTextAt(4,"Consultar docentes asignados y el horario del grupo.");
        tabs.addChangeListener(e->{if(tabs.getSelectedIndex()==0)tabs.setComponentAt(0,crearResumen(tabs));});
        p.add(tabs,BorderLayout.CENTER);return p;
    }

    /** Panel docente: solo asignaturas propias, horario personal y notas de sus materias. */
    private void mostrarPanelDocente(){getRootPane().setDefaultButton(null);mostrarVista("docente",crearPanelDocente());}

    private JPanel crearPanelDocente(){
        DocenteUTEZ.Perfil perfil=DocenteUTEZ.buscar(cuentaActiva.usuario());
        JPanel p=new JPanel(new BorderLayout());p.setBackground(BG);
        String nombre=perfil==null?cuentaActiva.usuario():perfil.nombre();
        String materias=perfil==null?"Sin asignaturas asignadas":perfil.materias();
        p.add(crearEncabezadoPanel("Bienvenido(a), "+nombre,"Docente · Materias: "+materias+" · Grupo 1°A-DS · Turno matutino",false),BorderLayout.NORTH);
        JTabbedPane tabs=new JTabbedPane(JTabbedPane.TOP);tabs.setFont(new Font("SansSerif",Font.BOLD,13));tabs.setTabLayoutPolicy(JTabbedPane.SCROLL_TAB_LAYOUT);
        tabs.addTab("Mis materias",crearPanelMateriasDocente());
        tabs.addTab("Mi horario",crearPanelHorario());
        tabs.addTab("Calificaciones",crearPanelCalificacionesDocente());
        tabs.setToolTipTextAt(0,"Consulta las asignaturas y unidades a tu cargo.");
        tabs.setToolTipTextAt(1,"Consulta los días, horas y aulas de tus clases.");
        tabs.setToolTipTextAt(2,"Captura o corrige calificaciones de tus materias y grupo.");
        p.add(tabs,BorderLayout.CENTER);return p;
    }

    private JPanel crearPanelMateriasDocente(){
        DocenteUTEZ.Perfil perfil=DocenteUTEZ.buscar(cuentaActiva.usuario());
        JPanel base=new JPanel(new BorderLayout(0,12));base.setBackground(BG);base.setBorder(new EmptyBorder(18,20,18,20));
        JPanel intro=new JPanel();intro.setBackground(WHITE);intro.setLayout(new BoxLayout(intro,BoxLayout.Y_AXIS));intro.setBorder(new EmptyBorder(14,18,14,18));
        intro.add(label("ASIGNATURAS A MI CARGO",new Font("SansSerif",Font.BOLD,15),TEXT));
        intro.add(Box.createVerticalStrut(5));intro.add(label("Consulta las materias asignadas a tu perfil. La administración del catálogo corresponde al tutor.",new Font("SansSerif",Font.PLAIN,12),MUTED));
        DefaultTableModel m=modelo("MATERIA","UNIDAD","GRUPO","HORAS SEMANALES","PROMEDIO DEL GRUPO");JTable tabla=tabla(m);
        if(perfil!=null){
            for(String materia:nombresMateriasDocente()){
                int horas=0;for(HorarioUTEZ.Clase c:HorarioUTEZ.paraDocente(cuentaActiva.usuario()))if(c.materia().equalsIgnoreCase(materia))horas++;
                for(int u=1;u<=4;u++)m.addRow(new Object[]{materia,u,perfil.grupo(),horas, String.format(Locale.ROOT,"%.2f",gestor.promedioMateria(materia))});
            }
        }
        JPanel aviso=new JPanel(new BorderLayout());aviso.setBackground(WHITE);aviso.setBorder(new EmptyBorder(10,14,10,14));
        aviso.add(label("Puedes capturar y modificar calificaciones únicamente de las asignaturas que aparecen en este perfil.",new Font("SansSerif",Font.PLAIN,11),MUTED),BorderLayout.CENTER);
        JPanel centro=new JPanel(new BorderLayout(0,10));centro.setOpaque(false);centro.add(new JScrollPane(tabla),BorderLayout.CENTER);centro.add(aviso,BorderLayout.SOUTH);
        base.add(intro,BorderLayout.NORTH);base.add(centro,BorderLayout.CENTER);return base;
    }

    private boolean estudiantePerteneceGrupo(String matricula,String grupo){
        int indice=gestor.buscarEstudiante(matricula);
        return indice>=0 && gestor.getEstudiante(indice).getGrupo().equalsIgnoreCase(grupo);
    }

    private Set<String> nombresMateriasDocente(){
        Set<String> resultado=new LinkedHashSet<>();DocenteUTEZ.Perfil p=DocenteUTEZ.buscar(cuentaActiva.usuario());
        if(p!=null)for(String m:p.materias().split(";")){String limpio=m.trim();if(!limpio.isEmpty())resultado.add(limpio);}
        return resultado;
    }

    private JPanel crearPanelCalificacionesDocente(){
        Set<String> permitidas=nombresMateriasDocente();
        DefaultTableModel m=modelo("MATRÍCULA","ESTUDIANTE","MATERIA","UNIDAD","CALIFICACIÓN","PROMEDIO DE MATERIA");JTable tabla=tabla(m);JPanel p=panelTabla(tabla);
        DocenteUTEZ.Perfil perfil=DocenteUTEZ.buscar(cuentaActiva.usuario());
        String grupoPermitido=perfil==null?"":perfil.grupo();
        Runnable actualizar=()->{m.setRowCount(0);for(Calificacion c:gestor.getCalificaciones())if(permitidas.contains(c.getMateria())&&estudiantePerteneceGrupo(c.getMatricula(),grupoPermitido))m.addRow(filaCalificacion(c));};
        JButton agregar=boton("+ Capturar calificación",TEAL),editar=botonSecundario("Editar seleccionada"),buscar=botonSecundario("Buscar calificación"),todos=botonSecundario("Mostrar todas");
        agregar.addActionListener(e->{Calificacion c=formularioCalificacion(null,permitidas);if(c!=null)try{gestor.registrarCalificacion(c);guardar();actualizar.run();}catch(Exception ex){error(ex);}});
        editar.addActionListener(e->{int row=tabla.getSelectedRow();if(row<0){avisoSeleccion();return;}row=tabla.convertRowIndexToModel(row);Calificacion old=gestor.getCalificacion(gestor.buscarCalificacion(String.valueOf(m.getValueAt(row,0)),String.valueOf(m.getValueAt(row,2)),Integer.parseInt(String.valueOf(m.getValueAt(row,3)))));Calificacion c=formularioCalificacion(old,permitidas);if(c!=null)try{gestor.actualizarCalificacion(old.getClave(),c);guardar();actualizar.run();}catch(Exception ex){error(ex);}});
        buscar.addActionListener(e->{String q=JOptionPane.showInputDialog(this,"Buscar por matrícula, alumno o materia:");if(q==null)return;m.setRowCount(0);for(Calificacion c:gestor.buscarCalificaciones(q))if(permitidas.contains(c.getMateria())&&estudiantePerteneceGrupo(c.getMatricula(),grupoPermitido))m.addRow(filaCalificacion(c));});
        todos.addActionListener(e->actualizar.run());barra(p,"Calificaciones de mis asignaturas","Solo aparecen los estudiantes del grupo y las materias asignadas a este perfil.",agregar,editar,buscar,todos);actualizar.run();return p;
    }

    private JPanel crearPanelOrganizacionDocente(){
        JPanel base=new JPanel(new BorderLayout());base.setBackground(BG);JTabbedPane tabs=new JTabbedPane(JTabbedPane.TOP);tabs.setFont(new Font("SansSerif",Font.BOLD,12));tabs.setTabLayoutPolicy(JTabbedPane.SCROLL_TAB_LAYOUT);
        tabs.addTab("Directorio docente",crearPanelDocentes());tabs.addTab("Horario del grupo",crearPanelHorario());base.add(tabs,BorderLayout.CENTER);return base;
    }

    private JPanel crearEncabezadoPanel(String titulo,String sub,boolean tutor){
        JPanel top=new JPanel(new BorderLayout());top.setBackground(NAVY);top.setBorder(new EmptyBorder(17,25,17,25));
        JPanel textos=new JPanel();textos.setOpaque(false);textos.setLayout(new BoxLayout(textos,BoxLayout.Y_AXIS));textos.add(label(titulo,new Font("SansSerif",Font.BOLD,22),WHITE));textos.add(Box.createVerticalStrut(3));textos.add(label(sub,new Font("SansSerif",Font.PLAIN,12),new Color(212,225,236)));
        JPanel acciones=new JPanel(new FlowLayout(FlowLayout.RIGHT,7,4));acciones.setOpaque(false);
        DocenteUTEZ.Perfil perfil=cuentaActiva.rol()==Autenticacion.Rol.DOCENTE?DocenteUTEZ.buscar(cuentaActiva.usuario()):null;
        String sesion=perfil!=null?"Docente · "+perfil.nombre():switch(cuentaActiva.rol()){case TUTOR->"Sesión de tutor";case DOCENTE->"Sesión docente";case ALUMNO->"Sesión de alumno";};
        JLabel usuario=label(sesion,new Font("SansSerif",Font.BOLD,12),new Color(212,225,236));
        usuario.setToolTipText(perfil==null?cuentaActiva.usuario():"Imparte: "+perfil.materias());
        JButton cambiar=boton("Mi contraseña",new Color(60,112,125));
        cambiar.setToolTipText("Actualizar la contraseña de esta cuenta.");
        cambiar.addActionListener(e->cambiarPassword());
        JButton salir=botonSecundario("Cerrar sesión");
        salir.setToolTipText("Cerrar esta sesión y volver al selector de perfiles.");
        salir.addActionListener(e->cerrarSesion());
        acciones.add(usuario);acciones.add(cambiar);acciones.add(salir);top.add(textos,BorderLayout.WEST);top.add(acciones,BorderLayout.EAST);return top;
    }

    private JPanel crearPanelDocentes(){
        JPanel base=new JPanel(new BorderLayout(0,12));base.setBackground(BG);base.setBorder(new EmptyBorder(18,20,18,20));
        JPanel intro=new JPanel();intro.setBackground(WHITE);intro.setLayout(new BoxLayout(intro,BoxLayout.Y_AXIS));
        intro.setBorder(new EmptyBorder(14,18,14,18));
        intro.add(label("DIRECTORIO DOCENTE · GRUPO 1°A-DS",new Font("SansSerif",Font.BOLD,15),TEXT));
        intro.add(Box.createVerticalStrut(5));
        intro.add(label("TSU en Desarrollo de Software Multiplataforma · DATID · Septiembre–Diciembre 2026",new Font("SansSerif",Font.PLAIN,12),MUTED));
        intro.add(Box.createVerticalStrut(5));
        intro.add(label("Directora de División Académica: "+DocenteUTEZ.DIRECTORA_DIVISION,new Font("SansSerif",Font.PLAIN,12),BLUE));
        DefaultTableModel m=modelo("DOCENTE","ASIGNATURAS A CARGO","CARRERA","GRUPO","TURNO");
        JTable tabla=tabla(m);
        for(Map.Entry<String,DocenteUTEZ.Perfil> e:DocenteUTEZ.todos().entrySet()){
            DocenteUTEZ.Perfil d=e.getValue();
            m.addRow(new Object[]{d.nombre(),d.materias().replace("; "," / "),d.carrera(),d.grupo(),d.turno()});
        }
        JScrollPane tablaScroll=new JScrollPane(tabla);
        tablaScroll.setBorder(BorderFactory.createLineBorder(new Color(220,228,236)));
        base.add(intro,BorderLayout.NORTH);base.add(tablaScroll,BorderLayout.CENTER);return base;
    }

    private JPanel crearPanelHorario(){
        JPanel base=new JPanel(new BorderLayout(0,12));base.setBackground(BG);base.setBorder(new EmptyBorder(18,20,18,20));
        DocenteUTEZ.Perfil perfil=DocenteUTEZ.buscar(cuentaActiva.usuario());
        String titulo=perfil==null?"HORARIO COMPLETO DEL GRUPO 1°A-DS":"HORARIO PERSONAL · "+perfil.nombre().toUpperCase(Locale.ROOT);
        String subtitulo="TSU en Desarrollo de Software Multiplataforma · Matutino · Septiembre–Diciembre 2026";
        if(perfil!=null)subtitulo="Materias: "+perfil.materias()+" · Grupo "+perfil.grupo();
        JPanel intro=new JPanel();intro.setBackground(WHITE);intro.setLayout(new BoxLayout(intro,BoxLayout.Y_AXIS));intro.setBorder(new EmptyBorder(14,18,14,18));
        intro.add(label(titulo,new Font("SansSerif",Font.BOLD,15),TEXT));intro.add(Box.createVerticalStrut(5));intro.add(label(subtitulo,new Font("SansSerif",Font.PLAIN,12),MUTED));
        DefaultTableModel m=modelo("DÍA","HORARIO","ASIGNATURA","DOCENTE","AULA / CLAVE");JTable tabla=tabla(m);
        java.util.List<HorarioUTEZ.Clase> clases=HorarioUTEZ.paraDocente(cuentaActiva.usuario());
        for(HorarioUTEZ.Clase c:clases)m.addRow(new Object[]{c.dia(),c.hora(),c.materia(),c.docente(),c.aula()});
        JPanel nota=new JPanel(new BorderLayout());nota.setBackground(WHITE);nota.setBorder(new EmptyBorder(10,14,10,14));
        nota.add(label(perfil==null?"Vista administrativa del horario compartido del grupo.":"Se muestran únicamente las clases asociadas a las materias del perfil docente.",new Font("SansSerif",Font.PLAIN,11),MUTED),BorderLayout.CENTER);
        JPanel tablaYNota=new JPanel(new BorderLayout(0,10));tablaYNota.setOpaque(false);tablaYNota.add(new JScrollPane(tabla),BorderLayout.CENTER);tablaYNota.add(nota,BorderLayout.SOUTH);
        base.add(intro,BorderLayout.NORTH);base.add(tablaYNota,BorderLayout.CENTER);return base;
    }

    private JPanel crearResumen(JTabbedPane navegacion){
        JPanel p=new JPanel(new BorderLayout(0,18));
        p.setBackground(BG);
        p.setBorder(new EmptyBorder(24,26,24,26));

        JPanel intro=new JPanel();
        intro.setOpaque(false);
        intro.setLayout(new BoxLayout(intro,BoxLayout.Y_AXIS));
        intro.add(label("Panel de control",new Font("SansSerif",Font.BOLD,25),TEXT));
        intro.add(Box.createVerticalStrut(5));
        intro.add(label("Consulta los indicadores y accede directamente a las tareas académicas.",new Font("SansSerif",Font.PLAIN,13),MUTED));

        JPanel cards=new JPanel(new GridLayout(1,4,14,0));
        cards.setOpaque(false);
        cards.add(estadistica("Estudiantes registrados",String.valueOf(gestor.getTotalEstudiantes()),BLUE));
        cards.add(estadistica("Materias en catálogo",String.valueOf(gestor.getTotalMaterias()),TEAL));
        cards.add(estadistica("Calificaciones capturadas",String.valueOf(gestor.getTotalCalificaciones()),new Color(127,91,164)));
        cards.add(estadistica("Promedio general",String.format(Locale.ROOT,"%.2f",promedioGeneral()),new Color(185,129,50)));
        cards.setPreferredSize(new Dimension(900,128));
        cards.setMaximumSize(new Dimension(1200,128));

        JPanel accesos=new JPanel(new BorderLayout(0,12));
        accesos.setBackground(WHITE);
        accesos.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(225,232,238)),new EmptyBorder(18,20,18,20)));
        JPanel encabezado=new JPanel();
        encabezado.setOpaque(false);
        encabezado.setLayout(new BoxLayout(encabezado,BoxLayout.Y_AXIS));
        encabezado.add(label("Accesos rápidos",new Font("SansSerif",Font.BOLD,16),TEXT));
        encabezado.add(Box.createVerticalStrut(4));
        encabezado.add(label("Elige una tarea para abrir su sección de trabajo.",new Font("SansSerif",Font.PLAIN,12),MUTED));
        JPanel botones=new JPanel(new FlowLayout(FlowLayout.LEFT,10,2));
        botones.setOpaque(false);
        botones.setPreferredSize(new Dimension(850,58));
        JButton estudiantes=boton("+ Registrar estudiante",BLUE);
        estudiantes.setToolTipText("Abrir la sección Estudiantes para crear un nuevo expediente.");
        estudiantes.addActionListener(e->navegacion.setSelectedIndex(1));
        JButton materias=boton("Administrar materias",TEAL);
        materias.setToolTipText("Abrir el catálogo para registrar, editar o buscar materias.");
        materias.addActionListener(e->navegacion.setSelectedIndex(2));
        JButton calificaciones=boton("Capturar calificaciones",new Color(105,83,145));
        calificaciones.setToolTipText("Abrir la captura y consulta de calificaciones.");
        calificaciones.addActionListener(e->navegacion.setSelectedIndex(3));
        for(JButton b:new JButton[]{estudiantes,materias,calificaciones}){
            b.setPreferredSize(new Dimension(245,48));
            b.setMaximumSize(new Dimension(245,48));
        }
        botones.add(estudiantes);botones.add(materias);botones.add(calificaciones);
        accesos.add(encabezado,BorderLayout.NORTH);
        accesos.add(botones,BorderLayout.CENTER);

        JPanel centro=new JPanel();
        centro.setOpaque(false);
        centro.setLayout(new BoxLayout(centro,BoxLayout.Y_AXIS));
        cards.setAlignmentX(Component.LEFT_ALIGNMENT);
        accesos.setAlignmentX(Component.LEFT_ALIGNMENT);
        accesos.setMaximumSize(new Dimension(1200,160));
        centro.add(cards);
        centro.add(Box.createVerticalStrut(18));
        centro.add(accesos);
        p.add(intro,BorderLayout.NORTH);
        p.add(centro,BorderLayout.CENTER);
        return p;
    }

    private JPanel estadistica(String nombre,String valor,Color color){
        JPanel p=new JPanel(new BorderLayout(0,8));
        p.setBackground(WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(3,0,0,0,color),
                new EmptyBorder(15,16,14,16)));
        p.add(label(nombre,new Font("SansSerif",Font.BOLD,11),MUTED),BorderLayout.NORTH);
        JLabel numero=label(valor,new Font("SansSerif",Font.BOLD,28),TEXT);
        p.add(numero,BorderLayout.CENTER);
        p.setPreferredSize(new Dimension(190,124));
        return p;
    }
    private double promedioGeneral(){if(gestor.getTotalCalificaciones()==0)return 0;double s=0;for(Calificacion c:gestor.getCalificaciones())s+=c.getCalificacion();return s/gestor.getTotalCalificaciones();}

    private JPanel crearPanelEstudiantes(){
        DefaultTableModel m=modelo("MATRÍCULA","NOMBRE","APELLIDOS","CORREO","TELÉFONO","CARRERA","NIVEL","CUATRIMESTRE","GRUPO","USUARIO DE ACCESO");JTable tabla=tabla(m);JPanel p=panelTabla(tabla);
        Runnable actualizar=()->{m.setRowCount(0);for(Estudiante e:gestor.getEstudiantes()){String u=autenticacion.usuarioAlumno(e.getMatricula());m.addRow(new Object[]{e.getMatricula(),e.getNombre(),e.getApellidos(),e.getCorreo(),e.getTelefono(),e.getCarrera(),e.getGrado(),e.getCuatrimestre(),e.getGrupo(),u==null?"Sin acceso":u});}};
        JButton agregar=boton("+ Nuevo estudiante",TEAL),editar=botonSecundario("Editar seleccionado"),eliminar=botonPeligro("Eliminar seleccionado"),buscar=botonSecundario("Buscar estudiante"),todos=botonSecundario("Mostrar directorio"),acceso=boton("Crear acceso de alumno",BLUE);
        agregar.addActionListener(e->{Estudiante nuevo=formularioEstudiante(null);if(nuevo!=null)try{gestor.registrarEstudiante(nuevo);guardar();actualizar.run();}catch(Exception ex){error(ex);}});
        editar.addActionListener(e->{int row=tabla.getSelectedRow();if(row<0){avisoSeleccion();return;}String key=String.valueOf(m.getValueAt(tabla.convertRowIndexToModel(row),0));int i=gestor.buscarEstudiante(key);Estudiante nuevo=formularioEstudiante(gestor.getEstudiante(i));if(nuevo!=null)try{gestor.actualizarEstudiante(key,nuevo);autenticacion.actualizarMatricula(key,nuevo.getMatricula());guardar();actualizar.run();}catch(Exception ex){error(ex);}});
        eliminar.addActionListener(e->{int row=tabla.getSelectedRow();if(row<0){avisoSeleccion();return;}String key=String.valueOf(m.getValueAt(tabla.convertRowIndexToModel(row),0));if(confirmar("¿Eliminar al estudiante "+key+"? También se borrarán sus calificaciones.")){try{gestor.eliminarEstudiante(key);autenticacion.desvincularMatricula(key);guardar();actualizar.run();}catch(Exception ex){error(ex);}}});
        buscar.addActionListener(e->{String q=JOptionPane.showInputDialog(this,"Buscar por matrícula, nombre, correo, carrera, cuatrimestre o grupo:");if(q==null)return;m.setRowCount(0);for(Estudiante e2:gestor.buscarEstudiantes(q))m.addRow(filaEstudiante(e2));});
        todos.addActionListener(e->actualizar.run());acceso.addActionListener(e->{int row=tabla.getSelectedRow();if(row<0){avisoSeleccion();return;}String key=String.valueOf(m.getValueAt(tabla.convertRowIndexToModel(row),0));asignarAcceso(key);actualizar.run();});
        barra(p,"Directorio de estudiantes","Registra nuevos expedientes o selecciona una fila para editar, eliminar o asignar acceso.",agregar,editar,eliminar,buscar,todos,acceso);actualizar.run();return p;
    }
    private Object[] filaEstudiante(Estudiante e){String u=autenticacion.usuarioAlumno(e.getMatricula());return new Object[]{e.getMatricula(),e.getNombre(),e.getApellidos(),e.getCorreo(),e.getTelefono(),e.getCarrera(),e.getGrado(),e.getCuatrimestre(),e.getGrupo(),u==null?"Sin acceso":u};}

    private Estudiante formularioEstudiante(Estudiante actual){
        JTextField matricula=new JTextField(actual==null?"":actual.getMatricula(),22);
        JTextField nombre=new JTextField(actual==null?"":actual.getNombre(),22);
        JTextField apellidos=new JTextField(actual==null?"":actual.getApellidos(),22);
        JTextField correo=new JTextField(actual==null?"":actual.getCorreo(),22);
        JTextField telefono=new JTextField(actual==null?"":actual.getTelefono(),22);
        JComboBox<String> carrera=new JComboBox<>(CatalogoUTEZ.CARRERAS);carrera.setEditable(true);
        JComboBox<String> nivel=new JComboBox<>(CatalogoUTEZ.NIVELES);nivel.setEditable(true);
        JComboBox<String> cuatrimestre=new JComboBox<>(CatalogoUTEZ.CUATRIMESTRES);
        JTextField grupo=new JTextField(actual==null?"":actual.getGrupo(),22);
        if(actual!=null){carrera.setSelectedItem(actual.getCarrera());nivel.setSelectedItem(actual.getGrado());cuatrimestre.setSelectedItem(actual.getCuatrimestre());}

        JPanel academicos=new JPanel(new GridLayout(0,2,14,12));academicos.setOpaque(false);
        academicos.add(campoFormulario("MATRÍCULA",matricula,"Identificador único del estudiante."));
        academicos.add(campoFormulario("CARRERA",carrera,"Programa académico al que pertenece."));
        academicos.add(campoFormulario("NIVEL ACADÉMICO",nivel,"TSU, Ingeniería o Licenciatura."));
        academicos.add(campoFormulario("CUATRIMESTRE",cuatrimestre,"Selecciona del 1 al 12."));
        academicos.add(campoFormulario("GRUPO",grupo,"Ejemplo: 1°A-DS."));

        JPanel personales=new JPanel(new GridLayout(0,2,14,12));personales.setOpaque(false);
        personales.add(campoFormulario("NOMBRE(S)",nombre,"Solo letras, espacios, apóstrofes o guiones."));
        personales.add(campoFormulario("APELLIDOS",apellidos,"Escribe ambos apellidos si corresponde."));
        personales.add(campoFormulario("CORREO ELECTRÓNICO",correo,"Ejemplo: alumno@correo.com."));
        personales.add(campoFormulario("TELÉFONO",telefono,"De 10 a 15 dígitos."));

        JPanel contenido=new JPanel();contenido.setBackground(BG);contenido.setBorder(new EmptyBorder(14,14,14,14));contenido.setLayout(new BoxLayout(contenido,BoxLayout.Y_AXIS));
        contenido.add(seccionFormulario("01 · INFORMACIÓN ACADÉMICA","Datos de inscripción y ubicación del grupo",academicos));
        contenido.add(Box.createVerticalStrut(12));
        contenido.add(seccionFormulario("02 · DATOS PERSONALES","Información de contacto del estudiante",personales));
        JScrollPane scroll=new JScrollPane(contenido);scroll.setPreferredSize(new Dimension(720,470));scroll.setBorder(BorderFactory.createLineBorder(new Color(222,230,237)));
        int r=JOptionPane.showOptionDialog(this,scroll,actual==null?"Registro de estudiante":"Editar expediente del estudiante",
                JOptionPane.DEFAULT_OPTION,JOptionPane.PLAIN_MESSAGE,null,
                new Object[]{actual==null?"Guardar estudiante":"Guardar cambios","Cancelar"},"Guardar estudiante");
        if(r!=0)return null;
        String car=String.valueOf(carrera.getEditor().getItem()).trim();
        String niv=String.valueOf(nivel.getEditor().getItem()).trim();
        String cua=String.valueOf(cuatrimestre.getSelectedItem());
        String msg=Validador.validarEstudiante(matricula.getText(),nombre.getText(),apellidos.getText(),correo.getText(),telefono.getText(),car,niv,cua,grupo.getText());
        if(msg!=null){JOptionPane.showMessageDialog(this,msg,"Revisa los datos del estudiante",JOptionPane.WARNING_MESSAGE);return formularioEstudiante(actual);}
        return new Estudiante(matricula.getText().trim(),nombre.getText().trim(),apellidos.getText().trim(),correo.getText().trim(),telefono.getText().trim(),car,niv,cua,grupo.getText().trim());
    }

    private JPanel campoFormulario(String titulo,JComponent entrada,String ayuda){
        JPanel campo=new JPanel(new BorderLayout(0,5));campo.setOpaque(false);
        JLabel etiqueta=label(titulo,new Font("SansSerif",Font.BOLD,10),MUTED);campo.add(etiqueta,BorderLayout.NORTH);
        entrada.setFont(new Font("SansSerif",Font.PLAIN,13));entrada.setPreferredSize(new Dimension(250,40));
        if(entrada instanceof JTextField tf){tf.setBackground(WHITE);tf.setForeground(TEXT);tf.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(207,218,228)),new EmptyBorder(8,10,8,10)));}
        campo.add(entrada,BorderLayout.CENTER);
        JLabel nota=label(ayuda,new Font("SansSerif",Font.PLAIN,10),MUTED);campo.add(nota,BorderLayout.SOUTH);return campo;
    }

    private JPanel seccionFormulario(String titulo,String subtitulo,JPanel campos){
        JPanel seccion=new JPanel(new BorderLayout(0,10));seccion.setBackground(WHITE);seccion.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(222,230,237)),new EmptyBorder(14,16,14,16)));
        JPanel encabezado=new JPanel();encabezado.setOpaque(false);encabezado.setLayout(new BoxLayout(encabezado,BoxLayout.Y_AXIS));
        encabezado.add(label(titulo,new Font("SansSerif",Font.BOLD,13),BLUE));encabezado.add(Box.createVerticalStrut(3));encabezado.add(label(subtitulo,new Font("SansSerif",Font.PLAIN,11),MUTED));
        seccion.add(encabezado,BorderLayout.NORTH);seccion.add(campos,BorderLayout.CENTER);return seccion;
    }

    private void asignarAcceso(String matricula){
        String existente=autenticacion.usuarioAlumno(matricula);String sugerido=existente!=null?existente:(autenticacion.cuentaPorUsuario("alumno1")!=null&&autenticacion.cuentaPorUsuario("alumno1").matricula().isBlank()?"alumno1":"alumno_"+matricula.toLowerCase(Locale.ROOT));
        JTextField user=new JTextField(sugerido,18);JPasswordField pass=new JPasswordField(18);
        JPanel p=new JPanel(new GridLayout(0,1,0,5));p.add(new JLabel("Matrícula: "+matricula));p.add(new JLabel("Usuario del alumno"));p.add(user);p.add(new JLabel(existente==null?"Contraseña inicial (mínimo 8 caracteres)":"Nueva contraseña (déjala vacía para conservarla)"));p.add(pass);
        int r=JOptionPane.showOptionDialog(this,p,"Asignar acceso al alumno",JOptionPane.DEFAULT_OPTION,JOptionPane.PLAIN_MESSAGE,null,new Object[]{"Crear acceso","Cancelar"},"Crear acceso");if(r!=0)return;
        try{Autenticacion.Cuenta cuenta=autenticacion.cuentaPorUsuario(user.getText());if(cuenta!=null&&!cuenta.matricula().isBlank()&&!cuenta.matricula().equalsIgnoreCase(matricula))throw new IllegalArgumentException("Ese usuario ya está vinculado a otra matrícula.");char[] clave=pass.getPassword();try{autenticacion.asignarAccesoAlumno(user.getText(),clave,matricula);}finally{java.util.Arrays.fill(clave, '\0');}JOptionPane.showMessageDialog(this,"Acceso asignado correctamente.\nEl alumno deberá entrar con el perfil ALUMNO.","Acceso creado",JOptionPane.INFORMATION_MESSAGE);}catch(Exception ex){error(ex);}
    }

    private JPanel crearPanelMaterias(){
        DefaultTableModel m=modelo("MATERIA","UNIDAD","PROMEDIO REGISTRADO");JTable tabla=tabla(m);JPanel p=panelTabla(tabla);
        Runnable actualizar=()->{m.setRowCount(0);for(Materia x:gestor.getMaterias())m.addRow(new Object[]{x.getNombre(),x.getUnidad(),String.format(Locale.ROOT,"%.2f",gestor.promedioMateria(x.getNombre()))});};
        JButton agregar=boton("+ Nueva materia",TEAL),editar=botonSecundario("Editar seleccionada"),eliminar=botonPeligro("Eliminar seleccionada"),buscar=botonSecundario("Buscar materia"),todos=botonSecundario("Mostrar catálogo");
        agregar.addActionListener(e->{Materia x=formularioMateria(null);if(x!=null)try{gestor.registrarMateria(x);guardar();actualizar.run();}catch(Exception ex){error(ex);}});
        editar.addActionListener(e->{int row=tabla.getSelectedRow();if(row<0){avisoSeleccion();return;}row=tabla.convertRowIndexToModel(row);String old=String.valueOf(m.getValueAt(row,0));int u=Integer.parseInt(String.valueOf(m.getValueAt(row,1)));Materia x=formularioMateria(gestor.getMateria(gestor.buscarMateria(old,u)));if(x!=null)try{gestor.actualizarMateria(old,u,x);guardar();actualizar.run();}catch(Exception ex){error(ex);}});
        eliminar.addActionListener(e->{int row=tabla.getSelectedRow();if(row<0){avisoSeleccion();return;}row=tabla.convertRowIndexToModel(row);String n=String.valueOf(m.getValueAt(row,0));int u=Integer.parseInt(String.valueOf(m.getValueAt(row,1)));int i=gestor.buscarMateria(n,u);if(confirmar("¿Eliminar "+n+" de la unidad "+u+"? También se eliminarán sus calificaciones.")){gestor.eliminarMateria(i);try{guardar();actualizar.run();}catch(Exception ex){error(ex);}}});
        buscar.addActionListener(e->{String q=JOptionPane.showInputDialog(this,"Buscar materia o unidad:");if(q==null)return;m.setRowCount(0);for(Materia x:gestor.buscarMaterias(q))m.addRow(new Object[]{x.getNombre(),x.getUnidad(),String.format(Locale.ROOT,"%.2f",gestor.promedioMateria(x.getNombre()))});});todos.addActionListener(e->actualizar.run());
        barra(p,"Catálogo de materias","Administra las asignaturas y la unidad de evaluación a la que pertenecen.",agregar,editar,eliminar,buscar,todos);actualizar.run();return p;
    }
    private Materia formularioMateria(Materia actual){
        JTextField n=new JTextField(actual==null?"":actual.getNombre(),24);JComboBox<String>u=new JComboBox<>(new String[]{"1","2","3","4"});if(actual!=null)u.setSelectedItem(String.valueOf(actual.getUnidad()));
        JPanel campos=new JPanel(new GridLayout(0,2,14,12));campos.setOpaque(false);
        campos.add(campoFormulario("NOMBRE DE LA MATERIA",n,"Nombre oficial o descriptivo de la asignatura."));
        campos.add(campoFormulario("UNIDAD DE EVALUACIÓN",u,"Unidad de evaluación 1, 2, 3 o 4."));
        JPanel contenido=seccionFormulario("CATÁLOGO ACADÉMICO","Registro de asignatura y unidad",campos);contenido.setBorder(new EmptyBorder(14,14,14,14));
        int r=JOptionPane.showOptionDialog(this,contenido,actual==null?"Registrar materia":"Editar materia",
                JOptionPane.DEFAULT_OPTION,JOptionPane.PLAIN_MESSAGE,null,
                new Object[]{actual==null?"Guardar materia":"Guardar cambios","Cancelar"},"Guardar materia");
        if(r!=0)return null;int unidad=Integer.parseInt((String)u.getSelectedItem());String error=Validador.validarMateria(n.getText(),unidad);
        if(error!=null){JOptionPane.showMessageDialog(this,error,"Revisa los datos",JOptionPane.WARNING_MESSAGE);return formularioMateria(actual);}return new Materia(n.getText().trim(),unidad);
    }

    private JPanel crearPanelCalificaciones(){
        DefaultTableModel m=modelo("MATRÍCULA","ESTUDIANTE","MATERIA","UNIDAD","CALIFICACIÓN","PROMEDIO DE MATERIA");JTable tabla=tabla(m);JPanel p=panelTabla(tabla);
        Runnable actualizar=()->{m.setRowCount(0);for(Calificacion c:gestor.getCalificaciones())m.addRow(filaCalificacion(c));};
        JButton agregar=boton("+ Nueva calificación",TEAL),editar=botonSecundario("Editar seleccionada"),eliminar=botonPeligro("Eliminar seleccionada"),buscar=botonSecundario("Buscar calificación"),todos=botonSecundario("Mostrar todas");
        agregar.addActionListener(e->{Calificacion c=formularioCalificacion(null);if(c!=null)try{gestor.registrarCalificacion(c);guardar();actualizar.run();}catch(Exception ex){error(ex);}});
        editar.addActionListener(e->{int row=tabla.getSelectedRow();if(row<0){avisoSeleccion();return;}row=tabla.convertRowIndexToModel(row);Calificacion old=gestor.getCalificacion(gestor.buscarCalificacion(String.valueOf(m.getValueAt(row,0)),String.valueOf(m.getValueAt(row,2)),Integer.parseInt(String.valueOf(m.getValueAt(row,3)))));Calificacion c=formularioCalificacion(old);if(c!=null)try{gestor.actualizarCalificacion(old.getClave(),c);guardar();actualizar.run();}catch(Exception ex){error(ex);}});
        eliminar.addActionListener(e->{int row=tabla.getSelectedRow();if(row<0){avisoSeleccion();return;}row=tabla.convertRowIndexToModel(row);int i=gestor.buscarCalificacion(String.valueOf(m.getValueAt(row,0)),String.valueOf(m.getValueAt(row,2)),Integer.parseInt(String.valueOf(m.getValueAt(row,3))));if(confirmar("¿Eliminar la calificación seleccionada?")){gestor.eliminarCalificacion(i);try{guardar();actualizar.run();}catch(Exception ex){error(ex);}}});
        buscar.addActionListener(e->{String q=JOptionPane.showInputDialog(this,"Buscar por matrícula, alumno, materia o unidad:");if(q==null)return;m.setRowCount(0);for(Calificacion c:gestor.buscarCalificaciones(q))m.addRow(filaCalificacion(c));});todos.addActionListener(e->actualizar.run());
        barra(p,"Registro de calificaciones","Captura notas de 0 a 10, corrige registros y consulta promedios por estudiante y materia.",agregar,editar,eliminar,buscar,todos);actualizar.run();return p;
    }
    private Object[] filaCalificacion(Calificacion c){return new Object[]{c.getMatricula(),gestor.nombreEstudiante(c.getMatricula()),c.getMateria(),c.getUnidad(),String.format(Locale.ROOT,"%.2f",c.getCalificacion()),String.format(Locale.ROOT,"%.2f",gestor.promedioEstudianteMateria(c.getMatricula(),c.getMateria()))};}
    private Calificacion formularioCalificacion(Calificacion actual){return formularioCalificacion(actual,null);}

    private Calificacion formularioCalificacion(Calificacion actual, Set<String> materiasPermitidas){
        java.util.List<String> estudiantes=new java.util.ArrayList<>();
        DocenteUTEZ.Perfil perfilCaptura=cuentaActiva!=null&&cuentaActiva.rol()==Autenticacion.Rol.DOCENTE?DocenteUTEZ.buscar(cuentaActiva.usuario()):null;
        String grupoCaptura=perfilCaptura==null?null:perfilCaptura.grupo();
        for(Estudiante e:gestor.getEstudiantes())if(grupoCaptura==null||e.getGrupo().equalsIgnoreCase(grupoCaptura))estudiantes.add(e.getMatricula()+" — "+e.getNombreCompleto());
        JComboBox<String> matricula=new JComboBox<>(estudiantes.toArray(String[]::new));
        if(actual!=null)for(int i=0;i<matricula.getItemCount();i++)if(matricula.getItemAt(i).startsWith(actual.getMatricula()+" — "))matricula.setSelectedIndex(i);
        JComboBox<String> unidad=new JComboBox<>(new String[]{"1","2","3","4"});
        if(actual!=null)unidad.setSelectedItem(String.valueOf(actual.getUnidad()));
        JComboBox<String> materia=new JComboBox<>();materia.setEditable(materiasPermitidas==null);
        Runnable cargarMaterias=()->{
            Object seleccionado=materia.getEditor().getItem();String conservar=seleccionado==null?"":seleccionado.toString();
            materia.removeAllItems();int u=Integer.parseInt(String.valueOf(unidad.getSelectedItem()));
            java.util.Set<String> unicas=new java.util.LinkedHashSet<>();
            for(Materia m:gestor.getMaterias())if(m.getUnidad()==u&&(materiasPermitidas==null||materiasPermitidas.contains(m.getNombre())))unicas.add(m.getNombre());
            for(String nombre:unicas)materia.addItem(nombre);
            if(actual!=null&&u==actual.getUnidad())materia.setSelectedItem(actual.getMateria());
            else if(!conservar.isBlank())materia.setSelectedItem(conservar);
        };
        unidad.addActionListener(e->cargarMaterias.run());cargarMaterias.run();
        JTextField nota=new JTextField(actual==null?"":String.valueOf(actual.getCalificacion()),18);
        JPanel academicos=new JPanel(new GridLayout(0,2,14,12));academicos.setOpaque(false);
        academicos.add(campoFormulario("ESTUDIANTE / MATRÍCULA",matricula,"Selecciona el expediente al que pertenece la nota."));
        academicos.add(campoFormulario("UNIDAD",unidad,"Unidad de evaluación 1 a 4."));
        academicos.add(campoFormulario("MATERIA",materia,"Solo se sugieren materias registradas en esa unidad."));
        academicos.add(campoFormulario("CALIFICACIÓN",nota,"Valor numérico permitido: 0.00 a 10.00."));
        JPanel contenido=seccionFormulario("CAPTURA DE RESULTADO","La nota se asocia a un estudiante, una asignatura y una unidad",academicos);contenido.setBorder(new EmptyBorder(14,14,14,14));
        int r=JOptionPane.showOptionDialog(this,contenido,actual==null?"Registrar calificación":"Editar calificación",
                JOptionPane.DEFAULT_OPTION,JOptionPane.PLAIN_MESSAGE,null,
                new Object[]{actual==null?"Guardar calificación":"Guardar cambios","Cancelar"},"Guardar calificación");
        if(r!=0)return null;
        try{
            String seleccionado=String.valueOf(matricula.getSelectedItem());if(seleccionado.equals("null")||seleccionado.isBlank())throw new IllegalArgumentException("Primero registra al menos un estudiante.");
            String mat=seleccionado.split(" — ",2)[0];int u=Integer.parseInt(String.valueOf(unidad.getSelectedItem()));
            String nom=String.valueOf(materia.getEditor().getItem()).trim();double n=Double.parseDouble(nota.getText().trim().replace(',','.'));
            String er=Validador.validarCalificacion(n);if(er!=null)throw new IllegalArgumentException(er);
            if(nom.isBlank())throw new IllegalArgumentException("Selecciona una materia registrada en la unidad.");
            if(materiasPermitidas!=null&&!materiasPermitidas.contains(nom))throw new IllegalArgumentException("Solo puedes capturar calificaciones de tus asignaturas asignadas.");
            return new Calificacion(mat,u,nom,n);
        }catch(NumberFormatException ex){JOptionPane.showMessageDialog(this,"La calificación debe ser numérica.","Dato incorrecto",JOptionPane.WARNING_MESSAGE);return formularioCalificacion(actual,materiasPermitidas);}
        catch(IllegalArgumentException ex){JOptionPane.showMessageDialog(this,ex.getMessage(),"Dato incorrecto",JOptionPane.WARNING_MESSAGE);return formularioCalificacion(actual,materiasPermitidas);}
    }

    private void mostrarPanelAlumno(){getRootPane().setDefaultButton(null);mostrarVista("alumno",crearPanelAlumno());}
    private JPanel crearPanelAlumno(){
        JPanel base=new JPanel(new BorderLayout());base.setBackground(BG);base.add(crearEncabezadoPanel("Portal del alumno","Consulta de información personal y resultados académicos",false),BorderLayout.NORTH);
        JPanel centro=new JPanel(new BorderLayout(0,15));centro.setBackground(BG);centro.setBorder(new EmptyBorder(24,28,24,28));
        String matricula=cuentaActiva.matricula();int i=gestor.buscarEstudiante(matricula);
        if(matricula.isBlank()||i<0){JPanel vacio=new JPanel(new GridLayout(0,1,0,10));vacio.setBackground(WHITE);vacio.setBorder(new EmptyBorder(35,40,35,40));JLabel msg=label("Tu cuenta todavía no está vinculada a un estudiante.",new Font("SansSerif",Font.BOLD,19),TEXT);JLabel detalle=label("Solicita al tutor que registre tus datos y asigne tu acceso a tu matrícula. No podrás consultar información de otros estudiantes.",new Font("SansSerif",Font.PLAIN,14),MUTED);vacio.add(msg);vacio.add(detalle);centro.add(vacio,BorderLayout.CENTER);}
        else{
            Estudiante es=gestor.getEstudiante(i);JPanel datos=new JPanel(new GridLayout(0,2,15,10));datos.setBackground(WHITE);datos.setBorder(new EmptyBorder(18,22,18,22));dato(datos,"MATRÍCULA",es.getMatricula());dato(datos,"NOMBRE",es.getNombreCompleto());dato(datos,"CORREO",es.getCorreo());dato(datos,"TELÉFONO",es.getTelefono());dato(datos,"CARRERA",es.getCarrera());dato(datos,"NIVEL",es.getGrado());dato(datos,"CUATRIMESTRE",es.getCuatrimestre());dato(datos,"GRUPO",es.getGrupo());
            DefaultTableModel m=modelo("MATERIA","UNIDAD","CALIFICACIÓN","PROMEDIO DE MATERIA");JTable tabla=tabla(m);for(Calificacion c:gestor.getCalificaciones())if(c.getMatricula().equalsIgnoreCase(matricula))m.addRow(new Object[]{c.getMateria(),c.getUnidad(),String.format(Locale.ROOT,"%.2f",c.getCalificacion()),String.format(Locale.ROOT,"%.2f",gestor.promedioEstudianteMateria(matricula,c.getMateria()))});
            JPanel promedio=estadistica("Promedio general",String.format(Locale.ROOT,"%.2f",gestor.promedioEstudiante(matricula)),TEAL);
            JPanel centroDatos=new JPanel(new BorderLayout(0,12));centroDatos.setOpaque(false);centroDatos.add(datos,BorderLayout.NORTH);centroDatos.add(new JScrollPane(tabla),BorderLayout.CENTER);centroDatos.add(promedio,BorderLayout.SOUTH);centro.add(centroDatos,BorderLayout.CENTER);
        }
        base.add(centro,BorderLayout.CENTER);return base;
    }
    private void dato(JPanel p,String key,String val){JPanel c=new JPanel(new GridLayout(0,1,0,3));c.setOpaque(false);c.add(label(key,new Font("SansSerif",Font.BOLD,10),MUTED));c.add(label(val,new Font("SansSerif",Font.PLAIN,14),TEXT));p.add(c);}

    private void cambiarPassword(){
        JPasswordField actual=new JPasswordField(18),nueva=new JPasswordField(18),confirmar=new JPasswordField(18);
        JPanel p=new JPanel(new GridLayout(0,1,0,5));p.add(new JLabel("Contraseña actual"));p.add(actual);p.add(new JLabel("Nueva contraseña (mínimo 8 caracteres)"));p.add(nueva);p.add(new JLabel("Confirmar nueva contraseña"));p.add(confirmar);
        int r=JOptionPane.showConfirmDialog(this,p,"Cambiar contraseña",JOptionPane.OK_CANCEL_OPTION,JOptionPane.PLAIN_MESSAGE);
        if(r!=JOptionPane.OK_OPTION)return;char[] a=actual.getPassword(),n=nueva.getPassword(),c=confirmar.getPassword();
        try{if(!java.util.Arrays.equals(n,c))throw new IllegalArgumentException("La confirmación no coincide.");autenticacion.cambiarPassword(cuentaActiva.usuario(),a,n);JOptionPane.showMessageDialog(this,"La contraseña se actualizó correctamente.","Contraseña actualizada",JOptionPane.INFORMATION_MESSAGE);}catch(Exception ex){error(ex);}finally{java.util.Arrays.fill(a,'\0');java.util.Arrays.fill(n,'\0');java.util.Arrays.fill(c,'\0');}
    }
    private void cerrarSesion(){cuentaActiva=null;rolSeleccionado=null;getRootPane().setDefaultButton(null);mostrarVista("perfil",crearSelectorPerfil());}
    private void guardar() throws IOException {repositorio.guardarTodo(gestor);}
    private void error(Exception ex){JOptionPane.showMessageDialog(this,ex.getMessage()==null?"Ocurrió un error.":ex.getMessage(),"No se pudo completar la operación",JOptionPane.ERROR_MESSAGE);}
    private boolean confirmar(String msg){return JOptionPane.showConfirmDialog(this,msg,"Confirmar acción",JOptionPane.YES_NO_OPTION,JOptionPane.WARNING_MESSAGE)==JOptionPane.YES_OPTION;}
    private void avisoSeleccion(){JOptionPane.showMessageDialog(this,"Selecciona primero un registro de la tabla.","Falta seleccionar",JOptionPane.INFORMATION_MESSAGE);}

    private JPanel panelTabla(JTable tabla){
        JPanel p=new JPanel(new BorderLayout(0,12));
        p.setBackground(BG);
        p.setBorder(new EmptyBorder(18,20,18,20));
        JScrollPane scroll=new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(220,228,236)));
        scroll.getViewport().setBackground(WHITE);
        p.add(scroll,BorderLayout.CENTER);
        return p;
    }
    private void barra(JPanel p,String titulo,String detalle,JButton... botones){
        JPanel contenedor=new JPanel(new BorderLayout(0,10));
        contenedor.setOpaque(false);
        JPanel textos=new JPanel();
        textos.setOpaque(false);
        textos.setLayout(new BoxLayout(textos,BoxLayout.Y_AXIS));
        textos.add(label(titulo,new Font("SansSerif",Font.BOLD,18),TEXT));
        textos.add(Box.createVerticalStrut(4));
        textos.add(label(detalle,new Font("SansSerif",Font.PLAIN,12),MUTED));
        JPanel fila=new JPanel(new FlowLayout(FlowLayout.LEFT,7,0));
        fila.setOpaque(false);
        for(JButton x:botones){
            if(x.getToolTipText()==null)x.setToolTipText(descripcionBoton(x.getText()));
            x.setMargin(new Insets(8,11,8,11));
            fila.add(x);
        }
        JLabel ayuda=label("Selecciona una fila antes de editar o eliminar. Los botones muestran su función al dejar el cursor encima.",new Font("SansSerif",Font.PLAIN,11),MUTED);
        JPanel acciones=new JPanel(new BorderLayout(0,5));
        acciones.setOpaque(false);
        acciones.add(fila,BorderLayout.NORTH);
        acciones.add(ayuda,BorderLayout.SOUTH);
        contenedor.add(textos,BorderLayout.NORTH);
        contenedor.add(acciones,BorderLayout.CENTER);
        contenedor.setBorder(new EmptyBorder(0,0,12,0));
        p.add(contenedor,BorderLayout.NORTH);
    }
    private String descripcionBoton(String texto){
        String t=texto.toLowerCase(Locale.ROOT);
        if(t.contains("nuevo estudiante"))return "Abrir el formulario para registrar un estudiante.";
        if(t.contains("nueva materia"))return "Registrar una materia y asignarla a una unidad.";
        if(t.contains("calificación")&& (t.contains("nueva")||t.contains("capturar")))return "Capturar la nota de un estudiante en una materia y unidad.";
        if(t.contains("editar"))return "Modificar los datos del registro seleccionado en la tabla.";
        if(t.contains("eliminar"))return "Eliminar el registro seleccionado después de confirmar.";
        if(t.contains("buscar"))return "Filtrar registros por los datos que escribas.";
        if(t.contains("mostrar"))return "Quitar el filtro y volver a mostrar todos los registros.";
        if(t.contains("acceso"))return "Crear o actualizar el usuario de acceso del estudiante seleccionado.";
        return texto;
    }
    private DefaultTableModel modelo(String...cols){return new DefaultTableModel(cols,0){@Override public boolean isCellEditable(int r,int c){return false;}};}
    private JTable tabla(DefaultTableModel m){
        JTable t=new JTable(m){
            @Override protected void paintComponent(Graphics g){
                super.paintComponent(g);
                if(getRowCount()==0){
                    String primera=String.valueOf(getModel().getColumnName(0)).toUpperCase(Locale.ROOT);
                    String mensaje;
                    if(primera.contains("MATRÍCULA"))mensaje="Todavía no hay estudiantes registrados. Pulsa «+ Nuevo estudiante» para comenzar.";
                    else if(primera.contains("MATERIA"))mensaje="Todavía no hay materias en esta vista. Usa el botón de registro para agregar una.";
                    else if(primera.contains("DOCENTE"))mensaje="No hay docentes para mostrar en esta vista.";
                    else mensaje="No hay registros para mostrar.";
                    Graphics2D g2=(Graphics2D)g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setFont(new Font("SansSerif",Font.PLAIN,13));
                    g2.setColor(MUTED);
                    FontMetrics fm=g2.getFontMetrics();
                    int x=Math.max(14,(getWidth()-fm.stringWidth(mensaje))/2);
                    int y=Math.max(70,getHeight()/2);
                    g2.drawString(mensaje,x,y);
                    g2.dispose();
                }
            }
        };
        t.setFont(new Font("SansSerif",Font.PLAIN,13));
        t.setRowHeight(34);
        t.setIntercellSpacing(new Dimension(0,1));
        t.setShowVerticalLines(false);
        t.setShowHorizontalLines(true);
        t.setForeground(TEXT);
        t.setBackground(WHITE);
        t.setSelectionBackground(new Color(222,238,248));
        t.setSelectionForeground(TEXT);
        t.setGridColor(new Color(235,239,243));
        t.setAutoCreateRowSorter(true);
        t.setFillsViewportHeight(true);
        t.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        t.getTableHeader().setFont(new Font("SansSerif",Font.BOLD,11));
        t.getTableHeader().setBackground(new Color(235,241,246));
        t.getTableHeader().setForeground(NAVY);
        t.getTableHeader().setPreferredSize(new Dimension(100,38));
        t.getTableHeader().setBorder(BorderFactory.createMatteBorder(0,0,1,0,new Color(214,223,231)));
        javax.swing.table.DefaultTableCellRenderer renderer=new javax.swing.table.DefaultTableCellRenderer(){
            @Override public Component getTableCellRendererComponent(JTable table,Object value,boolean selected,boolean focus,int row,int column){
                Component c=super.getTableCellRendererComponent(table,value,selected,focus,row,column);
                if(!selected)c.setBackground(row%2==0?WHITE:new Color(248,250,252));
                setBorder(new EmptyBorder(0,10,0,10));
                return c;
            }
        };
        for(int i=0;i<t.getColumnModel().getColumnCount();i++){
            javax.swing.table.TableColumn col=t.getColumnModel().getColumn(i);
            col.setCellRenderer(renderer);
            String encabezado=String.valueOf(m.getColumnName(i));
            int ancho=Math.max(105,Math.min(245,encabezado.length()*9+34));
            col.setPreferredWidth(ancho);
        }
        return t;
    }
    private JTextField[] campos(String[] valores){JTextField[]f=new JTextField[valores.length];for(int i=0;i<f.length;i++)f[i]=new JTextField(valores[i],21);return f;}
    private JPanel crearFormulario(String[]labels,JTextField[]campos){JPanel p=new JPanel(new GridLayout(labels.length,2,10,8));p.setBorder(new EmptyBorder(8,8,8,8));for(int i=0;i<labels.length;i++){p.add(new JLabel(labels[i]));p.add(campos[i]);}return p;}
    private static JLabel label(String texto,Font fuente,Color color){JLabel l=new JLabel(texto);l.setFont(fuente);l.setForeground(color);return l;}
    private JButton boton(String texto,Color color){
        JButton b=new JButton(texto);b.setFont(new Font("SansSerif",Font.BOLD,12));b.setForeground(WHITE);b.setBackground(color);
        b.setFocusPainted(false);b.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(color.darker()),new EmptyBorder(9,14,9,14)));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));b.setOpaque(true);return b;
    }
    private JButton botonSecundario(String texto){
        JButton b=new JButton(texto);b.setFont(new Font("SansSerif",Font.BOLD,12));b.setForeground(TEXT);b.setBackground(WHITE);b.setFocusPainted(false);
        b.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(211,221,230)),new EmptyBorder(8,12,8,12)));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));b.setOpaque(true);return b;
    }
    private JButton botonPeligro(String texto){return boton(texto,new Color(168,73,79));}
}
