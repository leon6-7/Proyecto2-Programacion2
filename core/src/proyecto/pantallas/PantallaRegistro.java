package proyecto.pantallas;

import proyecto.JuegoApp;
import proyecto.ui.Formulario;
import proyecto.servicios.ValidarContrasena;

import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;

public class PantallaRegistro extends Formulario {
    public PantallaRegistro(JuegoApp app) {
        super(app);
        titulo(t("Registro", "Register"));
        TextField u = campo(t("Usuario", "Username"), false),
                n = campo(t("Nombre completo", "Full name"), false),
                c = campo(t("Contrasena", "Password"), true),
                v = campo(t("Confirmar", "Confirm"), true);
        Label lista = new Label("", skin);
        tabla.add(lista).row();
        Runnable actualizar = () -> {
            boolean[] r = ValidarContrasena.requisitos(c.getText());
            String[] nombres = {"8+", "A-Z", "a-z", "0-9", "!@#"};
            String s = "";
            for (int i = 0; i < 5; i++)
                s += (r[i] ? "[OK] " : "[--] ") + nombres[i] + "  ";
            lista.setText(s);
        };
        actualizar.run();
        c.addListener(new ChangeListener() {
            public void changed(ChangeEvent e, Actor a) {
                actualizar.run();
            }
        });
        boton(t("Ver / ocultar", "Show / hide"), () -> {
            c.setPasswordMode(!c.isPasswordMode());
            v.setPasswordMode(c.isPasswordMode());
        });
        boton(t("Registrar", "Register"), () -> {
            try {
                app.getRepositorio().registrar(u.getText(), n.getText(), c.getText(), v.getText());
                app.regresar();
            } catch (Exception e) {
                error(e);
            }
        });
        boton(t("Regresar", "Back"), app::regresar);
        pie();
    }
}
