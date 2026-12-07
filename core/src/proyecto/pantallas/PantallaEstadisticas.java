package proyecto.pantallas;

import proyecto.JuegoApp;
import proyecto.ui.Formulario;
import proyecto.modelo.DatosUser.Estadisticas;
import proyecto.Persistencia.ServicioRanking;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.Align;

public class PantallaEstadisticas extends Formulario {

    private final Color panel = Color.valueOf("294149");
    private final Color oscuro = Color.valueOf("20373D");
    private final Color verde = Color.valueOf("9DD6AC");

    public PantallaEstadisticas(JuegoApp app) {
        super(app);

        skin.getFont("font").getRegion().getTexture().setFilter(
            Texture.TextureFilter.Linear,
            Texture.TextureFilter.Linear);
    }

    @Override
    public void show() {
        construir();
        super.show();
    }

    private void construir() {
        tabla.clearChildren();
        mensaje.setText("");

        encabezado(t("Estadisticas", "Statistics"));

        try {
            Estadisticas e = app.getRepositorio().estadisticas(
                usuarioActual());

            Label usuario = new Label(
                app.getSesion().getUsuario().getNombre(), skin);

            usuario.setColor(Color.WHITE);

            tabla.add(usuario).row();

            Table resumen = new Table();

            resumen.add(tarjeta(
                t("Intentos", "Attempts"),
                "" + e.intentos)).size(220, 65).pad(4);

            resumen.add(tarjeta(
                t("Victorias", "Wins"),
                "" + e.victorias)).size(220, 65).pad(4);

            resumen.add(tarjeta(
                t("Puntos", "Points"),
                "" + e.puntos)).size(220, 65).pad(4);

            tabla.add(resumen).row();

            Table opciones = new Table();

            opciones.add(tarjeta(
                    t("Tiempo total", "Total time"),
                    formatoTiempo(e.tiempo)))
                .size(334, 55).pad(4);

            TextButton comparar = crearBoton(
                t("Comparar jugadores", "Compare players"),
                () -> pantallaComparacion(e));

            opciones.add(comparar)
                .size(334, 55).pad(4);

            tabla.add(opciones).row();

            Table secciones = new Table();

            secciones.add(crearRanking())
                .size(334, 300).pad(4);

            secciones.add(crearHistorial(e))
                .size(334, 300).pad(4);

            tabla.add(secciones).row();

        } catch (Exception e) {
            error(e);
        }

        boton(t("Regresar", "Back"), app::regresar);
        pie();
    }

    private void encabezado(String texto) {
        Label titulo = new Label(texto, skin);

        titulo.setFontScale(1.5f);
        titulo.setColor(Color.WHITE);

        tabla.add(titulo).padBottom(4).row();
    }

    private Table tarjeta(String nombre, String valor) {
        Table tarjeta = new Table();

        tarjeta.setBackground(
            skin.newDrawable("pixel", panel));

        Label cantidad = new Label(valor, skin);
        cantidad.setFontScale(1.5f);
        cantidad.setColor(Color.WHITE);

        Label descripcion = new Label(nombre, skin);

        tarjeta.add(cantidad).padBottom(3).row();
        tarjeta.add(descripcion).row();

        return tarjeta;
    }

    private Table crearRanking() {
        Table contenido = new Table();
        contenido.top();

        int posicion = 1;

        for (String registro : ServicioRanking.top(
            app.getRepositorio())) {

            Label jugador = new Label(registro, skin);

            if (posicion == 1) {
                jugador.setColor(Color.WHITE);

            } else if (posicion == 2) {
                jugador.setColor(Color.LIGHT_GRAY);

            } else if (posicion == 3) {
                jugador.setColor(Color.valueOf("CD9B65"));
            }

            contenido.add(jugador)
                .height(24)
                .expandX()
                .left()
                .padLeft(10)
                .row();

            separador(contenido);

            posicion++;
        }

        if (posicion == 1) {
            contenido.add(new Label(
                t("Sin jugadores", "No players"), skin));
        }

        return crearPanel(
            t("Ranking global - TOP 10",
                "Global ranking - TOP 10"),
            contenido, false);
    }

