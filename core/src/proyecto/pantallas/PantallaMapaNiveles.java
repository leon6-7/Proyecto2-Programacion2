package proyecto.pantallas;

import proyecto.JuegoApp;
import proyecto.ui.Formulario;
import proyecto.modelo.DatosUser.Partida;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.actions.Actions; // encargado de la animacion
import com.badlogic.gdx.utils.Scaling;

public class PantallaMapaNiveles extends Formulario {

    private final Color dorado = Color.valueOf("D4A657");
    private final Color verde = Color.valueOf("315E48");
    private final Color bloqueado = Color.valueOf("283B43");

    public PantallaMapaNiveles(JuegoApp app) {
        super(app);
    }

    @Override
    public void show() {
        tabla.clearChildren();
        mensaje.setText("");

        titulo(t("Mapa de niveles", "Level map"));

        Partida p = app.getSesion().getPartida();

        if (p == null) {
            mensaje.setText(t("No hay una partida activa",
                "No active saved game"));

            boton(t("Regresar", "Back"), app::regresar);
            pie();
            super.show();
            return;
        }

        Label subtitulo = new Label(
            t("Aventura navidena", "Christmas adventure"),
            skin);

        subtitulo.setColor(dorado);

        tabla.add(subtitulo).padBottom(20).row();

        Table camino = new Table();

        for (int i = 1; i <= 5; i++) {

            camino.add(crearNivel(p, i))
                .width(120).pad(2);

            if (i < 5) {
                Image linea = new Image(
                    skin.newDrawable("pixel",
                        p.disponible(i + 1)
                            ? dorado : Color.DARK_GRAY));

                camino.add(linea)
                    .size(18, 5)
                    .padTop(30);
            }
        }

        tabla.add(camino).padBottom(25).row();

        Label progreso = new Label(
            t("Niveles completados: ", "Completed levels: ")
                + contarCompletados(p) + " / 5", skin);

        progreso.setColor(dorado);

        tabla.add(progreso).padBottom(15).row();

        boton(t("Regresar", "Back"), app::regresar);
        pie();

        String aviso = app.mensaje();

        if (aviso != null) {
            mensaje.setText(aviso);
        }

        super.show();
    }

    private Table crearNivel(Partida p, int nivel) {

        Table tarjeta = new Table();

        boolean disponible = p.disponible(nivel);
        boolean completado = p.completado(nivel);
        boolean actual = p.getNivel() == nivel;

        Table espacioPersonaje = new Table();

        if (actual) {
            Image personaje = new Image(
                app.getRecursos().textura("jugador"));

            personaje.setScaling(Scaling.fit);

            espacioPersonaje.add(personaje).size(55, 55);

            personaje.addAction(Actions.forever(
                Actions.sequence(
                    Actions.moveBy(0, 6, 0.6f),
                    Actions.moveBy(0, -6, 0.6f)
                )
            ));
        }

        tarjeta.add(espacioPersonaje)
            .size(120, 75).row();

        TextButton.TextButtonStyle estilo =
            new TextButton.TextButtonStyle(
                skin.get("default",
                    TextButton.TextButtonStyle.class));

        Color fondo;

        if (actual) {
            fondo = Color.valueOf("875F32");
        } else if (completado) {
            fondo = verde;
        } else if (disponible) {
            fondo = Color.valueOf("36545D");
        } else {
            fondo = bloqueado;
        }

        estilo.up = skin.newDrawable("pixel", fondo);

        estilo.over = skin.newDrawable("pixel",
            Color.valueOf("99733C"));

        estilo.down = skin.newDrawable("pixel", dorado);

        estilo.disabled = skin.newDrawable("pixel", bloqueado);

        estilo.fontColor = Color.WHITE;
        estilo.disabledFontColor = Color.GRAY;

        TextButton botonNivel = new TextButton(
            "" + nivel, estilo);

        botonNivel.getLabel().setFontScale(2f);

        botonNivel.setDisabled(!disponible);

        botonNivel.addListener(new ChangeListener() {

            @Override
            public void changed(ChangeEvent e, Actor a) {

                if (!p.disponible(nivel)) {
                    return;
                }

                Gdx.app.postRunnable(() -> {
                    try {
                        app.clic();
                        app.jugar(nivel);
                    } catch (Exception ex) {
                        error(ex);
                    }
                });
            }
        });

        tarjeta.add(botonNivel).size(100, 85).row();

        Label nombre = new Label(nombreNivel(nivel), skin);

        nombre.setFontScale(1f);
        if (actual) {
            nombre.setColor(dorado);
        }

        tarjeta.add(nombre).padTop(8).row();

        String estado;

        if (completado) {
            estado = p.getEstrellas(nivel) + " / 3 "
                + t("estrellas", "stars");

        } else if (actual) {
            estado = t("Nivel actual", "Current level");

        } else if (disponible) {
            estado = t("Disponible", "Available");

        } else {
            estado = t("Bloqueado", "Locked");
        }

        Label descripcion = new Label(estado, skin);

        descripcion.setFontScale(1f);

        if (completado) {
            descripcion.setColor(dorado);
        } else if (!disponible) {
            descripcion.setColor(Color.GRAY);
        }

        tarjeta.add(descripcion).padTop(5).row();

        return tarjeta;
    }

    private String nombreNivel(int nivel) {

        switch (nivel) {
            case 1:
                return t("Aldea nevada", "Snowy village");

            case 2:
                return t("Cueva de hielo", "Ice cave");

            case 3:
                return t("Taller de Santa", "Santa's workshop");

            case 4:
                return t("Castillo helado", "Ice castle");

            case 5:
                return t("Reino de dulce", "Candy kingdom");

            default:
                return t("Nivel", "Level") + " " + nivel;
        }
    }


    private int contarCompletados(Partida p) {
        int total = 0;

        for (int i = 1; i <= 5; i++) {
            if (p.completado(i)) {
                total++;
            }
        }

        return total;
    }
}
