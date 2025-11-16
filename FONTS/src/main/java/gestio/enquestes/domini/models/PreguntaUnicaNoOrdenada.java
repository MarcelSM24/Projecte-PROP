package gestio.enquestes.domini.models;

import java.util.List;

public class PreguntaUnicaNoOrdenada extends Pregunta {

    private List<String> opcions;
    private int numOpcions;

    public PreguntaUnicaNoOrdenada(String enunciatPregunta, Enquesta enquesta, List<String> opcions) {
        super(enunciatPregunta, enquesta);
        this.opcions = opcions;
        this.numOpcions = opcions.size();
    }

    public String getTipusPregunta() {
        return "PreguntaUnicaNoOrdenada";
    }

    public int getNumOpcions() {
        return numOpcions;
    }

    public List<String> getOpcions() {
        return opcions;
    }

    public void setOpcions(List<String> opcions) {
        this.opcions = opcions;
        this.numOpcions = opcions.size();
    }


}
