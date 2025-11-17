package gestio.enquestes.domini.models;

/**
 * Implementació de pregunta lliure, on l'usuari pot introduir
 * qualsevol text com a resposta. No conté opcions predefinides.
 *
 * @author Carles Ramon Fortuny
 */
public class PreguntaLliure extends Pregunta {

    /**
     * Constructor de la classe PreguntaLliure.
     *
     * @param enunciatPregunta Enunciat o text de la pregunta.
     * @param enquesta Enquesta a la qual pertany aquesta pregunta.
     */
    public PreguntaLliure(String enunciatPregunta, Enquesta enquesta) {

        super(enunciatPregunta, enquesta);
    }

    /**@return El tipus de pregunta: "PreguntaLliure".*/
    public String getTipusPregunta() {

        return "PreguntaLliure";
    }

}

