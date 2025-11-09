package gestio.enquestes.domini.models;

public class RespostaUnicaOrdenada extends RespostaAPregunta {

    private int opcioEscollida;

    private int numOpcions;

    public RespostaUnicaOrdenada(int opcioEscollida, int numOpcions) {

        this.opcioEscollida = opcioEscollida;
        this.numOpcions = numOpcions;
    }

    public void setOpcioEscollida(int opcioEscollida) {
        this.opcioEscollida = opcioEscollida;
    }

    public int getOpcioEscollida() {
        return opcioEscollida;
    }

    public int getNumOpcions() {
        return numOpcions;
    }

    public void setNumOpcions(int numOpcions) {
        this.numOpcions = numOpcions;
    }

    @Override
    public String getTipusResposta() {
        return "UNICA_ORDENADA";
    }

    @Override
    public Object getValorDeResposta() {
        return opcioEscollida;
    }
}