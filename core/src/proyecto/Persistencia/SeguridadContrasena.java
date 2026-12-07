package proyecto.Persistencia;

import java.security.*;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

public class SeguridadContrasena {
    private static byte[] digest(String clave, byte[] salt) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(salt);
            return md.digest(clave.getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    public static String generar(String clave) {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt) + ":"
                + Base64.getEncoder().encodeToString(digest(clave, salt));
    }

    public static boolean verificar(String clave, String hash) {
        try {
            String[] p = hash.split(":");
            return MessageDigest.isEqual(
                    Base64.getDecoder().decode(p[1]),
                    digest(clave, Base64.getDecoder().decode(p[0])));
        } catch (RuntimeException e) {
            return false;
        }
    }
}
