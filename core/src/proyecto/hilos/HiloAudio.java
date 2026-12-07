package proyecto.hilos;

import proyecto.estructuras.ColaMovimientos;

import com.badlogic.gdx.Gdx;

public class HiloAudio extends Thread {
    private final ColaMovimientos cola = new ColaMovimientos();

    public void reproducir(Runnable r) {
        cola.agregar(r);
    }

    public void run() {
        try {
            while (!isInterrupted())
                Gdx.app.postRunnable(cola.tomar());
        } catch (InterruptedException e) {
            interrupt();
        }
    }
}
