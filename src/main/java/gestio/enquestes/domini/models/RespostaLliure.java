package gestio.enquestes.domini.models;

public class RespostaLliure extends RespostaAPregunta {

    private String contingut;

    public RespostaLliure(String contingut) {
        this.contingut = contingut;
    }

    public void setContingut(String contingut) {
        this.contingut = contingut;
    }

    public String getContingut() {
        return contingut;
    }

    @Override
    public String getTipusResposta() {
        return "LLIURE";
    }

    @Override
    public Object getValorDeResposta() {
        return contingut;
    }
}