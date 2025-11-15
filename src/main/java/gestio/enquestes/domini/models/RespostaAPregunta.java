package gestio.enquestes.domini.models;

/**
 * Implementació de la classe abstracta que representa la resposta.
 * Aquesta classe serveix com a base per a totes les respostes dins
 * del sistema d'enquestes.
 *
 * @author Carles Ramon Fortuny
 */

public abstract class RespostaAPregunta {

    /**Constructor per defecte de la classe RespostaAPregunta.*/
    public RespostaAPregunta() {
    }

    /**@return Valor de la resposta com a Object.*/
    public abstract Object getValorDeResposta();
}