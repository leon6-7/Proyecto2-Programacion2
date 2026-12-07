package proyecto.servicios;

import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.graphics.Texture;

public class GestorRecursos {
    private final AssetManager recursos = new AssetManager();

    public void cargar() {
        for (String nombre : new String[] {"jugador", "caja", "pared", "objetivo", "suelo"})
            recursos.load("texturas/" + nombre + ".png", Texture.class);
        recursos.finishLoading();
    }

    public void cargarAvatar(String ruta) {
        if (!recursos.isLoaded(ruta)) {
            recursos.load(ruta, Texture.class);
            recursos.finishLoading();
        }
    }

    public Texture textura(String nombre) {
        return recursos.get("texturas/" + nombre + ".png", Texture.class);
    }

    public Texture avatar(String ruta) {
        return recursos.get(ruta, Texture.class);
    }

    public void dispose() {
        recursos.dispose();
    }
}
