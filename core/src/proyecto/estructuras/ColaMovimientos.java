package proyecto.estructuras;

import java.util.LinkedList;

import proyecto.modelo.tablero.Direccion;

public class ColaMovimientos {
    private final LinkedList<Runnable> cola = new LinkedList<>();

    public synchronized void agregar(Runnable d) {
        cola.add(d);
        notifyAll();
    }

    public synchronized Runnable tomar() throws InterruptedException {
        while (cola.isEmpty())
            wait();
        return cola.removeFirst();
    }

    public synchronized void limpiar() {
        cola.clear();
    }
}
