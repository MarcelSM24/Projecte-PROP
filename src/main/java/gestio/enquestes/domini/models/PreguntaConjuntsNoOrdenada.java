package gestio.enquestes.domini.models;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Implementació de pregunta de selecció múltiple en què l’ordre de les opcions
 * no és rellevant. La pregunta conté una llista d'opcions i el nombre total
 * d’aquestes.
 *
 * @author Carles Ramon Fortuny
 */

public class PreguntaConjuntsNoOrdenada extends Pregunta {

    /** Nombre total d'opcions disponibles. */
    private int numOpcions;

    /** Llista d'opcions que l'usuari pot seleccionar. */
    private List<String> opcions;

    /**
     * Constructor de la classe PreguntaConjuntsNoOrdenada.
     *
     * @param enunciatPregunta Enunciat de la pregunta.
     * @param enquesta         Enquesta a la qual pertany la pregunta.
     * @param opcions          Llista d'opcions disponibles.
     */
    public PreguntaConjuntsNoOrdenada(String enunciatPregunta, Enquesta enquesta, List<String> opcions) {
        super(enunciatPregunta, enquesta);
        this.opcions = opcions;
        this.numOpcions = opcions.size();
    }

    /** @return El tipus de la pregunta: "PreguntaConjuntsNoOrdenada". */
    public String getTipusPregunta() {
        return "PreguntaConjuntsNoOrdenada";
    }

    /** @return Nombre d'opcions que te la pregunta. */
    public int getNumOpcions() {
        return numOpcions;
    }

    /** @return Llista d'opcions de la pregunta. */
    public List<String> getOpcions() {
        return opcions;
    }


    /**
     * Calcula la distància entre dues respostes de conjunts no ordenats.
     *
     * @param r1 La primera resposta.
     * @param r2 La segona resposta.
     * @return La Distància, valor entre 0.0 i 1.0. Retorna -1.0 si alguna entrada és null.
     */
    @Override
    public double calcularDistancia(RespostaAPregunta r1, RespostaAPregunta r2) {
        if (r1 == null || r2 == null) {
            return -1.0;
        }

        RespostaConjuntsNoOrdenada resp1 = (RespostaConjuntsNoOrdenada) r1;
        RespostaConjuntsNoOrdenada resp2 = (RespostaConjuntsNoOrdenada) r2;

        Set<Integer> set1 = new HashSet<>(resp1.getOpcionsEscollides());
        Set<Integer> set2 = new HashSet<>(resp2.getOpcionsEscollides());

        if (set1.isEmpty() && set2.isEmpty()) {
            return 0.0;
        }

        int interseccio = 0;
        for (Integer i : set1) {
            if (set2.contains(i)) {
                interseccio++;
            }
        }

        int unio = set1.size() + set2.size() - interseccio;

        if (unio == 0)
            return 0.0;

        return 1.0 - ((double) interseccio / unio);
    }

    /**
     * Modifica la llista d'opcions actual per una de nova i actualitza el nombre
     * d'opcions.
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
     * Calcula el valor representatiu d'una llista de respostes de conjunts no ordenats.
     *
     * @param respostes Llista de respostes a analitzar.
     * @return Una nova RespostaConjuntsNoOrdenada amb les opcions més freqüents.
     * Si la llista és buida, retorna una resposta sense opcions.
     */
    @Override
    public RespostaAPregunta calcularValorRepresentatiu(List<RespostaAPregunta> respostes) {
        if (respostes == null || respostes.isEmpty()) {
            return new RespostaConjuntsNoOrdenada(new ArrayList<>(), getNumOpcions());
        }

        Map<Integer, Integer> frequencies = new HashMap<>();
        int totalRespostes = 0;

        for (RespostaAPregunta r : respostes) {
            if (r instanceof RespostaConjuntsNoOrdenada) {
                List<Integer> opcions = ((RespostaConjuntsNoOrdenada) r).getOpcionsEscollides();
                for (Integer opcio : opcions) {
                    frequencies.put(opcio, frequencies.getOrDefault(opcio, 0) + 1);
                }
                totalRespostes++;
            }
        }

        double tau = 0.5 * totalRespostes;
        List<Integer> opcionsCentroide = new ArrayList<>();

        for (Map.Entry<Integer, Integer> entry : frequencies.entrySet()) {
            if (entry.getValue() > tau) {
                opcionsCentroide.add(entry.getKey());
            }
        }

        Collections.sort(opcionsCentroide);

        return new RespostaConjuntsNoOrdenada(opcionsCentroide, getNumOpcions());
    }
}
