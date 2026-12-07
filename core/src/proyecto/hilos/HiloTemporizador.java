package proyecto.hilos;

import proyecto.modelo.juegos.SokobanJuego;

public class HiloTemporizador extends Thread {
    private final SokobanJuego juego;

    public HiloTemporizador(SokobanJuego j) {
        juego = j;
    }

    public void run() {
        try {
            while (!isInterrupted()) {
                Thread.sleep(100);
                juego.actualizar(.1f);
            }
        } catch (InterruptedException e) {
            interrupt();
        }
    }
}
