package proyecto.modelo.tablero;

public enum Direccion {
    ARRIBA(-1, 0),
    ABAJO(1, 0),
    IZQUIERDA(0, -1),
    DERECHA(0, 1);
    public final int fila, columna;

    Direccion(int fila, int columna) {
        this.fila = fila;
        this.columna = columna;
    }
}
