package proyecto.modelo.elementos;

import proyecto.modelo.tablero.Posicion;

public class Pared extends ElementoJuego {
    public Pared(Posicion posicion) {
        super(posicion);
    }

    @Override
    public char dibujar() {
        return '#';
    }

    @Override
    public boolean esSolido() {
        return true;
    }

    @Override
    public boolean puedeEmpujarse() {
        return false;
    }
}
