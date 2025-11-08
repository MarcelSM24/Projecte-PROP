package gestio.enquestes.domini.models;

public class RespostaUnicaOrdenada extends RespostaAPregunta {

    private int opcioEscollida;
    // eliminat numero d'opcions, es defineix en pregunta
    public RespostaUnicaOrdenada(Pregunta pregunta, RespostaAEnquesta respostaAEnquesta, int opcioEscollida) {
        super(pregunta, respostaAEnquesta);
        this.opcioEscollida = opcioEscollida;
    }

    public int getOpcioEscollida() {

        return opcioEscollida;
    }

    public void setOpcioEscollida(int opcioEscollida) {

        this.opcioEscollida = opcioEscollida;
    }

}

