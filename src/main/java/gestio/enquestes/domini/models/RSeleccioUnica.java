package gestio.enquestes.domini.models;

public class RSeleccioUnica extends RespostaAPregunta {

    private int numOpcions;
    private int opcioEscollida;

    public RSeleccioUnica(Pregunta pregunta, RespostaAEnquesta respostaAEnquesta, int numOpcions, int opcioEscollida) {
        super(pregunta, respostaAEnquesta);
        this.numOpcions = numOpcions;
        this.opcioEscollida = opcioEscollida;
    }

    public int getNumOpcions() {
        return numOpcions;
    }

    public void setNumOpcions(int numOpcions) {
        this.numOpcions = numOpcions;
    }

    public int getOpcioEscollida() {
        return opcioEscollida;
    }

    public void setOpcioEscollida(int opcioEscollida) {
        this.opcioEscollida = opcioEscollida;
    }

}

