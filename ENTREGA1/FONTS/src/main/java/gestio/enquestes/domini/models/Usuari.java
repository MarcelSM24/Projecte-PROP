package gestio.enquestes.domini.models;

/**
 * Classe abstracta que representa un usuari genèric del sistema.
 * Aquesta classe serveix com a base per a diferents tipus d'usuaris,
 * com ara administradors i contestadors.
 *
 * <p>Inclou atributs comuns com l'identificador, nom, email i contrasenya,
 * així com els getters i setters corresponents.</p>
 *
 * @author Victor Salinas
 */
public abstract class Usuari {

    /** ID de l'usuari */
    private String idUsuari;

    /** Nom de l'usuari */
    private String nom;

    /** Email de l'usuari, que l'identifica */
    private String email;

    /** Contrasenya de l'usuari */
    private String password;

    /**
     * Constructora de la classe Usuari. Crea un nou usuari amb els parametres especificats.
     *
     * @param idUsuari ID de l'usuari
     * @param nom Nom de l'usuari
     * @param email Email de l'usuari
     * @param password Contrasenya de l'usuari
     */
    public Usuari(String idUsuari, String nom, String email, String password) {
        this.idUsuari = idUsuari;
        this.nom = nom;
        this.email = email;
        this.password = password;
    }

    //getters i setters de la classe Usuari

    /** @return idUsuari */
    public String getIdUsuari() {return idUsuari;}

    /** @param idUsuari nou idUsuari */
    public void setIdUsuari(String idUsuari) {this.idUsuari = idUsuari;}

    /** @return nom */
    public String getNom() {return nom;}

    /** @param nom nou nom */
    public void setNom(String nom) {this.nom = nom;}

    /** @return email */
    public String getEmail() {return email;}

    /** @param email nou email */
    public void setEmail(String email) {this.email = email;}

    /** @return password */
    public String getPassword() {return password;}

    /** @param password nou password */
    public void setPassword(String password) {this.password = password;}

}
