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

import proyecto.servicios.ValidarContrasena;
import proyecto.modelo.DatosUser.Partida;
import proyecto.ui.DialogoConfirmacion;
import java.text.SimpleDateFormat;

public class PantallaRegistro extends Formulario {
    private final Color dorado = Color.valueOf("F2D18B");
    private final Color claro = Color.valueOf("A8B8C0");
    public PantallaRegistro(JuegoApp app) {
        super(app);
        skin.getFont("font").getRegion().getTexture().setFilter(
                Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        Table requisitos = new Table();
        requisitos.setBackground(skin.newDrawable("pixel", Color.valueOf("20373D")));
        requisitos.pad(18);
        requisitos.add(etiqueta("SOKOBAN", 2, dorado)).padBottom(8).row();
        requisitos.add(etiqueta("CHRISTMAS EDITION", 1, claro)).padBottom(25).row();
        requisitos.add(etiqueta(t("Requisitos de la clave", "Password requirements"), 1, dorado)).padBottom(12).row();
        String[] nombres = {t("8 caracteres", "8 characters"), t("Una mayuscula", "An uppercase letter"),
            t("Una minuscula", "A lowercase letter"), t("Un numero", "A number"), t("Un simbolo", "A symbol")};
        Label[] estados = new Label[5];
        for (int i = 0; i < estados.length; i++) {
            estados[i] = etiqueta("", 1, claro);
            requisitos.add(estados[i]).left().pad(8).row();
        }
        Table campos = new Table();
        campos.defaults().pad(4);
        campos.add(etiqueta(t("Crear cuenta", "Create account"), 2, dorado)).left().padBottom(10).row();
        TextField u = entrada(campos, t("Usuario", "Username"), false);
        TextField n = entrada(campos, t("Nombre completo", "Full name"), false);
        TextField c = entrada(campos, t("Contrasena", "Password"), true);
        TextField v = entrada(campos, t("Confirmar clave", "Confirm password"), true);
        Runnable actualizar = () -> {
            boolean[] r = ValidarContrasena.requisitos(c.getText());
            for (int i = 0; i < estados.length; i++) {
                estados[i].setText((r[i] ? "[OK]  " : "[--]  ") + nombres[i]);
                estados[i].setColor(r[i] ? Color.valueOf("85C99A") : claro);
            }
        };
        actualizar.run();
        c.addListener(new ChangeListener() {
            public void changed(ChangeEvent e, Actor a) { actualizar.run(); }
        });
        TextButton ver = crearBoton(t("Mostrar claves", "Show passwords"), false);
        ver.addListener(new ChangeListener() {
            public void changed(ChangeEvent e, Actor a) {
                c.setPasswordMode(!c.isPasswordMode());
                v.setPasswordMode(c.isPasswordMode());
                ver.setText(c.isPasswordMode() ? t("Mostrar claves", "Show passwords") : t("Ocultar claves", "Hide passwords"));
                app.clic();
            }
        });
        campos.add(ver).width(320).height(32).row();
        campos.add(accion(t("Registrar", "Register"), true, () -> {
            try {
                app.getRepositorio().registrar(u.getText(), n.getText(), c.getText(), v.getText());
                app.regresar();
            } catch (Exception e) { error(e); }
        })).width(320).height(42).row();
        campos.add(accion(t("Regresar", "Back"), false, app::regresar)).width(320).height(34).row();
        mensaje.setColor(Color.valueOf("FFB4A8"));
        campos.add(mensaje).width(320).minHeight(36).row();
        Table contenido = new Table();
        contenido.add(requisitos).size(330, 480).padRight(24);
        contenido.add(campos).width(340);
        tabla.add(contenido);
    }

    private TextField entrada(Table panel, String nombre, boolean clave) {
        panel.add(new Label(nombre, skin)).left().row();
        TextField f = new TextField("", skin);
        f.setPasswordCharacter('*');
        f.setPasswordMode(clave);
        panel.add(f).width(320).height(34).row();
        return f;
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
