package gestio.enquestes.domini.models;

import java.util.*;

/**
 * Classe que representa un contestador dins del sistema.
 * Un contestador és un tipus d'usuari que participa en enquestes
 * responent les preguntes plantejades.
 *
 * <p>
 * Inclou atributs específics com el nombre d'enquestes contestades
 * i una llista de respostes aportades.
 * </p>
 *
 * @author Victor Salinas
 */
public class Contestador extends Usuari {

    /** Nombre d'enquestes contestades pel contestador */
    private int enquestesContestades;

    /** Llista de respostes a enquestes aportades pel contestador */
    private List<RespostaAEnquesta> respostes;

    /**
     * Constructora de la classe Contestador. Crea un nou usuari contestador amb els
     * parametres especificats.
     *
     * @param idUsuari ID de l'usuari
     * @param nom      Nom de l'usuari
     * @param email    Email de l'usuari
     * @param password Contrasenya de l'usuari
     */
    public Contestador(String idUsuari, String nom, String email, String password) {
        super(idUsuari, nom, email, password);
        this.enquestesContestades = 0;
        this.respostes = new ArrayList<>();
    }

    // getters i setters de la classe Contestador

    /** @return enquestesContestades */
    public int getEnquestesContestades() {
        return enquestesContestades;
    }

    /** Incrementa en 1 el nombre d'enquestes contestades */
    public void incrementarEnquestesContestades() {
        this.enquestesContestades++;
    }

    /** @return respostes */
    public List<RespostaAEnquesta> getRespostes() {
        return respostes;
    }

    /** @param resposta nova resposta a afegir */
    public void afegirResposta(RespostaAEnquesta resposta) {
        this.respostes.add(resposta);
    }
}
