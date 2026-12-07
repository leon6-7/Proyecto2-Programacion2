package proyecto.modelo.DatosUser;

import java.io.Serializable;
import java.util.Calendar;

public class Partida implements Serializable {
    private static final long serialVersionUID = 1L;
    private final int espacio;
    private final Calendar fecha = Calendar.getInstance();
    private int nivel = 1, vidas = 3;
    private long tiempo;
    private final int[] puntajes = new int[5], estrellas = new int[5];
    private final boolean[] completados = new boolean[5];

    public Partida(int espacio) {
        if (espacio < 1 || espacio > 3)
            throw new IllegalArgumentException();
        this.espacio = espacio;
    }

    public int getEspacio() {
        return espacio;
    }

    public Calendar getFecha() {
        return (Calendar) fecha.clone();
    }

    public synchronized int getNivel() {
        return nivel;
    }

    public synchronized int getVidas() {
        return vidas;
    }

    public synchronized long getTiempo() {
        return tiempo;
    }

    public synchronized int getPuntaje() {
        int total = 0;
        for (int p : puntajes)
            total += p;
        return total;
    }

    public synchronized boolean disponible(int n) {
        return n >= 1 && n <= nivel;
    }

    public synchronized boolean completado(int n) {
        return completados[n - 1];
    }

    public synchronized int getEstrellas(int n) {
        return estrellas[n - 1];
    }

    public synchronized void registrarIntento(
            int n,
            boolean victoria,
            int puntos,
            int estrellasN,
            int vidasN,
            long segundos) {
        if (!disponible(n))
            throw new IllegalArgumentException();
        tiempo += Math.max(0, segundos);
        vidas = Math.max(0, vidasN);
        if (victoria) {
            completados[n - 1] = true;
            puntajes[n - 1] = Math.max(puntajes[n - 1], puntos);
            estrellas[n - 1] = Math.max(estrellas[n - 1], Math.min(3, estrellasN));
            nivel = Math.max(nivel, Math.min(5, n + 1));
        }
    }
}
