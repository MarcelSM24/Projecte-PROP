package gestio.enquestes.domini.models;

public class RespostaNumerica extends RespostaAPregunta {

    private int valorEscollit;

    public RespostaNumerica(int valorEscollit) {
        this.valorEscollit = valorEscollit;
    }

    public void setValorEscollit(int valor) {
        this.valorEscollit = valor;
    }

    public int getValorEscollit() {
        return valorEscollit;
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