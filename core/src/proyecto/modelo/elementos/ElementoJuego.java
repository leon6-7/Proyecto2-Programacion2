package proyecto.modelo.elementos;

import proyecto.modelo.tablero.Posicion;

public abstract class ElementoJuego {
    private Posicion posicion;

    public ElementoJuego(Posicion posicion) {
        this.posicion = posicion;
    }

    public Posicion getPosicion() {
        return posicion;
    }

    public void setPosicion(Posicion posicion) {
        this.posicion = posicion;
    }

    public abstract char dibujar();
    public abstract boolean esSolido();
    public abstract boolean puedeEmpujarse();
}
