package gestio.enquestes.domini.models;

import java.util.List;

public class RSeleccioValor extends RespostaAPregunta {
    // eliminat valorMin, es defineix en pregunta
    // eliminat valorMax, es defineix en pregunta
    private int valorEscollit;

    public RSeleccioValor(Pregunta pregunta, RespostaAEnquesta respostaAEnquesta, int valorEscollit) {
        super(pregunta, respostaAEnquesta);
        setValorEscollit(valorEscollit);
    }

    public int getValorEscollit() {
        return valorEscollit;
    }

    public void setValorEscollit(int valorEscollit) {

        PreguntaSeleccioValor p = (PreguntaSeleccioValor) getPregunta();
        int valorMin = p.getValorMin();
        int valorMax = p.getValorMax();

        // Validem que el valor estigui dins del rang permès
        if (valorEscollit < valorMin || valorEscollit > valorMax) {
            throw new IllegalArgumentException(
                    "El valor escollit (" + valorEscollit + ") ha d'estar entre " + valorMin + " i " + valorMax + "."
            );
        }

        this.valorEscollit = valorEscollit;
    }
}
