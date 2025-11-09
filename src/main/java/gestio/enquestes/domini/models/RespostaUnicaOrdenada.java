package gestio.enquestes.domini.models;

public class RespostaUnicaOrdenada extends RespostaAPregunta {

    private int opcioEscollida;

    public RespostaUnicaOrdenada(int opcioEscollida) {
        this.opcioEscollida = opcioEscollida;
    }

    public void setOpcioEscollida(int opcioEscollida) {
        this.opcioEscollida = opcioEscollida;
    }

    public int getOpcioEscollida() {
        return opcioEscollida;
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