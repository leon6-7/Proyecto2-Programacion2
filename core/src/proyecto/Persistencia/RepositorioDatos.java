package proyecto.Persistencia;

import java.io.File;

import proyecto.excepciones.*;
import proyecto.modelo.DatosUser.Usuario;
import proyecto.servicios.ValidarContrasena;
import proyecto.modelo.DatosUser.Partida;
import proyecto.modelo.DatosUser.Preferencias;

public class RepositorioDatos {
    private final File raiz;
    private final GestorArchivos archivos = new GestorArchivos();

    public RepositorioDatos() {
        this(new File("datos"));
    }

    public RepositorioDatos(File raiz) {
        this.raiz = raiz;
    }

    private File carpeta(String u) {
        if (u == null || !u.matches("[a-zA-Z0-9_-]+"))
            throw new IllegalArgumentException("Usuario invalido");
        return new File(raiz, u.toLowerCase(java.util.Locale.ROOT));
    }

    private File perfil(String u) {
        return new File(carpeta(u), "perfil.dat");
    }

    public synchronized Usuario registrar(String u, String nombre, String clave, String confirmar) throws JuegoException {
        if (u == null
                || nombre == null
                || clave == null
                || confirmar == null
                || u.trim().isEmpty()
                || nombre.trim().isEmpty()
                || clave.isEmpty()
                || confirmar.isEmpty())
            throw new CamposVaciosException("Complete los campos");
        if (!u.matches("[a-zA-Z0-9_-]+") || carpeta(u).exists())
            throw new UsuarioExistenteException("Usuario existente o invalido");
        if (!ValidarContrasena.valida(clave))
            throw new ContrasenaDebilException("Contrasena debil");
        if (!clave.equals(confirmar))
            throw new ContrasenaIncorrectaException("Las contrasenas no coinciden");
        Usuario usuario = new Usuario(u, SeguridadContrasena.generar(clave), nombre);
        File dir = carpeta(u);
        if (!dir.mkdirs())
            throw new ArchivoCorruptoException("No se pudo crear usuario");
        try {
            if (!new File(dir, "partidas").mkdir())
                throw new ArchivoCorruptoException("No se pudo crear partidas");
            guardarPreferencias(u, new Preferencias());
            guardarUsuario(usuario);
            guardarEstadisticas(u, new proyecto.modelo.DatosUser.Estadisticas());
        } catch (JuegoException e) {
            archivos.borrarRecursivo(dir);
            throw e;
        }
        return usuario;
    }

    public synchronized Usuario ingresar(String u, String clave) throws JuegoException {
        if (u == null || clave == null || u.trim().isEmpty() || clave.isEmpty())
            throw new CamposVaciosException("Complete los campos");
        if (!u.matches("[a-zA-Z0-9_-]+") || !carpeta(u).exists())
            throw new UsuarioNoExisteException("Usuario inexistente");
        Usuario usuario = archivos.leer(perfil(u), Usuario.class);
        if (!SeguridadContrasena.verificar(clave, usuario.getHash()))
            throw new ContrasenaIncorrectaException("Contrasena incorrecta");
        cargarPreferencias(u);
        listarPartidas(u);
        usuario.actualizarSesion();
        guardarUsuario(usuario);
        return usuario;
    }

    public void guardarUsuario(Usuario u) throws ArchivoCorruptoException {
        archivos.guardar(perfil(u.getUsuario()), u);
    }

    public Preferencias cargarPreferencias(String u) throws ArchivoCorruptoException {
        return archivos.leer(new File(carpeta(u), "preferencias.dat"), Preferencias.class);
    }

    public void guardarPreferencias(String u, Preferencias p) throws ArchivoCorruptoException {
        archivos.guardar(new File(carpeta(u), "preferencias.dat"), p);
    }

    private File partida(String u, int n) {
        if (n < 1 || n > 3)
            throw new IllegalArgumentException();
        return new File(carpeta(u), "partidas/partida" + n + ".dat");
    }

    public synchronized Partida[] listarPartidas(String u) throws ArchivoCorruptoException {
        Partida[] p = new Partida[3];
        for (int i = 0; i < 3; i++) {
            File f = partida(u, i + 1);
            if (f.exists())
                p[i] = archivos.leer(f, Partida.class);
        }
        return p;
    }

    public synchronized Partida nuevaPartida(String u) throws JuegoException {
        Partida[] p = listarPartidas(u);
        for (int i = 0; i < 3; i++)
            if (p[i] == null) {
                Partida nueva = new Partida(i + 1);
                guardarPartida(u, nueva);
                return nueva;
            }
        throw new PartidasLlenasException("Los tres espacios estan ocupados");
    }

    public synchronized void guardarPartida(String u, Partida p) throws ArchivoCorruptoException {
        archivos.guardar(partida(u, p.getEspacio()), p);
    }

    public synchronized void eliminarPartida(String u, int n) throws ArchivoCorruptoException {
        archivos.borrarRecursivo(partida(u, n));
    }

    public proyecto.modelo.DatosUser.Estadisticas estadisticas(String u) throws ArchivoCorruptoException {
        File f = new File(carpeta(u), "estadisticas.dat");
        return f.exists() ? archivos.leer(f, proyecto.modelo.DatosUser.Estadisticas.class)
                : new proyecto.modelo.DatosUser.Estadisticas();
    }

    public void guardarEstadisticas(String u, proyecto.modelo.DatosUser.Estadisticas e) throws ArchivoCorruptoException {
        archivos.guardar(new File(carpeta(u), "estadisticas.dat"), e);
    }

    public File getRaiz() {
        return raiz;
    }
}
