package gestio.enquestes.domini.models;

public class RespostaUnicaNoOrdenada extends RespostaAPregunta {

    private int opcioEscollida;

    public RespostaUnicaNoOrdenada(int opcioEscollida) {
        this.opcioEscollida = opcioEscollida;
    }

    public void setOpcioEscollida(int opcioEscollida) {
        this.opcioEscollida = opcioEscollida;
    }

    public int getOpcioEscollida() {
        return opcioEscollida;
    }

    @Override
    public Object getValorDeResposta() {
        return opcioEscollida;
    }
}