package proyecto.servicios;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;

import proyecto.modelo.DatosUser.Preferencias;

public class GestorAudio {
    private Music actual, anterior;
    private String ruta;
    private float progreso;
    private boolean cerrado;

    public void pista(String r) {
        if (cerrado || r.equals(ruta))
            return;
        if (anterior != null)
            anterior.dispose();
        anterior = actual;
        actual = Gdx.audio.newMusic(Gdx.files.internal(r));
        actual.setLooping(true);
        actual.setVolume(0);
        actual.play();
        ruta = r;
        progreso = 0;
    }

    public void actualizar(float delta, Preferencias p) {
        float v = p == null ? .7f : p.isMute() || !p.isMusicaActiva() ? 0 : p.getVolumenMusica();
        progreso = Math.min(1, progreso + delta * 2);
        if (actual != null)
            actual.setVolume(v * progreso);
        if (anterior != null) {
            anterior.setVolume(v * (1 - progreso));
            if (progreso >= 1) {
                anterior.dispose();
                anterior = null;
            }
        }
    }

    public void efecto(String r, Preferencias p) {
        if (cerrado || p == null || p.isMute())
            return;
        Sound s = sonidos.get(r);
        if (s == null) {
            s = Gdx.audio.newSound(Gdx.files.internal(r));
            sonidos.put(r, s);
        }
        s.play(p.getVolumenEfectos());
    }

    private final java.util.HashMap<String, Sound> sonidos = new java.util.HashMap<>();

    public void dispose() {
        cerrado = true;
        if (actual != null)
            actual.dispose();
        if (anterior != null)
            anterior.dispose();
        for (Sound s : sonidos.values())
            s.dispose();
    }
}
