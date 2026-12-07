package proyecto.modelo.DatosUser;

import java.io.Serializable;
import java.util.ArrayList;

public class Estadisticas implements Serializable {
    private static final long serialVersionUID = 1L;
    public int intentos, victorias, puntos;
    public long tiempo;
    public final ArrayList<String> historial = new ArrayList<>();

    public void registrar(int n, boolean v, int p, long s) {
        intentos++;
        if (v)
            victorias++;
        puntos += p;
        tiempo += s;
        historial.add("#" + n + " | " + (v ? "Completo" : "--") + " | " + p + " pts | " + s + " s");
    }
}
