package proyecto.modelo.juegos;

import proyecto.modelo.niveles.NivelBase;
import proyecto.modelo.tablero.*;
import proyecto.estructuras.PilaMovimientos;
import proyecto.excepciones.MovimientoInvalidoException;

public class SokobanJuego extends JuegoBase {
    private final NivelBase nivel;
    private final PilaMovimientos pila;
    private Tablero tablero;
    private int movimientos, fallos, vidas;
    private float tiempo;
    private boolean pausado;

    public SokobanJuego(NivelBase nivel, int limiteDeshacer) {
        this.nivel = nivel;
        pila = new PilaMovimientos(limiteDeshacer);
        iniciar();
    }

    @Override
    public synchronized void iniciar() {
        tablero = new Tablero(nivel.getMapa());
        pila.limpiar();
        movimientos = fallos = 0;
        vidas = 3;
        tiempo = nivel.getTiempo();
        pausado = false;
    }

    public synchronized void mover(Direccion d) throws MovimientoInvalidoException {
        if (pausado || verificarVictoria() || derrota())
            return;
        try {
            pila.apilar(tablero.mover(d));
            movimientos++;
        } catch (MovimientoInvalidoException e) {
            fallos++;
            vidas--;
            throw e;
        }
    }

    public synchronized boolean deshacer() {
        if (pausado || verificarVictoria() || derrota() || pila.vacia())
            return false;
        tablero.deshacer(pila.desapilar());
        movimientos--;
        return true;
    }

    public synchronized void reiniciar() {
        iniciar();
    }

    @Override
    public synchronized void actualizar(float delta) {
        if (!pausado && !verificarVictoria() && !derrota())
            tiempo = Math.max(0, tiempo - Math.max(0, delta));
    }

    @Override
    public synchronized char[][] dibujar() {
        return tablero.dibujar();
    }

    @Override
    public synchronized boolean verificarVictoria() {
        return tablero.victoria();
    }

    public synchronized boolean derrota() {
        return !verificarVictoria()
                && (vidas <= 0 || tiempo <= 0 || movimientos >= nivel.getLimiteMovimientos());
    }

    public synchronized void setPausado(boolean valor) {
        pausado = valor;
    }

    public synchronized boolean isPausado() {
        return pausado;
    }

    public synchronized int getMovimientos() {
        return movimientos;
    }

    public synchronized int getFallos() {
        return fallos;
    }

    public synchronized int getVidas() {
        return vidas;
    }

    public synchronized int getTiempo() {
        return (int) Math.ceil(tiempo);
    }

    public synchronized int getPuntaje() {
        return verificarVictoria() ? Math.max(0, 1000 - movimientos * 10 - fallos * 50 + getTiempo()) : 0;
    }

    public NivelBase getNivel() {
        return nivel;
    }
}
