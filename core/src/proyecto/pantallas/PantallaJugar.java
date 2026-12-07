package proyecto.pantallas;

import proyecto.JuegoApp;
import proyecto.ui.*;
import proyecto.modelo.DatosUser.Partida;

import com.badlogic.gdx.scenes.scene2d.ui.Label;

import java.text.SimpleDateFormat;

public class PantallaJugar extends Formulario {
    public PantallaJugar(JuegoApp app) {
        super(app);
        construir();
    }

    private void construir() {
        tabla.clearChildren();
        titulo(t("Partidas guardadas", "Saved games"));
        String u = app.getSesion().getUsuario().getUsuario();
        boton(t("Nueva partida", "New game"), () -> {
            try {
                app.getSesion().setPartida(app.getRepositorio().nuevaPartida(u));
                app.abrir(new PantallaMapaNiveles(app));
            } catch (Exception e) {
                error(e);
            }
        });
        try {
            for (Partida p : app.getRepositorio().listarPartidas(u)) {
                if (p == null)
                    continue;
                tabla.add(
                        new Label(
                                "#" + p.getEspacio() + " | "
                                        + new SimpleDateFormat("dd/MM/yyyy").format(p.getFecha().getTime())
                                        + " | " + t("Nivel ", "Level ") + p.getNivel() + " | "
                                        + p.getPuntaje() + " pts | " + p.getTiempo() + " s",
                                skin)).row();
                boton(t("Continuar ", "Continue ") + p.getEspacio(), () -> {
                    app.getSesion().setPartida(p);
                    app.abrir(new PantallaMapaNiveles(app));
                });
                boton(
                        t("Eliminar ", "Delete ") + p.getEspacio(),
                        () -> DialogoConfirmacion.mostrar(
                                stage,
                                skin,
                                t("Confirmar", "Confirm"),
                                t("Eliminar partida?", "Delete game?"),
                                t("Si", "Yes"),
                                "No",
                                () -> {
                                    try {
                                        app.getRepositorio().eliminarPartida(u, p.getEspacio());
                                        if (app.getSesion().getPartida() != null
                                                && app.getSesion().getPartida().getEspacio() == p.getEspacio())
                                            app.getSesion().setPartida(null);
                                        construir();
                                    } catch (Exception e) {
                                        error(e);
                                    }
                                }));
            }
        } catch (Exception e) {
            error(e);
        }
        boton(t("Regresar", "Back"), app::regresar);
        pie();
    }

    public void show() {
        construir();
        super.show();
    }
}
