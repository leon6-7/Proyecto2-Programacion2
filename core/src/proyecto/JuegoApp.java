package proyecto;

import com.badlogic.gdx.*;

import proyecto.modelo.DatosUser.*;
import proyecto.modelo.niveles.*;
import proyecto.modelo.juegos.SokobanJuego;
import proyecto.Persistencia.RepositorioDatos;
import proyecto.servicios.*;
import proyecto.estructuras.PilaNavegacion;
import proyecto.pantallas.*;
import proyecto.excepciones.*;
import proyecto.ui.Formulario;

public class JuegoApp extends Game {
    private final RepositorioDatos repositorio = new RepositorioDatos();
    private final Sesion sesion = Sesion.getInstancia();
    private final PilaNavegacion pila = new PilaNavegacion();
    private GestorRecursos recursos;
    private SokobanJuego juego;
    private final GestorAudio audio = new GestorAudio();
    private final proyecto.hilos.HiloAudio hiloAudio = new proyecto.hilos.HiloAudio();
    private proyecto.hilos.HiloLogica logica;
    private proyecto.hilos.HiloTemporizador reloj;
    private final proyecto.estructuras.ColaMovimientos cola = new proyecto.estructuras.ColaMovimientos();
    private final proyecto.estructuras.ColaMensajes mensajes = new proyecto.estructuras.ColaMensajes();

    public void clic() {
        efecto("clic");
    }

    public GestorAudio getAudio() {
        return audio;
    }

    private void pista(String r) {
        hiloAudio.reproducir(() -> audio.pista(r));
    }

    private void efecto(String r) {
        hiloAudio.reproducir(() -> audio.efecto("sonidos/" + r + ".wav", sesion.getPreferencias()));
    }