    private Table crearHistorial(Estadisticas e) {
        Table contenido = new Table();
        contenido.top();

        for (int i = e.historial.size() - 1; i >= 0; i--) {

            String registro = e.historial.get(i);

            boolean victoria = registro.contains("| OK |");

            registro = registro.replace("| OK |",
                "| " + t("Victoria", "Victory") + " |");

            registro = registro.replace("| -- |",
                "| " + t("Derrota", "Defeat") + " |");

            Label intento = new Label(registro, skin);

            intento.setColor(victoria ? verde : Color.WHITE);

            contenido.add(intento)
                .expandX()
                .left()
                .pad(6)
                .row();

            separador(contenido);
        }

        if (e.historial.isEmpty()) {
            contenido.add(new Label(
                t("Sin partidas registradas",
                    "No recorded games"), skin));
        }

        return crearPanel(
            t("Historial", "History"),
            contenido, true);
    }

    private Table crearPanel(String nombre,
                             Table contenido,
                             boolean desplazamiento) {

        Table contenedor = new Table();

        contenedor.setBackground(
            skin.newDrawable("pixel", oscuro));

        Label titulo = new Label(nombre, skin);
        titulo.setColor(Color.WHITE);

        contenedor.add(titulo).height(30).row();

        if (desplazamiento) {
            ScrollPane scroll = new ScrollPane(contenido);

            scroll.setScrollingDisabled(true, false);
            scroll.setFadeScrollBars(false);

            contenedor.add(scroll)
                .expand()
                .fill()
                .pad(5)
                .row();

        } else {
            contenedor.add(contenido)
                .expand()
                .fill()
                .pad(5)
                .row();
        }

        return contenedor;
    }

    private void separador(Table contenido) {
        Image linea = new Image(
            skin.newDrawable("pixel",
                Color.valueOf("36545D")));

        contenido.add(linea)
            .height(1)
            .expandX()
            .fillX()
            .row();
    }

