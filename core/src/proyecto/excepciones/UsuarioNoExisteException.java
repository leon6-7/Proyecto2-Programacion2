package proyecto.excepciones;

public class UsuarioNoExisteException extends JuegoException {
    public UsuarioNoExisteException(String mensaje) {
        super(mensaje);
    }
}
