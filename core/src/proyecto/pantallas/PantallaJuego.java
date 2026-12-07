package proyecto.pantallas;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;

import proyecto.modelo.juegos.SokobanJuego;
import proyecto.modelo.tablero.Direccion;
import proyecto.servicios.GestorRecursos;
import proyecto.excepciones.MovimientoInvalidoException;

public class PantallaJuego extends PantallaBase {
    private final SokobanJuego juego;
    private final GestorRecursos recursos;
    private final String nombre, avatar;
    private final boolean ingles;
    private final Runnable pausa, resultado;
    private final java.util.function.Consumer<Direccion> enviarMovimiento;
    private final Runnable enviarDeshacer;
    private boolean notificado;

    public PantallaJuego(SokobanJuego juego, GestorRecursos recursos, String nombre, String avatar, boolean ingles,
                         java.util.function.Consumer<Direccion> enviarMovimiento, Runnable enviarDeshacer, Runnable pausa,
                         Runnable resultado) {
        this.juego = juego;
        this.recursos = recursos;
        this.nombre = nombre;
        this.avatar = avatar;
        this.ingles = ingles;
        this.enviarMovimiento = enviarMovimiento;
        this.enviarDeshacer = enviarDeshacer;
        this.pausa = pausa;
        this.resultado = resultado;

        if (avatar != null) {
            recursos.cargarAvatar(avatar);
        }
    }

    private String t(String es, String en) {
        return ingles ? en : es;
    }

    private void entrada() {
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            juego.setPausado(true);
            pausa.run();
            return;
        }
        if (Gdx.input.justTouched()) {
            Vector2 p = viewport.unproject(new Vector2(Gdx.input.getX(), Gdx.input.getY()));
            if (p.y >= 15 && p.y <= 55) {
                if (p.x >= 650) {
                    juego.setPausado(true);
                    pausa.run();
                    return;
                }
                if (p.x >= 20 && p.x <= 180)
                    enviarDeshacer.run();
            }
        }
        if (juego.isPausado())
            return;
        if (Gdx.input.isKeyJustPressed(Input.Keys.UP))
            enviarMovimiento.accept(Direccion.ARRIBA);
        if (Gdx.input.isKeyJustPressed(Input.Keys.DOWN))
            enviarMovimiento.accept(Direccion.ABAJO);
        if (Gdx.input.isKeyJustPressed(Input.Keys.LEFT))
            enviarMovimiento.accept(Direccion.IZQUIERDA);
        if (Gdx.input.isKeyJustPressed(Input.Keys.RIGHT))
            enviarMovimiento.accept(Direccion.DERECHA);
        if (Gdx.input.isKeyJustPressed(Input.Keys.Z))
            enviarDeshacer.run();
    }

    @Override
    public void render(float delta) {
        if (juego.verificarVictoria() || juego.derrota()) {
            if (!notificado) {
                notificado = true;
                resultado.run();
            }
            return;
        }
        entrada();
        if (juego.isPausado())
            return;
        limpiar();
        char[][] mapa = juego.dibujar();
        float lado = Math.min(64, Math.min(740f / mapa[0].length, 420f / mapa.length));
        float x0 = (800 - lado * mapa[0].length) / 2, y0 = 70;
        batch.begin();
        if (avatar != null)
            batch.draw(recursos.avatar(avatar), 20, 530, 50, 50);
        fuente.draw(batch, nombre, 80, 580);
        fuente.draw(
                batch,
                t("Nivel: ", "Level: ") + juego.getNivel().getNumero() + "   " + t("Puntaje: ", "Score: ")
                        + juego.getPuntaje(),
                80,
                555);
        fuente.draw(
                batch,
                t("Vidas: ", "Lives: ") + juego.getVidas() + "   " + t("Fallos: ", "Errors: ")
                        + juego.getFallos() + "   " + t("Tiempo: ", "Time: ") + juego.getTiempo() + "   "
                        + t("Movimientos: ", "Moves: ")
                        + juego.getMovimientos() + " / "
                        + juego.getNivel().getLimiteMovimientos(),
                20,
                515);
        for (int f = 0; f < mapa.length; f++)
            for (int c = 0; c < mapa[f].length; c++) {
                float x = x0 + c * lado, y = y0 + (mapa.length - 1 - f) * lado;
                char s = mapa[f][c];
                batch.draw(recursos.textura("suelo"), x, y, lado, lado);
                if (s == '.' || s == '*' || s == '+')
                    batch.draw(recursos.textura("objetivo"), x, y, lado, lado);
                String tex = s == '#' ? "pared" : s == '$' || s == '*' ? "caja" : s == '@' || s == '+'
                        ? "jugador" : null;
                if (tex != null) {
                    float margen = s == '*' ? lado * .15f : 0;
                    batch.draw(
                            recursos.textura(tex),
                            x + margen,
                            y + margen,
                            lado - 2 * margen,
                            lado - 2 * margen);
                }
            }
        boolean[][] alcance = null;
        for (int f = 0; f < mapa.length; f++)
            for (int c = 0; c < mapa[f].length; c++)
                if (mapa[f][c] == '@' || mapa[f][c] == '+')
                    alcance = proyecto.modelo.tablero.CalculadorAlcanzables.calcular(mapa, f, c);
        int libres = 0;
        if (alcance != null)
            for (boolean[] fila : alcance)
                for (boolean libre : fila)
                    if (libre)
                        libres++;
        fuente.draw(batch, t("Alcanzables: ", "Reachable: ") + libres, 350, 40);
        fuente.draw(batch, t("[Z] Deshacer", "[Z] Undo"), 20, 40);
        fuente.draw(batch, t("[ESC] Pausa", "[ESC] Pause"), 650, 40);
        batch.end();
    }
}
