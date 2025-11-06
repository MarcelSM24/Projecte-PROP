package gestio.enquestes.domini.models;

public class RSeleccioValor extends RespostaAPregunta {
    private int valorMin;
    private int valorMax;
    private int valorEscollit;

    public RSeleccioValor(Pregunta pregunta, int valorMin, int valorMax, int valorEscollit) {
        super(pregunta);
        this.valorMin = valorMin;
        this.valorMax = valorMax;
        this.valorEscollit = valorEscollit;
    }

    public int getValorMin() {
        return valorMin;
    }

    public int getValorMax() {
        return valorMax;
    }

    public int getValorEscollit() {
        return valorEscollit;
    }

    public void setValorEscollit(int valorEscollit) {
        this.valorEscollit = valorEscollit;
    }
}
