package proyecto.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;

public class DialogoConfirmacion {

    public static void mostrar(
        Stage stage,
        Skin skin,
        String titulo,
        String texto,
        String si,
        String no,
        Runnable accion) {

        Window.WindowStyle estilo = new Window.WindowStyle(
            skin.getFont("font"),
            Color.WHITE,
            skin.newDrawable("pixel", Color.DARK_GRAY)
        );

        Dialog dialogo = new Dialog(titulo, estilo) {

            @Override
            protected void result(Object resultado) {
                if (Boolean.TRUE.equals(resultado)) {
                    Gdx.app.postRunnable(accion);
                }
            }
        };

        dialogo.text(new Label(texto, skin));

        dialogo.button(new TextButton(si, skin), true);
        dialogo.button(new TextButton(no, skin), false);

        dialogo.getContentTable().pad(20);
        dialogo.getButtonTable().defaults()
            .width(100).height(35).pad(8);

        dialogo.show(stage);
    }
}
