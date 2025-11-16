package gestio.enquestes.domini.models;

public class RespostaNumerica extends RespostaAPregunta {

    private int valorEscollit;
    private int max;
    private int min;

    public RespostaNumerica(int valorEscollit, int max, int min) {
        this.max = max;
        this.min = min;
        if (valorEscollit < min || valorEscollit > max) {
            throw new IllegalArgumentException(
                    String.format("El valor escollit (%d) ha d'estar entre %d i %d.", valorEscollit, min, max)
            );
        }

        this.valorEscollit = valorEscollit;
    }

    public void setValorEscollit(int valor) {
        if (valor < min || valor > max) {
            throw new IllegalArgumentException(
                    String.format("El valor escollit (%d) ha d'estar entre %d i %d.", valor, min, max)
            );
        }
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
    public Object getValorDeResposta() {
        return valorEscollit;
    }
}