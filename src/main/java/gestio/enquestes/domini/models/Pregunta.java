package gestio.enquestes.domini.models;

public class Pregunta {

    // Atributs
    private String enunciatPregunta;
    private Enquesta enquesta;    // Relació amb Enquesta

    // Constructor
    public Pregunta(String enunciatPregunta, Enquesta enquesta) {
        this.enunciatPregunta = enunciatPregunta;
        this.enquesta = enquesta;
    }

    // Getters i setters
    public String getEnunciatPregunta() {
        return enunciatPregunta;
    }

    public void setEnunciatPregunta(String enunciatPregunta) {
        this.enunciatPregunta = enunciatPregunta;
    }

    public Enquesta getEnquesta() {
        return enquesta;
    }

    public void setEnquesta(Enquesta enquesta) {
        this.enquesta = enquesta;
    }

}
