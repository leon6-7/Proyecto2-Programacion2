package proyecto.pantallas;

import proyecto.JuegoApp;
import proyecto.ui.Formulario;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Scaling;

public class PantallaMenuPrincipal extends Formulario {
    private final Color dorado = Color.valueOf("F2D18B");
    private final Color claro = Color.valueOf("A8B8C0");

    public PantallaMenuPrincipal(JuegoApp app) {
        super(app);
        skin.getFont("font").getRegion().getTexture().setFilter(
                Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
    }

    @Override
    public void show() {
        tabla.clearChildren();
        mensaje.setText("");
        Table cabecera = new Table();
        cabecera.add(etiqueta("SOKOBAN", 2, dorado)).left().expandX();
        cabecera.add(etiqueta("CHRISTMAS EDITION", 1, claro)).right();
        tabla.add(cabecera).width(700).padBottom(8).row();
        tabla.add(new Image(skin.newDrawable("pixel", dorado))).width(700).height(2).padBottom(18).row();

        Table perfil = new Table();
        perfil.setBackground(skin.newDrawable("pixel", Color.valueOf("20373D")));
        perfil.pad(18);
        String avatar = app.getSesion().getUsuario().getAvatar();
        app.getRecursos().cargarAvatar(avatar);
        Image imagen = new Image(app.getRecursos().avatar(avatar));
        imagen.setScaling(Scaling.fit);
        Table marco = new Table();
        marco.setBackground(skin.newDrawable("pixel", dorado));
        marco.add(imagen).size(112).pad(3);
        perfil.add(marco).padBottom(18).row();
        perfil.add(etiqueta(t("PERFIL DEL JUGADOR", "PLAYER PROFILE"), 1, claro)).row();
        Label nombre = etiqueta(app.getSesion().getUsuario().getNombre(), 1.5f, dorado);
        nombre.setWrap(true);
        nombre.setAlignment(Align.center);
        perfil.add(nombre).width(245).padTop(10).row();
        perfil.add(etiqueta(t("Bienvenido de nuevo", "Welcome back"), 1, Color.WHITE)).padTop(12).row();

        Table opciones = new Table();
        opciones.defaults().width(350).height(54).padBottom(9);
        opciones.add(accion(t("JUGAR", "PLAY"), true,
                () -> app.abrir(new PantallaJugar(app)))).height(68).row();
        opciones.add(accion(t("Configuracion", "Settings"), false,
                () -> app.abrir(new PantallaConfiguracion(app)))).row();
        opciones.add(accion(t("Estadisticas y ranking", "Statistics and ranking"), false,
                () -> app.abrir(new PantallaEstadisticas(app)))).row();
        opciones.add(accion(t("Cerrar sesion", "Sign out"), false, () -> {
            try { app.cerrarSesion(); } catch (Exception e) { error(e); }
        })).row();
        opciones.add(accion(t("Salir del juego", "Exit game"), false, () -> {
            try { app.guardar(); Gdx.app.exit(); } catch (Exception e) { error(e); }
        })).row();
        Table contenido = new Table();
        contenido.add(perfil).size(320, 350).padRight(30);
        contenido.add(opciones).width(350);
        tabla.add(contenido).row();
        mensaje.setColor(Color.valueOf("FFB4A8"));
        tabla.add(mensaje).width(700).minHeight(36).row();
        super.show();
    }

    private Label etiqueta(String texto, float escala, Color color) {
        Label l = new Label(texto, skin);
        l.setFontScale(escala);
        l.setColor(color);
        return l;
    }

    private TextButton accion(String texto, boolean principal, Runnable r) {
        TextButton.TextButtonStyle estilo = new TextButton.TextButtonStyle(skin.get(TextButton.TextButtonStyle.class));
        estilo.up = skin.newDrawable("pixel", Color.valueOf(principal ? "D4A657" : "294149"));
        estilo.over = skin.newDrawable("pixel", Color.valueOf(principal ? "F2D18B" : "36545D"));
        estilo.down = skin.newDrawable("pixel", Color.valueOf("99733C"));
        estilo.fontColor = principal ? Color.valueOf("172B32") : Color.WHITE;
        TextButton b = new TextButton(texto, estilo);
        if (principal) b.getLabel().setFontScale(1.5f);
        b.addListener(new ChangeListener() {
            public void changed(ChangeEvent e, Actor a) {
                Gdx.app.postRunnable(() -> { app.clic(); r.run(); });
            }
        });
        return b;
    }
}
