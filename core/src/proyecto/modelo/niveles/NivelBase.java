package proyecto.modelo.niveles;

public abstract class NivelBase {
    private final int numero, cajas, limiteMovimientos, tiempo;
    private final String pista;
    private final String[] mapa;

    protected NivelBase(
            int numero,
            int cajas,
            int limiteMovimientos,
            int tiempo,
            String pista,
            String[] mapa) {
        this.numero = numero;
        this.cajas = cajas;
        this.limiteMovimientos = limiteMovimientos;
        this.tiempo = tiempo;
        this.pista = pista;
        this.mapa = mapa.clone();
    }

    public int getNumero() {
        return numero;
    }

    public int getCajas() {
        return cajas;
    }

    public int getLimiteMovimientos() {
        return limiteMovimientos;
    }

    public int getTiempo() {
        return tiempo;
    }

    public String getPista() {
        return pista;
    }

    public String[] getMapa() {
        return mapa.clone();
    }
}
