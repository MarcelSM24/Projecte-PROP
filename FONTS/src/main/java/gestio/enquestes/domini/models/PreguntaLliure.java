package gestio.enquestes.domini.models;

public class PreguntaLliure extends Pregunta {


    public PreguntaLliure(String enunciatPregunta, Enquesta enquesta) {

        super(enunciatPregunta, enquesta);
    }

    public String getTipusPregunta() {

        return "PreguntaLliure";
    }

}

