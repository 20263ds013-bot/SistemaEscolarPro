package mx.sistemaescolarpro.datos;

import java.nio.file.Path;
import java.nio.file.Paths;

public final class RutasDatos {
    private RutasDatos() { }
    public static Path carpeta() {
        String os = System.getProperty("os.name", "").toLowerCase();
        String home = System.getProperty("user.home");
        if (os.contains("win")) {
            String app = System.getenv("APPDATA");
            return Paths.get(app == null || app.trim().isEmpty() ? home : app, "SistemaEscolarPro");
        }
        if (os.contains("mac")) return Paths.get(home, "Library", "Application Support", "SistemaEscolarPro");
        String data = System.getenv("XDG_DATA_HOME");
        return Paths.get(data == null || data.trim().isEmpty() ? home + "/.local/share" : data, "SistemaEscolarPro");
    }
}
