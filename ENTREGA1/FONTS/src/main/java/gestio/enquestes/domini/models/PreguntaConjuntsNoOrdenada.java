package gestio.enquestes.domini.models;

import java.util.List;

/**
 * Implementació de pregunta de selecció múltiple en què l’ordre de les opcions
 * no és rellevant. La pregunta conté una llista d'opcions i el nombre total
 * d’aquestes.
 *
 * @author Carles Ramon Fortuny
 */

public class PreguntaConjuntsNoOrdenada extends Pregunta {

    /**Nombre total d'opcions disponibles.*/
    private int numOpcions;

    /**Llista d'opcions que l'usuari pot seleccionar.*/
    private List<String> opcions;

    /**
     * Constructor de la classe PreguntaConjuntsNoOrdenada.
     *
     * @param enunciatPregunta Enunciat de la pregunta.
     * @param enquesta Enquesta a la qual pertany la pregunta.
     * @param opcions Llista d'opcions disponibles.
     */
    public PreguntaConjuntsNoOrdenada(String enunciatPregunta, Enquesta enquesta, List<String> opcions) {
        super(enunciatPregunta, enquesta);
        this.opcions = opcions;
        this.numOpcions = opcions.size();
    }

    /**@return El tipus de la pregunta: "PreguntaConjuntsNoOrdenada".*/
    public String getTipusPregunta() {
        return "PreguntaConjuntsNoOrdenada";
    }

    /**@return Nombre d'opcions que te la pregunta.*/
    public int getNumOpcions() {
        return numOpcions;
    }

    /**@return Llista d'opcions de la pregunta.*/
    public List<String> getOpcions() {
        return opcions;
    }

    /**
     * Modifica la llista d'opcions actual per una de nova i actualitza el nombre d'opcions.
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


}
