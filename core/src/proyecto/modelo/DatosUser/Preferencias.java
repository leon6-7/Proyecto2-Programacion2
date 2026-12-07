package proyecto.modelo.DatosUser;

import java.io.Serializable;

public class Preferencias implements Serializable {
    private static final long serialVersionUID = 1L;
    private float volumenMusica = .7f, volumenEfectos = .7f;
    private String pista = "musica/menu.mp3", idioma = "es";
    private boolean mute, musicaActiva = true;
    private int limiteDeshacer = 10;

    public float getVolumenMusica() {
        return volumenMusica;
    }

    public void setVolumenMusica(float v) {
        volumenMusica = Math.max(0, Math.min(1, v));
    }

    public float getVolumenEfectos() {
        return volumenEfectos;
    }

    public void setVolumenEfectos(float v) {
        volumenEfectos = Math.max(0, Math.min(1, v));
    }

    public String getPista() {
        return pista;
    }

    public void setPista(String p) {
        pista = p;
    }

    public String getIdioma() {
        return idioma;
    }

    public void setIdioma(String i) {
        if (!"es".equals(i) && !"en".equals(i))
            throw new IllegalArgumentException();
        idioma = i;
    }

    public boolean isMute() {
        return mute;
    }

    public void setMute(boolean m) {
        mute = m;
    }

    public boolean isMusicaActiva() {
        return musicaActiva;
    }

    public void setMusicaActiva(boolean m) {
        musicaActiva = m;
    }

    public int getLimiteDeshacer() {
        return limiteDeshacer;
    }

    public void setLimiteDeshacer(int n) {
        if (n < 0)
            throw new IllegalArgumentException();
        limiteDeshacer = n;
    }
}
