package proyecto.modelo.tablero;

import proyecto.modelo.elementos.*;
import proyecto.excepciones.MovimientoInvalidoException;

public class Tablero {
    private final ElementoJuego[][] elementos;
    private final PosicionObjetivo[][] objetivos;
    private Jugador jugador;

    public Tablero(String[] mapa) {
        elementos = new ElementoJuego[mapa.length][mapa[0].length()];
        objetivos = new PosicionObjetivo[getFilas()][getColumnas()];
        int cajas = 0, metas = 0;
        for (int f = 0; f < getFilas(); f++) {
            if (mapa[f].length() != getColumnas())
                throw new IllegalArgumentException("Mapa irregular");
            for (int c = 0; c < getColumnas(); c++) {
                Posicion p = new Posicion(f, c);
                char s = mapa[f].charAt(c);
                if (s == '#')
                    elementos[f][c] = new Pared(p);
                else if (s == '$' || s == '*') {
                    elementos[f][c] = new Caja(p);
                    cajas++;
                } else if (s == '@' || s == '+') {
                    if (jugador != null)
                        throw new IllegalArgumentException("Jugador duplicado");
                    jugador = new Jugador(p);
                    elementos[f][c] = jugador;
                } else if (s != '.' && s != ' ')
                    throw new IllegalArgumentException("Simbolo invalido");
                if (s == '.' || s == '*' || s == '+') {
                    objetivos[f][c] = new PosicionObjetivo(p);
                    metas++;
                }
            }
        }
        if (jugador == null || cajas == 0 || cajas != metas)
            throw new IllegalArgumentException("Mapa invalido");
    }

    public int getFilas() {
        return elementos.length;
    }

    public int getColumnas() {
        return elementos[0].length;
    }

    public boolean dentro(Posicion p) {
        return p.getFila() >= 0 && p.getFila() < getFilas() && p.getColumna() >= 0
                && p.getColumna() < getColumnas();
    }

    public ElementoJuego getElemento(Posicion p) {
        return dentro(p) ? elementos[p.getFila()][p.getColumna()] : null;
    }

    public boolean esObjetivo(Posicion p) {
        return dentro(p) && objetivos[p.getFila()][p.getColumna()] != null;
    }

    public Posicion getPosicionJugador() {
        return jugador.getPosicion();
    }

    public boolean libre(Posicion p) {
        return dentro(p) && getElemento(p) == null;
    }

    private void trasladar(Posicion a, Posicion b) {
        ElementoJuego e = getElemento(a);
        elementos[a.getFila()][a.getColumna()] = null;
        elementos[b.getFila()][b.getColumna()] = e;
        e.setPosicion(b);
    }

    public Movimiento mover(Direccion d) throws MovimientoInvalidoException {
        Posicion a = jugador.getPosicion(), b = a.mover(d), co = null, cd = null;
        if (!dentro(b))
            throw new MovimientoInvalidoException("Fuera del tablero");
        ElementoJuego e = getElemento(b);
        if (e != null && e.esSolido()) {
            if (!e.puedeEmpujarse() || !libre(b.mover(d)))
                throw new MovimientoInvalidoException("Movimiento bloqueado");
            co = b;
            cd = b.mover(d);
            trasladar(co, cd);
        }
        trasladar(a, b);
        return new Movimiento(d, a, b, co, cd);
    }

    public void deshacer(Movimiento m) {
        trasladar(m.destino, m.origen);
        if (m.empujoCaja())
            trasladar(m.cajaDestino, m.cajaOrigen);
    }

    public boolean victoria() {
        for (int f = 0; f < getFilas(); f++)
            for (int c = 0; c < getColumnas(); c++)
                if (objetivos[f][c] != null && !(elementos[f][c] instanceof Caja))
                    return false;
        return true;
    }

    public char[][] dibujar() {
        char[][] mapa = new char[getFilas()][getColumnas()];
        for (int f = 0; f < getFilas(); f++)
            for (int c = 0; c < getColumnas(); c++) {
                ElementoJuego e = elementos[f][c];
                boolean meta = objetivos[f][c] != null;
                mapa[f][c] = e == null ? (meta ? objetivos[f][c].dibujar() : ' ') : e.dibujar();
                if (meta && e instanceof Caja)
                    mapa[f][c] = '*';
                if (meta && e instanceof Jugador)
                    mapa[f][c] = '+';
            }
        return mapa;
    }
}
