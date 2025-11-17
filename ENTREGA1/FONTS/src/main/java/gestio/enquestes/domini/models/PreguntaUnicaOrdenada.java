package gestio.enquestes.domini.models;

import java.util.List;

/**
 * Implementació de pregunta d'elecció única en què les opcions estan ordenades
 * i aquest ordre té significat. L'usuari ha de seleccionar una única resposta
 * entre les opcions proporcionades en un ordre determinat.
 *
 * @author Carles Ramon Fortuny
 */
public class PreguntaUnicaOrdenada extends Pregunta {

    /**Nombre total d'opcions disponibles.*/
    private int numOpcions;

    /**Llista d'opcions ordenades per a la pregunta.*/
    private List<String> opcions;

    /**
     * Constructor de la classe PreguntaUnicaOrdenada.
     *
     * @param enunciatPregunta Enunciat de la pregunta.
     * @param enquesta Enquesta associada.
     * @param opcions Llista d'opcions ordenades.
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

    /**@return El tipus de la pregunta: "PreguntaUnicaOrdenada".*/
    public String getTipusPregunta() {
        return "PreguntaUnicaOrdenada";
    }

    /**@return Nombre total d'opcions.*/
    public int getNumOpcions() {
        return numOpcions;
    }

    /**@return Llista d'opcions.*/
    public List<String> getOpcions() {
        return opcions;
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


}
