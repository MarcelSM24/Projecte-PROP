package gestio.enquestes.domini.models;

import java.util.*;

public class Contestador extends Usuari{

    //Atributs
    private int enquestesContestades;
    private List<RespostaAEnquesta> respostes;

    //constructora
    public Contestador(String idUsuari, String nom, String email, String password) {
        super(idUsuari, nom, email, password);
        this.enquestesContestades = 0;
        this.respostes = new ArrayList<>();
    }

    //getters i setters
    public int getEnquestesContestades() {return enquestesContestades;}
    public void incrementarEnquestesContestades() {this.enquestesContestades++;}

    public List<RespostaAEnquesta> getRespostes() {return respostes;}
    public void afegirResposta(RespostaAEnquesta resposta) {this.respostes.add(resposta);}
}
