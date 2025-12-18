package gestio.enquestes.domini.models;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Implementació de pregunta d'elecció única en què les opcions no tenen un
 * ordre
 * rellevant. L'usuari només pot seleccionar una única resposta entre les
 * diferents opcions proporcionades.
 *
 * @author Carles Ramon Fortuny
 */
public class PreguntaUnicaNoOrdenada extends Pregunta {

    /** Llista d'opcions disponibles per a la pregunta. */
    private List<String> opcions;

    /** Nombre total d'opcions disponibles. */
    private int numOpcions;

    /**
     * Constructor de la classe PreguntaUnicaNoOrdenada.
     *
     * @param enunciatPregunta Enunciat de la pregunta.
     * @param enquesta         Enquesta a la qual pertany la pregunta.
     * @param opcions          Llista d'opcions disponibles.
     * @throws IllegalArgumentException si la llista d'opcions és nul·la o buida.
     */
    public PreguntaUnicaNoOrdenada(String enunciatPregunta, Enquesta enquesta, List<String> opcions) {
        super(enunciatPregunta, enquesta);
        if (opcions == null || opcions.isEmpty()) {
            throw new IllegalArgumentException("La llista d'opcions no pot ser nul·la ni buida.");
        }
        this.opcions = opcions;
        this.numOpcions = opcions.size();
    }

    /** @return El tipus de la pregunta: "PreguntaUnicaNoOrdenada". */
    public String getTipusPregunta() {
        return "PreguntaUnicaNoOrdenada";
    }

    /** @return Nombre d'opcions. */
    public int getNumOpcions() {
        return numOpcions;
    }

    /** @return Llista d'opcions. */
    public List<String> getOpcions() {
        return opcions;
    }


    /**
     * Calcula la distància entre dues respostes d'elecció única no ordenada.
     *
     * @param r1 La primera resposta d'elecció única.
     * @param r2 La segona resposta d'elecció única.
     * @return La distància entre 0.0 o 1.0. Retorna -1.0 si alguna entrada és nul·la.
     */
    @Override
    public double calcularDistancia(RespostaAPregunta r1, RespostaAPregunta r2) {
        if (r1 == null || r2 == null) {
            return -1.0;
        }

        RespostaUnicaNoOrdenada resp1 = (RespostaUnicaNoOrdenada) r1;
        RespostaUnicaNoOrdenada resp2 = (RespostaUnicaNoOrdenada) r2;

        if (resp1.getOpcioEscollida() == resp2.getOpcioEscollida()) {
            return 0.0;
        }

        return 1.0;
    }

    /**
     * Modifica la llista d'opcions i actualitza el nombre d'opcions.
     *
     * @param opcions Nova llista d'opcions.
     * @throws IllegalArgumentException si la llista és nul·la o buida.
     */
    public void setOpcions(List<String> opcions) {
        if (opcions == null || opcions.isEmpty()) {
            throw new IllegalArgumentException("La llista d'opcions no pot ser nul·la ni buida.");
        }
        this.opcions = opcions;
        this.numOpcions = opcions.size();
    }


    /**
     * Calcula el valor representatiu d'una llista de respostes.
     *
     * @param respostes Llista de respostes a analitzar.
     * @return La RespostaUnicaNoOrdenada amb les opcions més freqüents.
     * Si la llista és buida, retorna una resposta sense opcions.
     */
    @Override
    public RespostaAPregunta calcularValorRepresentatiu(List<RespostaAPregunta> respostes) {
        if (respostes == null || respostes.isEmpty()) {
            return null;
        }

        Map<Object, Integer> frequencies = new HashMap<>();
        RespostaAPregunta moda = null;
        int maxFreq = -1;

        for (RespostaAPregunta r : respostes) {
            Object valor = r.getValorDeResposta();
            frequencies.put(valor, frequencies.getOrDefault(valor, 0) + 1);

            if (frequencies.get(valor) > maxFreq) {
                maxFreq = frequencies.get(valor);
                moda = r;
            }
        }
        return moda;
    }
}
