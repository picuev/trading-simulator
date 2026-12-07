package trading.util;

import trading.model.User;

/**
 * Guarda el usuario que inicio sesion, para que todas las pantallas sepan quien es.
 */
public class Session {

    private static User usuarioActual;

    private Session() {
    }

    public static void iniciar(User usuario) {
        usuarioActual = usuario;
    }

    public static User getUsuario() {
        return usuarioActual;
    }

    public static void cerrar() {
        usuarioActual = null;
    }

    public static boolean haySesion() {
        return usuarioActual != null;
    }
}