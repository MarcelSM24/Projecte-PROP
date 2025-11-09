package gestio.enquestes.domini.models;

import java.util.ArrayList;
import java.util.List;

public class RespostaConjuntsNoOrdenada extends RespostaAPregunta {

    // L'atribut és una llista (array) segons el UML
    private List<Integer> opcionsEscollides;

    private int numOpcions;

    public RespostaConjuntsNoOrdenada(List<Integer> opcionsEscollides, int numOpcions) {

        this.opcionsEscollides = opcionsEscollides;
        this.numOpcions = numOpcions;
    }

    public void setOpcionsEscollides(List<Integer> opcions, int numOpcions) {
        if (opcions != null) {
            // Es fa una còpia per evitar modificacions externes
            this.opcionsEscollides = new ArrayList<>(opcions);
        } else {
            this.opcionsEscollides = new ArrayList<>();
        }
        this.numOpcions = numOpcions;
    }

    public List<Integer> getOpcionsEscollides() {
        return opcionsEscollides;
    }

    public void setNumOpcions(int numOpcions) {
        this.numOpcions = numOpcions;
    }

    public int getNumOpcions() {
        return numOpcions;
    }

    @Override
    public String getTipusResposta() {
        return "CONJUNT_NO_ORDENAT";
    }

    @Override
    public Object getValorDeResposta() {
        return opcionsEscollides;
    }
}