package gestio.enquestes.domini.models;

/**

    /**
     * Modifica l'opció escollida per l'usuari.
     *
     * @param opcioEscollida Nou índex de l'opció seleccionada.
     */
    public void setOpcioEscollida(int opcioEscollida) {
        this.opcioEscollida = opcioEscollida;
    }

    /**@return Índex de l'opció seleccionada.*/
    public int getOpcioEscollida() {
        return opcioEscollida;
    }

    /**@return Índex de l'opció seleccionada (alias).*/
    public int getIndex() {
        return opcioEscollida;
    }

    /**@return Índex de l'opció seleccionada com a Object.*/
    @Override
    public Object getValorDeResposta() {
        return opcioEscollida;
    }
}