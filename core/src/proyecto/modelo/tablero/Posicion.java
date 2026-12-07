package proyecto.modelo.tablero;

public final class Posicion implements java.io.Serializable {
    private final int fila, columna;

    public Posicion(int fila, int columna) {
        this.fila = fila;
        this.columna = columna;
    }

    public int getFila() {
        return fila;
    }

    public int getColumna() {
        return columna;
    }

    public Posicion mover(Direccion d) {
        return new Posicion(fila + d.fila, columna + d.columna);
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Posicion))
            return false;
        Posicion p = (Posicion) o;
        return fila == p.fila && columna == p.columna;
    }

    @Override
    public int hashCode() {
        return 31 * fila + columna;
    }
}
