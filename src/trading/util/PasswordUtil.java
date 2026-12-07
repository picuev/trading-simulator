package trading.util;

import java.math.BigInteger;
import java.security.MessageDigest;

public class PasswordUtil {

    public static String hashear(String contrasena) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(contrasena.getBytes("UTF-8"));
            return String.format("%064x", new BigInteger(1, hash));
        } catch (Exception e) {
            throw new RuntimeException("Error al calcular el hash", e);
        }
    }
}