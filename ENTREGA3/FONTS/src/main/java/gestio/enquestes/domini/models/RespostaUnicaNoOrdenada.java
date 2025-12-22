package gestio.enquestes.domini.models;

/**
 * Implementació de resposta d'elecció única en què les opcions no tenen un ordre rellevant.
 * La resposta consisteix en la selecció d'una única opció entre diverses opcions
 * disponibles sense un ordre rellevant.
 *
 * @author Carles Ramon Fortuny
 */
public class RespostaUnicaNoOrdenada extends RespostaAPregunta {

    /** Índex de l'opció escollida per l'usuari. */
    private int opcioEscollida;

    /**
     * Constructor de la classe RespostaUnicaNoOrdenada.
     *
     * @param opcioEscollida Índex de l'opció seleccionada.
     */
    public RespostaUnicaNoOrdenada(int opcioEscollida) {
        this.opcioEscollida = opcioEscollida;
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

    /** @return Índex de l'opció seleccionada (alias de getOpcioEscollida). */
    public int getIndex() {
        return opcioEscollida;
    }

    /**@return Índex de l'opció seleccionada com a Object.*/
    @Override
    public Object getValorDeResposta() {

        return opcioEscollida;
    }
}