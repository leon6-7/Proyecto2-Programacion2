package proyecto.pantallas;

import proyecto.JuegoApp;
import proyecto.ui.Formulario;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.Scaling;

public class PantallaLogin extends Formulario {
    private final Color dorado = Color.valueOf("F2D18B");
    private final Color claro = Color.valueOf("A8B8C0");

    public PantallaLogin(JuegoApp app) {
        super(app);
        skin.getFont("font").getRegion().getTexture().setFilter(
                Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        Table marca = new Table();
        marca.setBackground(skin.newDrawable("pixel", Color.valueOf("20373D")));
        marca.pad(20);
        marca.add(etiqueta("SOKOBAN", 2, dorado)).row();
        marca.add(etiqueta("CHRISTMAS EDITION", 1, claro)).padBottom(24).row();
        Table escena = new Table();
        for (String nombre : new String[]{"jugador", "caja", "objetivo"}) {
            Image imagen = new Image(app.getRecursos().textura(nombre));
            imagen.setScaling(Scaling.fit);
            escena.add(imagen).size(70).pad(4);
        }
        marca.add(escena).padBottom(24).row();
        marca.add(etiqueta(t("Cinco niveles", "Five levels"), 1, dorado)).row();
        marca.add(etiqueta(t("Un desafio navideno", "A Christmas challenge"), 1, Color.WHITE)).padTop(8).row();

        Table acceso = new Table();
        acceso.defaults().pad(5);
        acceso.add(etiqueta(t("Bienvenido", "Welcome"), 2, dorado)).left().row();
        acceso.add(etiqueta(t("Inicia sesion para continuar", "Sign in to continue"), 1, claro)).left().padBottom(15).row();
        acceso.add(new Label(t("Usuario", "Username"), skin)).left().row();
        TextField u = new TextField("", skin);
        u.setMessageText(t("Nombre de usuario", "Username"));
        acceso.add(u).width(320).height(40).row();
        acceso.add(new Label(t("Contrasena", "Password"), skin)).left().row();
        TextField c = new TextField("", skin);
        c.setPasswordCharacter('*');
        c.setPasswordMode(true);
        Table clave = new Table();
        clave.add(c).width(236).height(40);
        TextButton ver = crearBoton(t("Ver", "Show"), false);
        ver.addListener(new ChangeListener() {
            public void changed(ChangeEvent e, Actor a) {
                c.setPasswordMode(!c.isPasswordMode());
                ver.setText(c.isPasswordMode() ? t("Ver", "Show") : t("Ocultar", "Hide"));
                app.clic();
            }
        });
        clave.add(ver).width(80).height(40).padLeft(4);
        acceso.add(clave).row();
        acceso.add(accion(t("Ingresar", "Sign in"), true, () -> {
            try { app.ingresar(u.getText(), c.getText()); }
            catch (Exception e) { error(e); }
        })).width(320).height(46).padTop(12).row();
        acceso.add(accion(t("Crear cuenta", "Create account"), false,
                () -> app.abrir(new PantallaRegistro(app)))).width(320).height(40).row();
        acceso.add(accion(t("Salir", "Exit"), false, () -> Gdx.app.exit())).width(320).height(34).row();
        mensaje.setColor(Color.valueOf("FFB4A8"));
        acceso.add(mensaje).width(320).minHeight(36).row();
        Table contenido = new Table();
        contenido.add(marca).size(340, 470).padRight(24);
        contenido.add(acceso).width(340);
        tabla.add(contenido).row();
    }

    private Label etiqueta(String texto, float escala, Color color) {
        Label l = new Label(texto, skin);
        l.setFontScale(escala);
        l.setColor(color);
        return l;
    }

    private TextButton crearBoton(String texto, boolean principal) {
        TextButton.TextButtonStyle estilo = new TextButton.TextButtonStyle(skin.get(TextButton.TextButtonStyle.class));
        estilo.up = skin.newDrawable("pixel", Color.valueOf(principal ? "D4A657" : "294149"));
        estilo.over = skin.newDrawable("pixel", Color.valueOf(principal ? "F2D18B" : "36545D"));
        estilo.down = skin.newDrawable("pixel", Color.valueOf("99733C"));
        estilo.fontColor = principal ? Color.valueOf("172B32") : Color.WHITE;
        return new TextButton(texto, estilo);
    }

    private TextButton accion(String texto, boolean principal, Runnable r) {
        TextButton b = crearBoton(texto, principal);
        b.addListener(new ChangeListener() {
            public void changed(ChangeEvent e, Actor a) {
                Gdx.app.postRunnable(() -> { app.clic(); r.run(); });
            }
        });
        return b;
    }
}
