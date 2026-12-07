package proyecto.hilos;

import proyecto.estructuras.ColaMovimientos;

public class HiloLogica extends Thread {
    private final ColaMovimientos cola;

    public HiloLogica(ColaMovimientos c) {
        cola = c;
    }

    public void run() {
        try {
            while (!isInterrupted())
                cola.tomar().run();
        } catch (InterruptedException e) {
            interrupt();
        }
    }
}
