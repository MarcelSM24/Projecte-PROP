package gestio.enquestes.domini.models;

public abstract class Pregunta {

    // Atributs
    private String enunciatPregunta;
    private Enquesta enquesta;    // Relació amb Enquesta

    // Constructor
    public Pregunta(String enunciatPregunta, Enquesta enquesta) {
        this.enunciatPregunta = enunciatPregunta;
        this.enquesta = enquesta;
    }

    public abstract String getTipusPregunta();

    // Getters i setters
    public String getEnunciatPregunta() {
        return enunciatPregunta;
    }

    public void setEnunciatPregunta(String enunciatPregunta) {
        if (enunciatPregunta == null || enunciatPregunta.isEmpty()) {
            throw new IllegalArgumentException("L'enunciat de la pregunta no pot estar buit.");
        }
        this.enunciatPregunta = enunciatPregunta;
    }

    public Enquesta getEnquesta() {
        return enquesta;
    }

}
