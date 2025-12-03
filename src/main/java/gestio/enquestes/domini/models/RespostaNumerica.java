package gestio.enquestes.domini.models;

/**
 * Implementació de resposta numèrica.
 * La resposta consisteix en un valor numèric dins d'un rang determinat
 * per un valor mínim i un valor màxim.
 *
 * @author Carles Ramon Fortuny
 */
public class RespostaNumerica extends RespostaAPregunta {

    /** Valor numèric escollit per l'usuari. */
    private double valorEscollit;

    /** Valor màxim permès per la resposta. */
    private int max;

    /** Valor mínim permès per la resposta. */
    private int min;

    /**
     * Constructor de la classe RespostaNumerica.
     *
     * @param valorEscollit Valor numèric escollit per l'usuari.
     * @param max           Valor màxim permès.
     * @param min           Valor mínim permès.
     * @throws IllegalArgumentException si el valorEscollit no està dins del rang
     *                                  [min, max].
     */
    public RespostaNumerica(double valorEscollit, int max, int min) {
        this.max = max;
        this.min = min;
        if (valorEscollit < min || valorEscollit > max) {
            throw new IllegalArgumentException(
                    String.format("El valor escollit (%f) ha d'estar entre %d i %d.", valorEscollit, min, max));
        }

        this.valorEscollit = valorEscollit;
    }

    /**
     * Modifica el valor escollit per l'usuari.
     *
     * @param valor Nou valor escollit.
     * @throws IllegalArgumentException si el valor no està dins del rang [min,
     *                                  max].
     */
    public void setValorEscollit(double valor) {
        if (valor < min || valor > max) {
            throw new IllegalArgumentException(
                    String.format("El valor escollit (%f) ha d'estar entre %d i %d.", valor, min, max));
        }
        this.valorEscollit = valor;
    }

    /** @return Valor mínim permès. */
    public int getMin() {
        return min;
    }

    /** @return Valor màxim permès. */
    public int getMax() {
        return max;
    }

    /**
     * Retorna el valor escollit per l'usuari.
     * @return Valor escollit.
     */
    public double getValor() {
        return valorEscollit;
    }

    /** @return Valor escollit per l'usuari com a Object. */
    @Override
    public Object getValorDeResposta() {
        return valorEscollit;
    }
}