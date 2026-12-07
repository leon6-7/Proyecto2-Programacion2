package proyecto.estructuras;

import java.util.LinkedList;

public class ColaMensajes {
    private final LinkedList<String> cola = new LinkedList<>();

    public synchronized void agregar(String s) {
        cola.add(s);
    }

    public synchronized String tomar() {
        return cola.poll();
    }
}
