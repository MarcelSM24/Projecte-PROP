package gestio.enquestes.domini.models;

import java.util.List;

public class PreguntaUnicaOrdenada extends Pregunta {

    private int numOpcions;
    private List<String> opcions;

    public PreguntaUnicaOrdenada(String enunciatPregunta, Enquesta enquesta, List<String> opcions) {
        super(enunciatPregunta, enquesta);
        this.opcions = opcions;
        this.numOpcions = opcions.size();
    }

    public String getTipusPregunta() {
        return "PreguntaUnicaOrdenada";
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
