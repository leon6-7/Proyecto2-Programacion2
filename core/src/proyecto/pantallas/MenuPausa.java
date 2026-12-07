package proyecto.pantallas;

import proyecto.JuegoApp;
import proyecto.ui.Formulario;

public class MenuPausa extends Formulario {
    public MenuPausa(JuegoApp app, Runnable reanudar, Runnable reiniciar, Runnable salir) {
        super(app);
        titulo(t("Pausa", "Pause"));
        boton(t("Reanudar", "Resume"), reanudar);
        boton(t("Reiniciar", "Restart"), reiniciar);
        boton("Audio", () -> app.abrir(new PantallaConfiguracion(app)));
        boton(t("Guardar y salir", "Save and exit"), salir);
        pie();
    }
}
