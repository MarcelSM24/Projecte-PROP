package gestio.enquestes.domini.models;

public class RRespostaLliure extends RespostaAPregunta {

    private String contingut;

    public RRespostaLliure(Pregunta pregunta, RespostaAEnquesta respostaAEnquesta, String contingut) {
        super(pregunta, respostaAEnquesta);
        this.contingut = contingut;
    }

    public String getContingut() {
        return contingut;
    }

    public void setContingut(String contingut) {
        this.contingut = contingut;
    }

}

