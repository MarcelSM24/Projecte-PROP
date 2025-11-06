package gestio.enquestes.domini.models;

public abstract class RespostaAPregunta {

    //Atributs bàsics
    private Pregunta pregunta; //aclarir en el diagrama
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
    public RespostaAEnquesta getRespostaAEnquesta() {
        return respostaAEnquesta;
    }
    /*
    public void setPregunta(Pregunta pregunta) {
        this.pregunta = pregunta;
    }

    public void setRespostaAEnquesta(RespostaAEnquesta respostaAEnquesta) {
        this.respostaAEnquesta = respostaAEnquesta;
    }
    */

}

