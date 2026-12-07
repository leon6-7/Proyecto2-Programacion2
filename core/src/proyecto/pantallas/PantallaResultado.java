package proyecto.pantallas;

import proyecto.JuegoApp;
import proyecto.ui.Formulario;

public class PantallaResultado extends Formulario {
    public PantallaResultado(JuegoApp app, String titulo, String resumen, Runnable volver, Runnable retry) {
        super(app);
        titulo(titulo);
        tabla.add(new com.badlogic.gdx.scenes.scene2d.ui.Label(resumen, skin)).row();
        boton(t("Volver al mapa", "Back to map"), volver);
        if (retry != null)
            boton(t("Reintentar", "Retry"), retry);
        pie();
    }
}
