package gestio.enquestes.domini.models;

import java.util.ArrayList;
import java.util.List;

public class RespostaConjuntsNoOrdenada extends RespostaAPregunta {

    // L'atribut és una llista (array) segons el UML
    private List<Integer> opcionsEscollides;

    public RespostaConjuntsNoOrdenada(List<Integer> opcionsEscollides) {
        this.opcionsEscollides = opcionsEscollides;
    }

    public void setOpcionsEscollides(List<Integer> opcions) {
        if (opcions != null) {
            // Es fa una còpia per evitar modificacions externes
            this.opcionsEscollides = new ArrayList<>(opcions);
        } else {
            this.opcionsEscollides = new ArrayList<>();
        }
    }

    public List<Integer> getOpcionsEscollides() {
        return opcionsEscollides;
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