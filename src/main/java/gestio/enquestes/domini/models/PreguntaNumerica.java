package gestio.enquestes.domini.models;

public class PreguntaNumerica extends Pregunta {

    private int valorMin;
    private int valorMax;

    public PreguntaNumerica(String enunciatPregunta, Enquesta enquesta, int valorMin, int valorMax) {
        super(enunciatPregunta, enquesta);
        this.valorMin = valorMin;
        this.valorMax = valorMax;
    }

    public String getTipusPregunta() {

        return "PreguntaNumerica";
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
