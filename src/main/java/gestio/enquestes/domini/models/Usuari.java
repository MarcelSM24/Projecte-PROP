package gestio.enquestes.domini.models;

/**
 * Classe abstracta que representa un usuari genèric del sistema.
 * Aquesta classe serveix com a base per a diferents tipus d'usuaris,
 * com ara administradors i contestadors.
 *
 * <p>
 * Inclou atributs comuns com l'identificador, nom, email i contrasenya,
 * així com els getters i setters corresponents.
 * </p>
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

    /** Indica si l'usuari està actiu */
    private boolean actiu;

    /**
     * Constructora de la classe Usuari. Crea un nou usuari amb els parametres
     * especificats.
     *
     * @param idUsuari ID de l'usuari
     * @param nom      Nom de l'usuari
     * @param email    Email de l'usuari
     * @param password Contrasenya de l'usuari
     * @throws IllegalArgumentException si algun dels paràmetres no és vàlid
     */
    public Usuari(String idUsuari, String nom, String email, String password) {
        validarNom(nom);
        validarEmail(email);
        validarPassword(password);
        this.idUsuari = idUsuari;
        this.nom = nom;
        this.email = email;
        this.password = password;
        this.actiu = false; // Per defecte inactiu
    }

    // getters i setters de la classe Usuari

    /** @return idUsuari */
    public String getIdUsuari() {
        return idUsuari;
    }

    /** @param idUsuari nou idUsuari */
    public void setIdUsuari(String idUsuari) {
        this.idUsuari = idUsuari;
    }

    /** @return nom */
    public String getNom() {
        return nom;
    }

    /**
     * @param nom nou nom
     * @throws IllegalArgumentException si el nom és buit
     */
    public void setNom(String nom) {
        validarNom(nom);
        this.nom = nom;
    }

    /** @return email */
    public String getEmail() {
        return email;
    }

    /**
     * @param email nou email
     * @throws IllegalArgumentException si l'email no té un format vàlid
     */
    public void setEmail(String email) {
        validarEmail(email);
        this.email = email;
    }

    /** @return password */
    public String getPassword() {
        return password;
    }

    /**
     * @param password nou password
     * @throws IllegalArgumentException si la contrasenya és massa curta
     */
    public void setPassword(String password) {
        validarPassword(password);
        this.password = password;
    }

    /** @return true si l'usuari està actiu, false altrament */
    public boolean isActiu() {
        return actiu;
    }

    /** @param actiu nou estat d'activitat */
    public void setActiu(boolean actiu) {
        this.actiu = actiu;
    }

    // Mètodes de validació

    /**
     * Valida que el nom no sigui buit.
     * 
     * @param nom Nom a validar
     */
    private void validarNom(String nom) {
        if (nom == null || nom.trim().isEmpty()) {
            throw new IllegalArgumentException("El nom de l'usuari no pot ser buit");
        }
    }

    /**
     * Valida que l'email tingui un format correcte.
     * 
     * @param email Email a validar
     */
    private void validarEmail(String email) {
        if (email == null || !email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            throw new IllegalArgumentException("L'email no té un format vàlid");
        }
    }

    /**
     * Valida que la contrasenya tingui una longitud mínima.
     * 
     * @param password Contrasenya a validar
     */
    private void validarPassword(String password) {
        if (password == null || password.length() < 8) {
            throw new IllegalArgumentException("La contrasenya ha de tenir almenys 8 caràcters");
        }
    }

}
