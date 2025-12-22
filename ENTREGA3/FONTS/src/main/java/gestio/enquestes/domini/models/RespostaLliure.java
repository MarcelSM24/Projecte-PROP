package gestio.enquestes.domini.models;

/**
 * Implementació de resposta lliure.
 * La resposta consisteix en un text lliure introduït per l'usuari.
 *
 * @author Carles Ramon Fortuny
 */
public class RespostaLliure extends RespostaAPregunta {

    /** Contingut textual de la resposta. */
    private String contingut;

    /**
     * Constructor de la classe RespostaLliure.
     *
     * @param contingut Text introduït per l'usuari com a resposta.
     */
    public RespostaLliure(String contingut) {

        this.contingut = contingut;
    }

    /**
     * Modifica el contingut de la resposta.
     *
     * @param contingut Nou text de la resposta.
     */
    public void setContingut(String contingut) {

        this.contingut = contingut;
    }

    /**@return Text de la resposta.*/
    public String getContingut() {

        return contingut;
    }

    /** @return Text de la resposta (alias de getContingut). */
    public String getText() {
        return contingut;
    }

    /**@return Contingut de la resposta com a Object.*/
    @Override
    public Object getValorDeResposta() {

        return contingut;
    }
}