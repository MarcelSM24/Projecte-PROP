package gestio.enquestes.domini.models;

public class RespostaNumerica extends RespostaAPregunta {

    private int valorEscollit;

    private int max;
    private int min;

    public RespostaNumerica(int valorEscollit, int max, int min) {
        this.valorEscollit = valorEscollit;
        this.max = max;
        this.min = min;
    }

    public void setValorEscollit(int valor) {
        this.valorEscollit = valor;
    }

    public int getValorEscollit() {
        return valorEscollit;
    }

    public int getMax() {
        return max;
    }

    public void setMax(int max) {
        this.max = max;
    }

    public int getMin() {
        return min;
    }

    public void setMin(int min) {
        this.min = min;
    }

    @Override
    public String getTipusResposta() {
        return "NUMERICA";
    }

    @Override
    public Object getValorDeResposta() {
        return valorEscollit;
    }
}