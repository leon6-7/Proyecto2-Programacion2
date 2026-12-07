package proyecto.modelo.juegos;

public abstract class JuegoBase {
    public abstract void iniciar();
    public abstract void actualizar(float delta);
    public abstract char[][] dibujar();
    public abstract boolean verificarVictoria();
}
