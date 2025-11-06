package gestio.enquestes.domini.models;
import java.util.Arrays;

public class RSeleccioMultiple extends RespostaAPregunta {

    private int numOpcions;
    private int[] opcionsEscollides;

    public RSeleccioMultiple(Pregunta pregunta, RespostaAEnquesta respostaAEnquesta, int numOpcions, int[] opcionsEscollides) {
        super(pregunta, respostaAEnquesta);
        this.numOpcions = numOpcions;
        this.opcionsEscollides = opcionsEscollides;
    }

    public int getNumOpcions() {
        return numOpcions;
    }

    public void setNumOpcions(int numOpcions) {
        this.numOpcions = numOpcions;
    }

    public int[] getOpcionsEscollides() {
        return opcionsEscollides;
    }

    public void setOpcionsEscollides(int[] opcionsEscollides) {
        this.opcionsEscollides = opcionsEscollides;
    }

}

