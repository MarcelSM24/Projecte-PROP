package gestio.enquestes.domini.models;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Implementació de pregunta d'elecció única en què les opcions estan ordenades
 * i aquest ordre té significat. L'usuari ha de seleccionar una única resposta
 * entre les opcions proporcionades en un ordre determinat.
 *
 * @author Carles Ramon Fortuny
 */
public class PreguntaUnicaOrdenada extends Pregunta {

    /** Nombre total d'opcions disponibles. */
    private int numOpcions;

    /** Llista d'opcions ordenades per a la pregunta. */
    private List<String> opcions;

    /**
     * Constructor de la classe PreguntaUnicaOrdenada.
     *
     * @param enunciatPregunta Enunciat de la pregunta.
     * @param enquesta         Enquesta associada.
     * @param opcions          Llista d'opcions ordenades.
     * @throws IllegalArgumentException si la llista d'opcions és nul·la o buida.
     */
    public PreguntaUnicaOrdenada(String enunciatPregunta, Enquesta enquesta, List<String> opcions) {
        super(enunciatPregunta, enquesta);
        if (opcions == null || opcions.isEmpty()) {
            throw new IllegalArgumentException("La llista d'opcions no pot ser nul·la ni buida.");
        }
        this.opcions = opcions;
        this.numOpcions = opcions.size();
    }

    /** @return El tipus de la pregunta: "PreguntaUnicaOrdenada". */
    public String getTipusPregunta() {
        return "PreguntaUnicaOrdenada";
    }

    /** @return Nombre total d'opcions. */
    public int getNumOpcions() {
        return numOpcions;
    }

    /** @return Llista d'opcions. */
    public List<String> getOpcions() {
        return opcions;
    }


    /**
     * Calcula la distància normalitzada entre dues respostes d'elecció única.
     *
     * @param r1 La primera resposta d'elecció única ordenada.
     * @param r2 La segona resposta d'elecció única ordenada.
     * @return La distància normalitzada entre 0.0 i 1.0. Retorna -1.0 si alguna entrada és nul·la.
     */
    @Override
    public double calcularDistancia(RespostaAPregunta r1, RespostaAPregunta r2) {
        if (r1 == null || r2 == null) {
            return -1.0;
        }

        RespostaUnicaOrdenada resp1 = (RespostaUnicaOrdenada) r1;
        RespostaUnicaOrdenada resp2 = (RespostaUnicaOrdenada) r2;

        int index1 = resp1.getOpcioEscollida();
        int index2 = resp2.getOpcioEscollida();
        int numOpcions = getOpcions().size();

        if (numOpcions <= 1) {
            return 0.0;
        }

        return Math.abs(index1 - index2) / (double) (numOpcions - 1);
    }

    /**
     * Actualitza la llista d'opcions i el nombre d'opcions.
     *
     * @param opcions Nova llista d'opcions ordenades.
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
     * @return La RespostaUnicaOrdenada amb les opcions més freqüents.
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
