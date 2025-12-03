package gestio.enquestes.domini.models;

/**
     *                                  max].
     */
    public void setValorEscollit(double valor) {
        if (valor < min || valor > max) {
            throw new IllegalArgumentException(
                    String.format("El valor escollit (%f) ha d'estar entre %d i %d.", valor, min, max));
        }
        this.valorEscollit = valor;
    }

    /** @return Valor escollit per l'usuari. */
    public double getValorEscollit() {
        return valorEscollit;
    }

    /** @return Valor escollit per l'usuari (alias). */
    public double getValor() {
        return valorEscollit;
    }

    /** @return Valor màxim permès. */
    public int getMax() {
        return max;
    }

    /** @return Valor mínim permès. */
    public int getMin() {
        return min;
    }

    /** @return Valor escollit per l'usuari com a Object. */
    @Override
    public Object getValorDeResposta() {
        return valorEscollit;
    }
}