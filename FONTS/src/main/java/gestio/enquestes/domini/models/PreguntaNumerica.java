package gestio.enquestes.domini.models;

public class PreguntaNumerica extends Pregunta {

    private int valorMin;
    private int valorMax;

    public PreguntaNumerica(String enunciatPregunta, Enquesta enquesta, int valorMin, int valorMax) {
        super(enunciatPregunta, enquesta);

        // 💡 1. VALIDACIÓ EN EL CONSTRUCTOR
        validarRang(valorMin, valorMax);

        this.valorMin = valorMin;
        this.valorMax = valorMax;
    }

    public String getTipusPregunta() {
        return "PreguntaNumerica";
    }

    public int getValorMin() {
        return valorMin;
    }

    // 💡 2. VALIDACIÓ EN EL SETTER DE valorMin
    public void setValorMin(int nouValorMin) {
        validarRang(nouValorMin, getValorMax());
        this.valorMin = nouValorMin;
    }

    public int getValorMax() {
        return valorMax;
    }

    // 💡 3. VALIDACIÓ EN EL SETTER DE valorMax
    public void setValorMax(int nouValorMax) {
        validarRang(getValorMin(), nouValorMax);
        this.valorMax = nouValorMax;
    }

    /**
     * Mètode privat per validar la condició: valorMin ha de ser estrictament
     * menor que valorMax. Llença IllegalArgumentException si no es compleix.
     */
    private void validarRang(int min, int max) {
        if (min >= max) {
            throw new IllegalArgumentException(
                    "El valor mínim (" + min + ") ha de ser estrictament inferior al valor màxim (" + max + ")."
            );
        }
    }
}