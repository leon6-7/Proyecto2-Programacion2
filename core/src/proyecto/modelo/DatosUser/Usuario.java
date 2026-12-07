package proyecto.modelo.DatosUser;

import java.io.Serializable;
import java.util.Calendar;

public class Usuario implements Serializable {
    private static final long serialVersionUID = 1L;
    private final String usuario;
    private String hash, nombre, avatar = "texturas/jugador.png";
    private final Calendar registro = Calendar.getInstance();
    private Calendar ultimaSesion = Calendar.getInstance();

    public Usuario(String usuario, String hash, String nombre) {
        this.usuario = usuario;
        this.hash = hash;
        this.nombre = nombre;
    }

    public String getUsuario() {
        return usuario;
    }

    public String getHash() {
        return hash;
    }

    public void setHash(String hash) {
        this.hash = hash;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
            this.nombre = nombre;
    }

    public String getAvatar() {
        return avatar;
    }

    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }

    public Calendar getRegistro() {
        return (Calendar) registro.clone();
    }

    public Calendar getUltimaSesion() {
        return (Calendar) ultimaSesion.clone();
    }

    public void actualizarSesion() {
        ultimaSesion = Calendar.getInstance();
    }
}
