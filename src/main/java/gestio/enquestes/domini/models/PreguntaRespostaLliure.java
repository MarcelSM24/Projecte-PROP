package gestio.enquestes.domini.models;

public class PreguntaRespostaLliure extends Pregunta {


    public PreguntaRespostaLliure(String enunciatPregunta, Enquesta enquesta) {
        super(enunciatPregunta, enquesta);
    }

    public String getTipusPregunta() {
        return "PreguntaRespostaLliure";
    }

}

