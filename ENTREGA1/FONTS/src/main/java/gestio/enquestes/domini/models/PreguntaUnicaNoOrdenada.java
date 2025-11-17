package gestio.enquestes.domini.models;

import java.util.List;

/**
 * Implementació de pregunta d'elecció única en què les opcions no tenen un ordre
 * rellevant. L'usuari només pot seleccionar una única resposta entre les
 * diferents opcions proporcionades.
 *
 * @author Carles Ramon Fortuny
 */
public class PreguntaUnicaNoOrdenada extends Pregunta {

    /**Llista d'opcions disponibles per a la pregunta.*/
    private List<String> opcions;

    /**Nombre total d'opcions disponibles.*/
    private int numOpcions;

    /**
     * Constructor de la classe PreguntaUnicaNoOrdenada.
     *
     * @param enunciatPregunta Enunciat de la pregunta.
     * @param enquesta Enquesta a la qual pertany la pregunta.
     * @param opcions Llista d'opcions disponibles.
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

    /**@return El tipus de la pregunta: "PreguntaUnicaNoOrdenada".*/
    public String getTipusPregunta() {
        return "PreguntaUnicaNoOrdenada";
    }

    /**@return Nombre d'opcions.*/
    public int getNumOpcions() {
        return numOpcions;
    }

    /**@return Llista d'opcions.*/
    public List<String> getOpcions() {
        return opcions;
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


}
