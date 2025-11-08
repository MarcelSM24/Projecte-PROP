package gestio.enquestes.domini.models;
import java.util.List;

public class RespostaConjuntsNoOrdenada extends RespostaAPregunta {

    private List<Integer> opcionsEscollides;
    // eliminat numero d'opcions, es defineix en pregunta
    public RespostaConjuntsNoOrdenada(Pregunta pregunta, RespostaAEnquesta respostaAEnquesta, List<Integer> opcionsEscollides) {
        super(pregunta, respostaAEnquesta);
        setOpcionsEscollides(opcionsEscollides);
    }


    public List<Integer> getOpcionsEscollides() {
        return opcionsEscollides;
    }

    public void setOpcionsEscollides(List<Integer> opcionsEscollides) {
        PreguntaConjuntsNoOrdenada p = (PreguntaConjuntsNoOrdenada) getPregunta();
        int numOpcions = p.getOpcions().size();
        for (int opcio : opcionsEscollides) {
            if (opcio < 0 || opcio >= numOpcions) {
                throw new IllegalArgumentException("Opció fora de rang: " + opcio);
            }
        }
        this.opcionsEscollides = opcionsEscollides;
    }

}

