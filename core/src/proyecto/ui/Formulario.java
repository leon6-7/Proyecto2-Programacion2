package proyecto.ui;

import com.badlogic.gdx.*;
import com.badlogic.gdx.graphics.*;
import com.badlogic.gdx.graphics.g2d.*;
import com.badlogic.gdx.scenes.scene2d.*;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.*;
import com.badlogic.gdx.utils.viewport.FitViewport;

import proyecto.pantallas.PantallaBase;
import proyecto.JuegoApp;

public abstract class Formulario extends PantallaBase {
    protected final JuegoApp app;
    protected final Stage stage = new Stage(new FitViewport(800, 600));
    protected final Table tabla = new Table();
    protected final Skin skin = new Skin();
    protected final Label mensaje;

    protected Formulario(JuegoApp app) {
        this.app = app;
        Pixmap p = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        p.setColor(Color.WHITE);
        p.fill();
        skin.add("pixel", new Texture(p));
        p.dispose();
        skin.add("font", new BitmapFont());
        skin.add("default", new Label.LabelStyle(skin.getFont("font"), Color.WHITE));
        TextButton.TextButtonStyle b = new TextButton.TextButtonStyle(
                skin.newDrawable("pixel", Color.valueOf("36545D")),
                skin.newDrawable("pixel", Color.valueOf("99733C")),
                null,
                skin.getFont("font"));
        skin.add("default", b);
        TextField.TextFieldStyle f = new TextField.TextFieldStyle(
                skin.getFont("font"),
                Color.WHITE,
                skin.newDrawable("pixel", Color.WHITE),
                skin.newDrawable("pixel", Color.GRAY),
                skin.newDrawable("pixel", Color.valueOf("294149")));
        skin.add("default", f);
        tabla.setFillParent(true);
        tabla.defaults().pad(5);
        stage.addActor(tabla);
        mensaje = new Label("", skin);
        mensaje.setWrap(true);
    }

    protected String t(String es, String en) {
        return app.ingles() ? en : es;
    }

    protected void titulo(String s) {
        Label l = new Label(s, skin);
        l.setFontScale(1.6f);
        tabla.add(l).padBottom(18).row();
    }

    protected TextField campo(String nombre, boolean clave) {
        tabla.add(new Label(nombre, skin)).left().row();
        TextField f = new TextField("", skin);
        f.setPasswordMode(clave);
        f.setPasswordCharacter('*');
        tabla.add(f).width(340).height(32).row();
        return f;
    }

    protected void boton(String s, Runnable r) {
        TextButton b = new TextButton(s, skin);
        b.addListener(new ChangeListener() {
            public void changed(ChangeEvent e, Actor a) {
                Gdx.app.postRunnable(() -> {
                    app.clic();
                    r.run();
                });
            }
        });
        tabla.add(b).width(340).height(36).row();
    }

    protected void error(Exception e) {
        mensaje.setText(app.error(e));
    }

    protected void pie() {
        tabla.add(mensaje).width(500).row();
    }

    public void show() {
        super.show();
        Gdx.input.setInputProcessor(stage);
    }

    public void hide() {
        if (Gdx.input.getInputProcessor() == stage)
            Gdx.input.setInputProcessor(null);
    }

    public void resize(int w, int h) {
        super.resize(w, h);
        stage.getViewport().update(w, h, true);
    }

    public void render(float delta) {
        limpiar();
        stage.act(delta);
        stage.draw();
    }

    public void dispose() {
        stage.dispose();
        skin.dispose();
        super.dispose();
    }
}
