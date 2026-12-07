package proyecto.servicios;

public class ValidarContrasena {
    public static boolean[] requisitos(String s) {
        boolean[] r = new boolean[5];
        if (s == null)
            return r;
        r[0] = s.length() >= 8;
        for (char c : s.toCharArray()) {
            if (Character.isUpperCase(c))
                r[1] = true;
            if (Character.isLowerCase(c))
                r[2] = true;
            if (Character.isDigit(c))
                r[3] = true;
            if (!Character.isLetterOrDigit(c) && !Character.isWhitespace(c))
                r[4] = true;
        }
        return r;
    }

    public static boolean valida(String s) {
        for (boolean b : requisitos(s))
            if (!b)
                return false;
        return true;
    }
}
