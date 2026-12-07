package proyecto.pantallas;

import proyecto.JuegoApp;
import proyecto.ui.Formulario;

import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.Gdx;

public class PantallaMenuPrincipal extends Formulario {
    public PantallaMenuPrincipal(JuegoApp app) {
        super(app);
    }

    public void show() {
        tabla.clearChildren();
        titulo("SOKOBAN");
        String avatar = app.getSesion().getUsuario().getAvatar();
        app.getRecursos().cargarAvatar(avatar);
        tabla.add(new Image(app.getRecursos().avatar(avatar))).size(64).row();
        titulo(app.getSesion().getUsuario().getNombre());
        boton(t("Jugar", "Play"), () -> app.abrir(new PantallaJugar(app)));
        boton(t("Configuracion", "Settings"), () -> app.abrir(new PantallaConfiguracion(app)));
        boton(
                t("Estadisticas y ranking", "Statistics and ranking"),
                () -> app.abrir(new PantallaEstadisticas(app)));
        boton(t("Cerrar sesion", "Sign out"), () -> {
            try {
                app.cerrarSesion();
            } catch (Exception e) {
                error(e);
            }
        });
        boton(t("Salir", "Exit"), () -> {
            try {
                app.guardar();
                Gdx.app.exit();
            } catch (Exception e) {
                error(e);
            }
        });
        pie();
        super.show();
    }
}
