package mx.sistemaescolarpro;

import mx.sistemaescolarpro.datos.*;
import mx.sistemaescolarpro.modelo.GestorEscolar;
import mx.sistemaescolarpro.modelo.Materia;
import mx.sistemaescolarpro.seguridad.Autenticacion;
import mx.sistemaescolarpro.ui.SistemaEscolarPro;
import javax.swing.*;
import java.nio.file.Path;

public final class Main {
    private Main() { }
    public static void main(String[] args) {
        try {
            // Nimbus ofrece controles consistentes entre Windows, Linux y macOS.
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
            UIManager.put("control", new java.awt.Color(245, 248, 251));
            UIManager.put("nimbusBase", new java.awt.Color(27, 51, 75));
            UIManager.put("nimbusBlueGrey", new java.awt.Color(218, 229, 238));
            UIManager.put("text", new java.awt.Color(38, 54, 70));
            UIManager.put("defaultFont", new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 13));
            UIManager.put("TabbedPane.font", new java.awt.Font("SansSerif", java.awt.Font.BOLD, 13));
            UIManager.put("Button.font", new java.awt.Font("SansSerif", java.awt.Font.BOLD, 12));
            Path carpeta=RutasDatos.carpeta();
            RepositorioCSV repo=new RepositorioCSV(carpeta);
            GestorEscolar gestor=new GestorEscolar();
            int omitidos=repo.cargar(gestor);
            // Agrega las asignaturas del horario que falten, sin duplicar ni borrar
            // materias que el usuario ya haya registrado. Los promedios salen de las notas.
            boolean catalogoActualizado=false;
            String[] materias={"Tutoría","Física","Fundamentos de programación","Fundamentos de redes",
                    "Comunicación y habilidades digitales","Desarrollo humano y valores","Fundamentos matemáticos","Inglés I"};
            for(String materia:materias)for(int unidad=1;unidad<=4;unidad++){
                if(gestor.buscarMateria(materia,unidad)<0){gestor.registrarMateria(new Materia(materia,unidad));catalogoActualizado=true;}
            }
            if(catalogoActualizado)repo.guardarTodo(gestor);
            Autenticacion auth=new Autenticacion(carpeta);
            SwingUtilities.invokeLater(()->{
                SistemaEscolarPro app=new SistemaEscolarPro(gestor,repo,auth);
                app.setVisible(true);
                if(omitidos>0)JOptionPane.showMessageDialog(app,"Se omitieron "+omitidos+" registros dañados o incompatibles. Los demás datos se cargaron correctamente.","Aviso de lectura",JOptionPane.WARNING_MESSAGE);
            });
        } catch(Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(null,"No se pudo iniciar Sistema Escolar Pro.\n"+ex.getMessage(),"Error de inicio",JOptionPane.ERROR_MESSAGE);
        }
    }
}
