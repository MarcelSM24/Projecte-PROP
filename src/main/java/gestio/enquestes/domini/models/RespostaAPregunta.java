package gestio.enquestes.domini.models;


public abstract class RespostaAPregunta {


    public RespostaAPregunta() {
    }

    // Mètode abstracte per identificar el tipus de resposta
    public abstract String getTipusResposta();

    public abstract Object getValorDeResposta();
}