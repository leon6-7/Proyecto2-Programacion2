package proyecto.modelo.tablero;

public class CalculadorAlcanzables {
    public static boolean[][] calcular(char[][] mapa, int f, int c) {
        boolean[][] v = new boolean[mapa.length][mapa[0].length];
        visitar(mapa, v, f, c);
        return v;
    }

    private static void visitar(char[][] m, boolean[][] v, int f, int c) {
        if (f < 0
                || c < 0
                || f >= m.length
                || c >= m[f].length
                || v[f][c]
                || m[f][c] == '#'
                || m[f][c] == '$'
                || m[f][c] == '*')
            return;
        v[f][c] = true;
        visitar(m, v, f + 1, c);
        visitar(m, v, f - 1, c);
        visitar(m, v, f, c + 1);
        visitar(m, v, f, c - 1);
    }
}