    private void detener() {
        if (logica != null)
            logica.interrupt();
        if (reloj != null)
            reloj.interrupt();
        try {
            if (logica != null)
                logica.join();
            if (reloj != null)
                reloj.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        cola.limpiar();
        logica = null;
        reloj = null;
    }

    private void arrancar() {
        logica = new proyecto.hilos.HiloLogica(cola);
        reloj = new proyecto.hilos.HiloTemporizador(juego);
        logica.start();
        reloj.start();
    }

    public RepositorioDatos getRepositorio() {
        return repositorio;
    }

    public Sesion getSesion() {
        return sesion;
    }

    public GestorRecursos getRecursos() {
        return recursos;
    }

    public boolean ingles() {
        return sesion.getPreferencias() != null && "en".equals(sesion.getPreferencias().getIdioma());
    }

    public String error(Exception e) {
        if (!ingles())
            return e.getMessage();
        if (e instanceof CamposVaciosException)
            return "Complete all fields";
        if (e instanceof UsuarioNoExisteException)
            return "User not found";
        if (e instanceof ContrasenaIncorrectaException)
            return "Incorrect password or confirmation";
        if (e instanceof UsuarioExistenteException)
            return "Username already exists or is invalid";
        if (e instanceof ContrasenaDebilException)
            return "Weak password";
        if (e instanceof PartidasLlenasException)
            return "All slots occupied; delete a game first";
        return "Unable to complete operation";
    }

    public void create() {
        recursos = new GestorRecursos();
        recursos.cargar();

        hiloAudio.start();
        pista("musica/menu.mp3");
        abrir(new PantallaLogin(this));
    }

    public void abrir(Screen p) {
        pila.apilar(p);
        setScreen(p);
    }

    public void regresar() {
        if (pila.cantidad() < 2)
            return;
        Screen anterior = pila.desapilar();
        setScreen(pila.actual());
        anterior.dispose();
    }

    private void limpiar() {
        setScreen(null);
        while (!pila.vacia())
            pila.desapilar().dispose();
    }

    public void ingresar(String u, String c) throws JuegoException {
        Usuario usuario = repositorio.ingresar(u, c);
        sesion.iniciar(usuario, repositorio.cargarPreferencias(u));
        pista(sesion.getPreferencias().getPista());
        limpiar();
        abrir(new PantallaMenuPrincipal(this));
    }

    public void guardar() throws JuegoException {
        if (sesion.getUsuario() == null)
            return;
        String u = sesion.getUsuario().getUsuario();
        repositorio.guardarUsuario(sesion.getUsuario());
        repositorio.guardarPreferencias(u, sesion.getPreferencias());
        if (sesion.getPartida() != null)
            repositorio.guardarPartida(u, sesion.getPartida());
    }

    public void cerrarSesion() throws JuegoException {
        guardar();
        sesion.cerrar();
        pista("musica/menu.mp3");
        limpiar();
        abrir(new PantallaLogin(this));
    }

    public void jugar(int n) throws Exception {
        if (!sesion.getPartida().disponible(n))
            return;
        NivelBase nivel = (NivelBase) Class.forName("proyecto.modelo.niveles.Nivel" + n).getDeclaredConstructor().newInstance();
        juego = new SokobanJuego(nivel, sesion.getPreferencias().getLimiteDeshacer());
        arrancar();
        pista(nivel.getPista());
        mostrarJuego();
    }

    private void mostrarJuego() {
        SokobanJuego actual = juego;
        abrir(new PantallaJuego(
                actual,
                recursos,
                sesion.getUsuario().getNombre(),
                sesion.getUsuario().getAvatar(),
                ingles(),
                d -> cola.agregar(() -> {
                    try {
                        actual.mover(d);
                        efecto("acierto");
                    } catch (MovimientoInvalidoException e) {
                        efecto("fallo");
                    }
                }),
                () -> cola.agregar(() -> actual.deshacer()),
                () -> Gdx.app.postRunnable(this::pausa),
                () -> Gdx.app.postRunnable(this::resultado)));
    }

    private void pausa() {
        detener();
        abrir(new MenuPausa(
                this,
                () -> {
                    juego.setPausado(false);
                    arrancar();
                    regresar();
                },
                () -> {
                    juego.reiniciar();
                    arrancar();
                    regresar();
                },
                () -> {
                    try {
                        registrar(false);
                        guardar();
                        regresar();
                        regresar();
                        juego = null;
                        pista(sesion.getPreferencias().getPista());
                    } catch (Exception e) {
                        Gdx.app.error("Save", e.getMessage());
                    }
                }));
    }

    private void registrar(boolean victoria) throws JuegoException {
        int n = juego.getNivel().getNumero();
        long segundos = juego.getNivel().getTiempo() - juego.getTiempo();
        Partida p = sesion.getPartida();
        p.registrarIntento(
                n,
                victoria,
                juego.getPuntaje(),
                victoria ? Math.max(1, 3 - juego.getFallos()) : 0,
                juego.getVidas(),
                segundos);
        String u = sesion.getUsuario().getUsuario();
        Estadisticas e = repositorio.estadisticas(u);
        e.registrar(n, victoria, juego.getPuntaje(), segundos);
        repositorio.guardarEstadisticas(u, e);
    }

    private void resultado() {
        detener();
        boolean v = juego.verificarVictoria();
        int n = juego.getNivel().getNumero();
        String resumen = (ingles() ? "Time / errors / score: " : "Tiempo / fallos / puntaje: ")
                + (juego.getNivel().getTiempo() - juego.getTiempo()) + " / " + juego.getFallos() + " / "
                + juego.getPuntaje();
        try {
            registrar(v);
            guardar();
        } catch (Exception e) {
            resumen += " | " + error(e);
        }
        if (v) {
            efecto("victoria");
            mensajes.agregar(ingles() ? "Level completed" : "Nivel completado");
        }
        regresar();
        juego = null;
        pista(sesion.getPreferencias().getPista());
        abrir(new PantallaResultado(
                this,
                v
                        ? (n == 5 ? (ingles() ? "Game completed" : "Juego completado")
                                : (ingles() ? "Victory" : "Victoria")) : (ingles() ? "Defeat" : "Derrota"),
                resumen,
                this::regresar,
                v ? null : () -> {
                    try {
                        regresar();
                        jugar(n);
                    } catch (Exception e) {
                        Gdx.app.error("Game", e.getMessage());
                    }
                }));
    }

    public String mensaje() {
        return mensajes.tomar();
    }

    public void render() {
        audio.actualizar(Gdx.graphics.getDeltaTime(), sesion.getPreferencias());
        super.render();
    }

    public void dispose() {
        detener();
        hiloAudio.interrupt();
        audio.dispose();
        try {
            guardar();
        } catch (Exception e) {
            Gdx.app.error("Guardado", e.getMessage());
        }
        limpiar();
        if (recursos != null)
            recursos.dispose();
        sesion.cerrar();
    }
}
