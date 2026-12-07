package proyecto.servicios;

import proyecto.modelo.DatosUser.*;

public class Sesion {
    private static final Sesion instancia = new Sesion();
    private Usuario usuario;
    private Preferencias preferencias;
    private Partida partida;

    private Sesion() {}

    public static Sesion getInstancia() {
        return instancia;
    }

    public synchronized void iniciar(Usuario u, Preferencias p) {
        usuario = u;
        preferencias = p;
        partida = null;
    }

    public synchronized Usuario getUsuario() {
        return usuario;
    }

    public synchronized Preferencias getPreferencias() {
        return preferencias;
    }

    public synchronized Partida getPartida() {
        return partida;
    }

    public synchronized void setPartida(Partida p) {
        partida = p;
    }

    public synchronized void cerrar() {
        usuario = null;
        preferencias = null;
        partida = null;
    }
}
