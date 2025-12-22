package gestio.enquestes.domini.models;

import java.util.ArrayList;
import java.util.List;

/**
 * Implementació de resposta de selecció múltiple en què l’ordre de les opcions no és rellevant.
 * La resposta consisteix en una selecció de múltiples opcions sense un ordre concret.
 *
 * @author Carles Ramon Fortuny
 */

public class RespostaConjuntsNoOrdenada extends RespostaAPregunta {

    /**
     * Llista d'índexs de les opcions escollides.
     * Els índexs corresponen a les posicions de les opcions a la pregunta.
     */
    private List<Integer> opcionsEscollides;

    /**Nombre total d'opcions disponibles per a la pregunta.*/
    private int numOpcions;

    /**
     * Constructor de la classe RespostaConjuntsNoOrdenada.
     *
     * @param opcionsEscollides Llista amb els índexs de les opcions seleccionades.
     * @param numOpcions Nombre total d'opcions disponibles.
     */
    public RespostaConjuntsNoOrdenada(List<Integer> opcionsEscollides, int numOpcions) {
        if (opcionsEscollides != null) {
            this.opcionsEscollides = new ArrayList<>(opcionsEscollides);
        } else {
            this.opcionsEscollides = new ArrayList<>();
        }
        this.numOpcions = numOpcions;
    }

    /**
     * Actualitza les opcions escollides i el nombre total d'opcions.
     *
     * @param opcions Nova llista amb els índexs de les opcions seleccionades.
     * @param numOpcions Nombre total d'opcions disponibles.
     */
    public void setOpcionsEscollides(List<Integer> opcions, int numOpcions) {
        if (opcions != null) {
            this.opcionsEscollides = new ArrayList<>(opcions);
        } else {
            this.opcionsEscollides = new ArrayList<>();
        }
        this.numOpcions = numOpcions;
    }

    /** @return Llista amb els índexs seleccionats.*/
    public List<Integer> getOpcionsEscollides() {
        return opcionsEscollides;
    }

    /**
     * Actualitza el nombre total d'opcions disponibles.
     *
     * @param numOpcions Nou nombre d'opcions.
     */
    public void setNumOpcions(int numOpcions) {

        this.numOpcions = numOpcions;
    }

    /** @return Nombre total d'opcions.*/
    public int getNumOpcions() {
        return numOpcions;
    }

    /** @return Llista amb els índexs seleccionats (alias de getOpcionsEscollides). */
    public List<Integer> getIndices() {
        return opcionsEscollides;
    }

    /**@return Llista amb els índexs de les opcions seleccionades.*/
    @Override
    public Object getValorDeResposta() {

        return opcionsEscollides;
    }
}