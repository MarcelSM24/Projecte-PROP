package gestio.enquestes.domini.models;

import java.util.List;

/**
 * Implementació de pregunta numèrica dins d'una enquesta.
 * L'usuari ha d'introduir un valor numèric dins d'un rang definit
 * per un valor mínim i un valor màxim.
 *
 * @author Carles Ramon Fortuny
 */

public class PreguntaNumerica extends Pregunta {

    /** Valor mínim permès per a la resposta. */
    private int valorMin;

    /** Valor màxim permès per a la resposta. */
    private int valorMax;

    /**
     * Constructor de la classe PreguntaNumerica.
     *
     * @param enunciatPregunta Enunciat de la pregunta.
     * @param enquesta         Enquesta a la qual pertany la pregunta.
     * @param valorMin         Valor mínim permès.
     * @param valorMax         Valor màxim permès.
     * @throws IllegalArgumentException si valorMin no és estrictament menor que
     *                                  valorMax.
     */
    public PreguntaNumerica(String enunciatPregunta, Enquesta enquesta, int valorMin, int valorMax) {
        super(enunciatPregunta, enquesta);

        validarRang(valorMin, valorMax);

        this.valorMin = valorMin;
        this.valorMax = valorMax;
    }

    /** @return El tipus de la pregunta: "PreguntaNumerica". */
    public String getTipusPregunta() {
        return "PreguntaNumerica";
    }

    /** @return Valor mínim. */
    public int getValorMin() {
        return valorMin;
    }

    /**
     * Actualitza el valor mínim, assegurant que continua sent
     * estrictament menor que el valor màxim.
     *
     * @param nouValorMin Nou valor mínim.
     * @throws IllegalArgumentException si nouValorMin no és menor que el valor
     *                                  màxim actual.
     */
    public void setValorMin(int nouValorMin) {
        validarRang(nouValorMin, getValorMax());
        this.valorMin = nouValorMin;
    }

    @Override
    public double calcularDistancia(RespostaAPregunta r1, RespostaAPregunta r2) {
        if (r1 == null || r2 == null) {
            return -1.0;
        }

        RespostaNumerica resp1 = (RespostaNumerica) r1;
        RespostaNumerica resp2 = (RespostaNumerica) r2;

        double valor1 = resp1.getValorEscollit();
        double valor2 = resp2.getValorEscollit();

        // Utilitzem els valors min/max de la pregunta, no de la resposta (encara que
        // haurien de coincidir)
        // Per seguretat, utilitzem els de la pregunta que són els definitoris

        if (valorMax == valorMin) {
            return 0.0;
        }

        return Math.abs(valor1 - valor2) / (double) (valorMax - valorMin);
    }

    /** @return Valor màxim. */
    public int getValorMax() {

        return valorMax;
    }

    /**
     * Actualitza el valor màxim, assegurant que continua sent
     * estrictament superior al valor mínim.
     *
     * @param nouValorMax Nou valor màxim.
     * @throws IllegalArgumentException si nouValorMax no és major que el valor
     *                                  mínim actual.
     */
    public void setValorMax(int nouValorMax) {
        validarRang(getValorMin(), nouValorMax);
        this.valorMax = nouValorMax;
    }

