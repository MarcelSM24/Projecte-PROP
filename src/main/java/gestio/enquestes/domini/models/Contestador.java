package gestio.enquestes.domini.models;

import java.util.*;

/**
 * Classe que representa un usuari amb rol de Contestador.
 * 
 * Responsabilitats:
 * - Estendre la funcionalitat base d'Usuari amb atributs específics de
 * participació.
 * - Mantenir el registre d'enquestes contestades.
 * - Emmagatzemar la llista de respostes realitzades per aquest usuari.
 * 
 * Hereta de la classe abstracta Usuari.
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

    /**
     * Obté el nombre total d'enquestes contestades per l'usuari.
     * 
     * @return El nombre d'enquestes contestades.
     */
    public int getEnquestesContestades() {
        return enquestesContestades;
    }

    /**
     * Incrementa en una unitat el comptador d'enquestes contestades.
     */
    public void incrementarEnquestesContestades() {
        this.enquestesContestades++;
    }

    /**
     * Obté la llista de respostes realitzades per l'usuari.
     * 
     * @return La llista de respostes.
     */
    public List<RespostaAEnquesta> getRespostes() {
        return respostes;
    }

    /**
     * Afegeix una nova resposta a la llista de respostes de l'usuari.
     * 
     * @param resposta La nova resposta a afegir.
     */
    public void afegirResposta(RespostaAEnquesta resposta) {
        this.respostes.add(resposta);
    }
}
