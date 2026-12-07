package proyecto.servicios;

public class GestorIdioma {
    public static String texto(boolean ingles, String es, String en) {
        return ingles ? en : es;
    }
}
