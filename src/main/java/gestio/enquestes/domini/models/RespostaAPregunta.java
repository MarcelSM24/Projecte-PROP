package gestio.enquestes.domini.models;

public class RespostaAPregunta {

    //Atributs bàsics
    private Pregunta pregunta;
    private RespostaAEnquesta respostaAEnquesta;

    // Constructor
    public RespostaAPregunta(Pregunta pregunta, RespostaAEnquesta respostaAEnquesta) {
        this.pregunta = pregunta;
        this.respostaAEnquesta = respostaAEnquesta;
    }

    // Getters i setters
    public Pregunta getPregunta() {
        return pregunta;
    }

    public void setPregunta(Pregunta pregunta) {
        this.pregunta = pregunta;
    }

    public RespostaAEnquesta getRespostaAEnquesta() {
        return respostaAEnquesta;
    }

    public void setRespostaAEnquesta(RespostaAEnquesta respostaAEnquesta) {
        this.respostaAEnquesta = respostaAEnquesta;
    }


}