    /**
     * Valida que el rang donat sigui correcte.
     * El valor mínim ha de ser estrictament menor que el valor màxim.
     *
     * @param min Valor mínim a validar.
     * @param max Valor màxim a validar.
     * @throws IllegalArgumentException si min és igual o superior a max.
     */
    private void validarRang(int min, int max) {
        if (min >= max) {
package gestio.enquestes.domini.models;

import java.util.List;

/**
 * Implementació de pregunta numèrica dins d'una enquesta.
 * L'usuari ha d'introduir un valor numèric dins d'un rang definit
 * per un valor mínim i un valor màxim.
 *
 * @author Carles Ramon Fortuny
 */

public class PreguntaNumerica extends Pregunta {

    /** Valor mínim permès per a la resposta. */
    private int valorMin;

    /** Valor màxim permès per a la resposta. */
    private int valorMax;

    /**
     * Constructor de la classe PreguntaNumerica.
     *
     * @param enunciatPregunta Enunciat de la pregunta.
     * @param enquesta         Enquesta a la qual pertany la pregunta.
     * @param valorMin         Valor mínim permès.
     * @param valorMax         Valor màxim permès.
     * @throws IllegalArgumentException si valorMin no és estrictament menor que
     *                                  valorMax.
     */
    public PreguntaNumerica(String enunciatPregunta, Enquesta enquesta, int valorMin, int valorMax) {
        super(enunciatPregunta, enquesta);

        validarRang(valorMin, valorMax);

        this.valorMin = valorMin;
        this.valorMax = valorMax;
    }

    /** @return El tipus de la pregunta: "PreguntaNumerica". */
    public String getTipusPregunta() {
        return "PreguntaNumerica";
    }

    /** @return Valor mínim. */
    public int getValorMin() {
        return valorMin;
    }

    /**
     * Actualitza el valor mínim, assegurant que continua sent
     * estrictament menor que el valor màxim.
     *
     * @param nouValorMin Nou valor mínim.
     * @throws IllegalArgumentException si nouValorMin no és menor que el valor
     *                                  màxim actual.
     */
    public void setValorMin(int nouValorMin) {
        validarRang(nouValorMin, getValorMax());
        this.valorMin = nouValorMin;
    }

    @Override
    public double calcularDistancia(RespostaAPregunta r1, RespostaAPregunta r2) {
        if (r1 == null || r2 == null) {
            return -1.0;
        }

        RespostaNumerica resp1 = (RespostaNumerica) r1;
        RespostaNumerica resp2 = (RespostaNumerica) r2;

        double valor1 = resp1.getValorEscollit();
        double valor2 = resp2.getValorEscollit();

        // Utilitzem els valors min/max de la pregunta, no de la resposta (encara que
        // haurien de coincidir)
        // Per seguretat, utilitzem els de la pregunta que són els definitoris

        if (valorMax == valorMin) {
            return 0.0;
        }

        return Math.abs(valor1 - valor2) / (double) (valorMax - valorMin);
    }

    /** @return Valor màxim. */
    public int getValorMax() {

        return valorMax;
    }

    /**
     * Actualitza el valor màxim, assegurant que continua sent
     * estrictament superior al valor mínim.
     *
     * @param nouValorMax Nou valor màxim.
     * @throws IllegalArgumentException si nouValorMax no és major que el valor
     *                                  mínim actual.
     */
    public void setValorMax(int nouValorMax) {
        validarRang(getValorMin(), nouValorMax);
        this.valorMax = nouValorMax;
    }

    /**
     * Valida que el rang donat sigui correcte.
     * El valor mínim ha de ser estrictament menor que el valor màxim.
     *
     * @param min Valor mínim a validar.
     * @param max Valor màxim a validar.
     * @throws IllegalArgumentException si min és igual o superior a max.
     */
    private void validarRang(int min, int max) {
        if (min >= max) {
            throw new IllegalArgumentException(
                    "El valor mínim (" + min + ") ha de ser estrictament inferior al valor màxim (" + max + ").");
        }
    }

    @Override
    public RespostaAPregunta calcularValorRepresentatiu(List<RespostaAPregunta> respostes) {
        if (respostes == null || respostes.isEmpty()) {
            return null;
        }

        double suma = 0;
        int count = 0;
        for (RespostaAPregunta r : respostes) {
            if (r instanceof RespostaNumerica) {
                suma += ((RespostaNumerica) r).getValorEscollit();
                count++;
            }
        }
        double mitjana = count > 0 ? suma / count : 0;
        // Assegurar que el valor està dins del rang (per errors de precisió)
        mitjana = Math.max(getValorMin(), Math.min(getValorMax(), mitjana));
        return new RespostaNumerica(mitjana, getValorMax(), getValorMin());
    }

    @Override
    public boolean esRespostaValida(RespostaAPregunta resposta) {
        return resposta instanceof RespostaNumerica;
    }
}