    private TextButton crearBoton(String texto, Runnable accion) {

        TextButton.TextButtonStyle estilo =
            new TextButton.TextButtonStyle(
                skin.get("default",
                    TextButton.TextButtonStyle.class));

        estilo.up = skin.newDrawable("pixel",
            Color.valueOf("875F32"));

        estilo.over = skin.newDrawable("pixel",
            Color.valueOf("99733C"));

        estilo.down = skin.newDrawable("pixel",
            Color.valueOf("634721"));

        TextButton boton = new TextButton(texto, estilo);

        boton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent e, Actor actor) {
                Gdx.app.postRunnable(() -> {
                    app.clic();
                    accion.run();
                });
            }
        });

        return boton;
    }

    private String usuarioActual() {
        return app.getSesion().getUsuario().getUsuario();
    }

    private String formatoTiempo(long segundos) {
        long horas = segundos / 3600;
        long minutos = (segundos % 3600) / 60;
        long restante = segundos % 60;

        if (horas > 0) {
            return horas + "h " + minutos + "m " + restante + "s";
        }

        return minutos + "m " + restante + "s";
    }

    private void pantallaComparacion(Estadisticas propias) {
        tabla.clearChildren();
        mensaje.setText("");

        encabezado(t("Comparacion de jugadores",
            "Player comparison"));

        tabla.add(new Label(
                t("Selecciona un jugador",
                    "Select a player"), skin))
            .padBottom(10).row();

        Table jugadores = new Table();
        jugadores.top();

        int cantidad = 0;

        for (String registro : ServicioRanking.top(
            app.getRepositorio())) {

            int inicio = registro.indexOf(". ");
            int fin = registro.lastIndexOf(" - ");

            if (inicio == -1 || fin <= inicio + 2) {
                continue;
            }

            String usuario = registro.substring(inicio + 2, fin);

            if (usuario.equalsIgnoreCase(usuarioActual())) {
                continue;
            }

            TextButton rival = crearBoton(registro,
                () -> compararCon(usuario, propias));

            jugadores.add(rival)
                .size(450, 34)
                .pad(4)
                .row();

            cantidad++;
        }

        if (cantidad == 0) {
            jugadores.add(new Label(
                t("No hay otros jugadores",
                    "No other players"), skin));
        }

        ScrollPane scroll = new ScrollPane(jugadores);
        scroll.setScrollingDisabled(true, false);

        tabla.add(scroll).size(500, 390).row();

        boton(t("Regresar", "Back"), this::construir);
        pie();
    }

    private void compararCon(String usuario, Estadisticas propias) {

        try {
            Estadisticas rival =
                app.getRepositorio().estadisticas(usuario);

            tabla.clearChildren();
            mensaje.setText("");

            encabezado(t("Comparacion", "Comparison"));

            Table comparacion = new Table();

            comparacion.setBackground(
                skin.newDrawable("pixel", oscuro));

            Label yo = new Label(usuarioActual(), skin);
            yo.setColor(Color.WHITE);

            Label otro = new Label(usuario, skin);
            otro.setColor(Color.WHITE);

            comparacion.add(new Label(
                    t("Estadistica", "Statistic"), skin))
                .size(200, 45);

            comparacion.add(yo).size(200, 45);
            comparacion.add(otro).size(200, 45).row();

            filaComparacion(comparacion,
                t("Intentos", "Attempts"),
                "" + propias.intentos,
                "" + rival.intentos, 0);

            filaComparacion(comparacion,
                t("Victorias", "Wins"),
                "" + propias.victorias,
                "" + rival.victorias,
                Integer.compare(propias.victorias,
                    rival.victorias));

            filaComparacion(comparacion,
                t("Puntos", "Points"),
                "" + propias.puntos,
                "" + rival.puntos,
                Integer.compare(propias.puntos,
                    rival.puntos));

            filaComparacion(comparacion,
                t("Tiempo total", "Total time"),
                formatoTiempo(propias.tiempo),
                formatoTiempo(rival.tiempo), 0);

            tabla.add(comparacion).pad(20).row();

            String resultado;

            if (propias.puntos > rival.puntos) {
                resultado = t("Tienes el mayor puntaje",
                    "You have the highest score");

            } else if (propias.puntos < rival.puntos) {
                resultado = usuario + t(
                    " tiene el mayor puntaje",
                    " has the highest score");

            } else {
                resultado = t("Ambos tienen el mismo puntaje",
                    "Both have the same score");
            }

            Label ganador = new Label(resultado, skin);
            ganador.setColor(Color.WHITE);

            tabla.add(ganador).pad(15).row();

            boton(t("Comparar otro jugador",
                    "Compare another player"),
                () -> pantallaComparacion(propias));

            boton(t("Volver a estadisticas",
                    "Back to statistics"),
                this::construir);

            pie();

        } catch (Exception e) {
            error(e);
        }
    }

    private void filaComparacion(Table tabla,
                                 String nombre,
                                 String propio,
                                 String rival,
                                 int resultado) {

        Label atributo = new Label(nombre, skin);

        Label izquierda = new Label(propio, skin);
        izquierda.setAlignment(Align.center);

        Label derecha = new Label(rival, skin);
        derecha.setAlignment(Align.center);

        if (resultado > 0) {
            izquierda.setColor(verde);
            derecha.setColor(Color.WHITE);

        } else if (resultado < 0) {
            izquierda.setColor(Color.WHITE);
            derecha.setColor(verde);
        }

        tabla.add(atributo).size(200, 55);
        tabla.add(izquierda).size(200, 55);
        tabla.add(derecha).size(200, 55).row();
    }
}
