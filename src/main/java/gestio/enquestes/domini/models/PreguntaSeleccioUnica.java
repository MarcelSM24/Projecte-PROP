package gestio.enquestes.domini.models;

import java.util.List;

public class PreguntaSeleccioUnica extends Pregunta {

    private List<String> opcions;
    private int numOpcions;

    public PreguntaSeleccioUnica(String enunciatPregunta, Enquesta enquesta, List<String> opcions) {
        super(enunciatPregunta, enquesta);
        this.opcions = opcions;
        this.numOpcions = opcions.size();
    }

    public String getTipusPregunta() {
        return "PreguntaSeleccioUnica";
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
