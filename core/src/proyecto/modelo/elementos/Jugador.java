package proyecto.modelo.elementos;

import proyecto.modelo.tablero.Posicion;

public class Jugador extends ElementoJuego {
    public Jugador(Posicion posicion) {
        super(posicion);
    }

    @Override
    public char dibujar() {
        return '@';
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
