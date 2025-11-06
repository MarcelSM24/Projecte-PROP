package gestio.enquestes.domini.models;

public class PreguntaSeleccioValor extends Pregunta {

    private int valorMin;
    private int valorMax;

    public PreguntaSeleccioValor(String enunciatPregunta, Enquesta enquesta, int valorMin, int valorMax) {
        super(enunciatPregunta, enquesta);
        this.valorMin = valorMin;
        this.valorMax = valorMax;
    }

    public String getTipusPregunta() {
        return "PreguntaSeleccioValor";
    }

    public int getValorMin() {

        return valorMin;
    }

    public void setValorMin(int valorMin) {

        this.valorMin = valorMin;
    }

    public int getValorMax() {

        return valorMax;
    }

    public void setValorMax(int valorMax) {

        this.valorMax = valorMax;
    }


}
