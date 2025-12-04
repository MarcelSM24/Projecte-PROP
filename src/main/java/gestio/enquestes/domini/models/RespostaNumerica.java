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
    private int valorEscollit;

    /** Valor màxim permès per la resposta. */
    private int max;

    /** Valor mínim permès per la resposta. */
    private int min;

    /**
     * Constructor de la classe RespostaNumerica.
     *
     * @param valorEscollit Valor numèric escollit per l'usuari.
     * @param max Valor màxim permès.
     * @param min Valor mínim permès.
     * @throws IllegalArgumentException si el valorEscollit no està dins del rang [min, max].
     */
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

    // java
    /**
     * Overloaded constructor that accepts a double value, clamps it to [valorMin, valorMax],
     * rounds to nearest int and delegates to the existing int-based constructor.
     *
     * @param valorEscollit chosen value as double
     * @param valorMax maximum allowed value
     * @param valorMin minimum allowed value
     */
    public RespostaNumerica(double valorEscollit, int valorMax, int valorMin) {
        this((int) Math.round(Math.max(valorMin, Math.min(valorMax, valorEscollit))), valorMax, valorMin);
    }

    /**
     * Modifica el valor escollit per l'usuari.
     *
     * @param valor Nou valor escollit.
     * @throws IllegalArgumentException si el valor no està dins del rang [min, max].
     */
    public void setValorEscollit(int valor) {
        if (valor < min || valor > max) {
            throw new IllegalArgumentException(
                    String.format("El valor escollit (%d) ha d'estar entre %d i %d.", valor, min, max)
            );
        }
        this.valorEscollit = valor;
    }

    /** @return Valor escollit per l'usuari. */
    public int getValorEscollit() {

        return valorEscollit;
    }

    /** @return Valor màxim permès. */
    public int getMax() {

        return max;
    }

    /** @return Valor mínim permès. */
    public int getMin() {

        return min;
    }

    /** @return Valor escollit per l'usuari (alias de getValorEscollit). */
    public int getValor() {
        return valorEscollit;
    }

    /**@return Valor escollit per l'usuari com a Object.*/
    @Override
    public Object getValorDeResposta() {

        return valorEscollit;
    }
}