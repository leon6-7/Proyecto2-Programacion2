package proyecto.excepciones;

public class UsuarioExistenteException extends JuegoException {
    public UsuarioExistenteException(String mensaje) {
        super(mensaje);
    }
}
