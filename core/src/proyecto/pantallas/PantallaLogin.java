package proyecto.pantallas;

import proyecto.JuegoApp;
import proyecto.ui.Formulario;

import com.badlogic.gdx.scenes.scene2d.ui.TextField;
import com.badlogic.gdx.Gdx;

public class PantallaLogin extends Formulario {
    public PantallaLogin(JuegoApp app) {
        super(app);
        titulo("SOKOBAN");
        TextField u = campo(t("Usuario", "Username"), false), c = campo(t("Contrasena", "Password"), true);
        boton(
                t("Ver / ocultar contrasena", "Show / hide password"),
                () -> c.setPasswordMode(!c.isPasswordMode()));
        boton(t("Ingresar", "Sign in"), () -> {
            try {
                app.ingresar(u.getText(), c.getText());
            } catch (Exception e) {
                error(e);
            }
        });
        boton(t("Crear cuenta", "Create account"), () -> app.abrir(new PantallaRegistro(app)));
        boton(t("Salir", "Exit"), () -> Gdx.app.exit());
        pie();
    }
}
