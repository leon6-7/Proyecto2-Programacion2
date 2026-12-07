package proyecto.modelo.elementos;

import proyecto.modelo.tablero.Posicion;

public class PosicionObjetivo extends ElementoJuego {
    public PosicionObjetivo(Posicion posicion) {
        super(posicion);
    }

    @Override
    public char dibujar() {
        return '.';
    }

    @Override
    public boolean esSolido() {
        return false;
    }

    @Override
    public boolean puedeEmpujarse() {
        return false;
    }
}
