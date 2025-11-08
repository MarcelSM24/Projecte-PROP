package gestio.enquestes.domini.models;

public class RespostaUnicaNoOrdenada extends RespostaAPregunta {

    private int opcioEscollida;
    // eliminat numero d'opcions, es defineix en pregunta
    public RespostaUnicaNoOrdenada(Pregunta pregunta, RespostaAEnquesta respostaAEnquesta, int opcioEscollida) {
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