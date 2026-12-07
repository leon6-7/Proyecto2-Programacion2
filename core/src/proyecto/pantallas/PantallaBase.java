package proyecto.pantallas;

import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.utils.viewport.FitViewport;

import proyecto.ui.EstiloUI;

public abstract class PantallaBase extends ScreenAdapter {
    protected final SpriteBatch batch = new SpriteBatch();
    protected final BitmapFont fuente = new BitmapFont();
    protected final FitViewport viewport = new FitViewport(800, 600);

    @Override
    public void show() {
        resize(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
    }

    protected void limpiar() {
        ScreenUtils.clear(EstiloUI.FONDO);
        viewport.apply();
        batch.setProjectionMatrix(viewport.getCamera().combined);
        fuente.setColor(EstiloUI.TEXTO);
    }

    @Override
    public void resize(int ancho, int alto) {
        viewport.update(ancho, alto, true);
    }

    @Override
    public void hide() {}

    @Override
    public void dispose() {
        batch.dispose();
        fuente.dispose();
    }
}
