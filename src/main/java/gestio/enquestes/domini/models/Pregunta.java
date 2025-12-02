package gestio.enquestes.domini.models;

import java.util.List;

/**
 * Implementació de la classe abstracta pregunta.
 * Conté l’enunciat de la pregunta i la referència a l'enquesta a la qual
 * pertany.
 *
 * @author Carles Ramon Fortuny
 */

public abstract class Pregunta {

    /** Text que descriu l’enunciat */
    private String enunciatPregunta;

    /** Enquesta a la qual pertany aquesta pregunta. */
    private Enquesta enquesta; // Relació amb Enquesta

    /**
     * Constructor de la classe Pregunta.
     *
     * @param enunciatPregunta Enunciat o text de la pregunta.
     * @param enquesta         Enquesta a la qual pertany la pregunta.
     */
    public Pregunta(String enunciatPregunta, Enquesta enquesta) {
        if (enunciatPregunta == null || enunciatPregunta.isEmpty()) {
            throw new IllegalArgumentException("L'enunciat de la pregunta no pot estar buit.");
        }
        this.enunciatPregunta = enunciatPregunta;
        this.enquesta = enquesta;
    }

    /**
     * Retorna el tipus concret de la pregunta.
     *
     * @return Tipus de pregunta en format text.
     */
    public abstract String getTipusPregunta();

    /** @return Enunciat de la pregunta. */
    public String getEnunciatPregunta() {
        return enunciatPregunta;
    }

    /**
     * Modifica l’enunciat de la pregunta.
     *
     * @param enunciatPregunta Nou enunciat de la pregunta.
     * @throws IllegalArgumentException si l’enunciat és nul o buit.
     */
    public void setEnunciatPregunta(String enunciatPregunta) {
        if (enunciatPregunta == null || enunciatPregunta.isEmpty()) {
            throw new IllegalArgumentException("L'enunciat de la pregunta no pot estar buit.");
        }
        this.enunciatPregunta = enunciatPregunta;
    }

    /** @return Enquesta associada. */
    public Enquesta getEnquesta() {
        return enquesta;
    }

    /**
     * Calcula la distància normalitzada entre dues respostes d'aquesta pregunta.
     * 
     * @param r1 Primera resposta
     * @param r2 Segona resposta
     * @return Distància normalitzada [0,1], o -1.0 si alguna resposta és
     *         null/faltant
     */
    public abstract double calcularDistancia(RespostaAPregunta r1, RespostaAPregunta r2);

    /**
     * Calcula el valor representatiu (centroide) d'un conjunt de respostes a
     * aquesta pregunta.
     * 
     * @param respostes Llista de respostes
     * @return Resposta que representa el centre del conjunt
     */
    public abstract RespostaAPregunta calcularValorRepresentatiu(List<RespostaAPregunta> respostes);

    /**
     * Comprova si una resposta és vàlida per a aquest tipus de pregunta.
     *
     * @param resposta Resposta a validar.
     * @return true si la resposta és del tipus correcte, false altrament.
     */
    public abstract boolean esRespostaValida(RespostaAPregunta resposta);

}
