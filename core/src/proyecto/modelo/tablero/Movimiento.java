package proyecto.modelo.tablero;

public class Movimiento {
    public final Direccion direccion;
    public final Posicion origen, destino, cajaOrigen, cajaDestino;

    public Movimiento(Direccion direccion, Posicion origen, Posicion destino,
            Posicion cajaOrigen, Posicion cajaDestino){
        this.direccion = direccion;
        this.origen = origen;
        this.destino = destino;
        this.cajaOrigen = cajaOrigen;
        this.cajaDestino = cajaDestino;
    }

    public boolean empujoCaja() {
        return cajaOrigen != null;
    }
}
