package proyecto.Persistencia;

import java.io.File;
import java.util.*;

import proyecto.modelo.DatosUser.*;

public class ServicioRanking {
    public static List<String> top(RepositorioDatos r) {
        List<Usuario> usuarios = new ArrayList<>();
        recorrer(r.getRaiz(), usuarios);
        Map<String, Integer> puntos = new HashMap<>();
        for (Usuario u : usuarios)
            try {
                puntos.put(u.getUsuario(), r.estadisticas(u.getUsuario()).puntos);
            } catch (Exception e) {
                puntos.put(u.getUsuario(), 0);
            }
        usuarios.sort((a, b) -> Integer.compare(puntos.get(b.getUsuario()), puntos.get(a.getUsuario())));
        List<String> lista = new ArrayList<>();
        for (int i = 0; i < Math.min(10, usuarios.size()); i++) {
            Usuario u = usuarios.get(i);
            lista.add((i + 1) + ". " + u.getUsuario() + " - " + puntos.get(u.getUsuario()));
        }
        return lista;
    }

    private static void recorrer(File f, List<Usuario> u) {
        if (java.nio.file.Files.isSymbolicLink(f.toPath()))
            return;
        if (f.isDirectory()) {
            File[] hijos = f.listFiles();
            if (hijos != null)
                for (File h : hijos)
                    recorrer(h, u);
        } else if (f.getName().equals("perfil.dat"))
            try {
                u.add(new GestorArchivos().leer(f, Usuario.class));
            } catch (Exception e) {}
    }
}
