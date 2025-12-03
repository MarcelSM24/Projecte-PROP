package gestio.enquestes.domini.models;

/**
 * Implementació de resposta d'elecció única en què les opcions estan ordenades
 * i aquest ordre té significat.
 * La resposta consisteix en la selecció d'una única opció dins d'una llista
 * ordenada d'opcions, on l'ordre té significat.
 *
 * @author Carles Ramon Fortuny
 */
public class RespostaUnicaOrdenada extends RespostaAPregunta {


    /** Índex de l'opció escollida per l'usuari. */
    private int opcioEscollida;

    /** Nombre total d'opcions disponibles a la pregunta. */
    private int numOpcions;

    /**
     * Constructor de la classe RespostaUnicaOrdenada.
     *
     * @param opcioEscollida Índex de l'opció seleccionada.
     * @param numOpcions Nombre total d'opcions disponibles.
     */
    public RespostaUnicaOrdenada(int opcioEscollida, int numOpcions) {

        this.opcioEscollida = opcioEscollida;
        this.numOpcions = numOpcions;
    }

    /**
     * Modifica l'opció escollida per l'usuari.
     *
     * @param opcioEscollida Nou índex de l'opció seleccionada.
     */
    public void setOpcioEscollida(int opcioEscollida) {
        this.opcioEscollida = opcioEscollida;
    }

    /**@return Índex de l'opció seleccionada.*/
    public int getOpcioEscollida() {
        return opcioEscollida;
    }

    /**@return Índex de l'opció seleccionada (alias).*/
    public int getIndex() {
        return opcioEscollida;
    }

    /**@return Nombre total d'opcions disponibles a la pregunta.*/
    public int getNumOpcions() {
        return numOpcions;
    }

    /**
     * Modifica el nombre total d'opcions disponibles.
     *
package gestio.enquestes.domini.models;

/**
 * Implementació de resposta d'elecció única en què les opcions estan ordenades
 * i aquest ordre té significat.
 * La resposta consisteix en la selecció d'una única opció dins d'una llista
 * ordenada d'opcions, on l'ordre té significat.
 *
 * @author Carles Ramon Fortuny
 */
public class RespostaUnicaOrdenada extends RespostaAPregunta {


    /** Índex de l'opció escollida per l'usuari. */
    private int opcioEscollida;

    /** Nombre total d'opcions disponibles a la pregunta. */
    private int numOpcions;

    /**
     * Constructor de la classe RespostaUnicaOrdenada.
     *
     * @param opcioEscollida Índex de l'opció seleccionada.
     * @param numOpcions Nombre total d'opcions disponibles.
     */
    public RespostaUnicaOrdenada(int opcioEscollida, int numOpcions) {

        this.opcioEscollida = opcioEscollida;
        this.numOpcions = numOpcions;
    }

    /**
     * Modifica l'opció escollida per l'usuari.
     *
     * @param opcioEscollida Nou índex de l'opció seleccionada.
     */
    public void setOpcioEscollida(int opcioEscollida) {
        this.opcioEscollida = opcioEscollida;
    }

    /**@return Índex de l'opció seleccionada.*/
    public int getOpcioEscollida() {
        return opcioEscollida;
    }

    /**@return Nombre total d'opcions disponibles a la pregunta.*/
    public int getNumOpcions() {
        return numOpcions;
    }

    /**
     * Modifica el nombre total d'opcions disponibles.
     *
     * @param numOpcions Nou nombre d'opcions.
     */
    public void setNumOpcions(int numOpcions) {
        this.numOpcions = numOpcions;
    }

    /**
     * Retorna l'índex de l'opció escollida.
     * @return Índex de l'opció.
     */
    public int getIndex() {
        return opcioEscollida;
    }

    /**@return Índex de l'opció seleccionada com a Object.*/
    @Override
    public Object getValorDeResposta() {
        return opcioEscollida;
    }
}