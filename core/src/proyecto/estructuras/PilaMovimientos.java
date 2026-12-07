package proyecto.estructuras;

import proyecto.modelo.tablero.Movimiento;

public class PilaMovimientos {
    private final Movimiento[] datos;
    private int cantidad;

    public PilaMovimientos(int limite) {
        if (limite < 0)
            throw new IllegalArgumentException("Limite negativo");
        datos = new Movimiento[limite];
    }

    public void apilar(Movimiento m) {
        if (datos.length == 0)
            return;
        if (cantidad == datos.length) {
            for (int i = 1; i < cantidad; i++)
                datos[i - 1] = datos[i];
            cantidad--;
        }
        datos[cantidad++] = m;
    }

    public Movimiento desapilar() {
        if (vacia())
            return null;
        Movimiento m = datos[--cantidad];
        datos[cantidad] = null;
        return m;
    }

    public boolean vacia() {
        return cantidad == 0;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void limpiar() {
        while (!vacia())
            desapilar();
    }
}
