package gestio.enquestes.domini.models;

/**
 * Classe abstracta que defineix l'estructura base d'un usuari del sistema.
 * 
 * Responsabilitats:
 * - Encapsular les dades comunes a tots els usuaris: identificador, nom, email
 * i contrasenya.
 * - Proporcionar validacions bàsiques per a aquests camps (format d'email,
 * longitud de contrasenya).
 * - Servir com a classe pare per a tipus específics d'usuaris (Administrador,
 * Contestador).
 * 
 * És una classe abstracta, per tant no es pot instanciar directament.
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
    }

    // getters i setters de la classe Usuari

    /**
     * Obté l'identificador únic de l'usuari.
     * 
     * @return L'identificador de l'usuari.
     */
    public String getIdUsuari() {
        return idUsuari;
    }

    /**
     * Estableix l'identificador de l'usuari.
     * 
     * @param idUsuari El nou identificador.
     */
    public void setIdUsuari(String idUsuari) {
        this.idUsuari = idUsuari;
    }

    /**
     * Obté el nom de l'usuari.
     * 
     * @return El nom de l'usuari.
     */
    public String getNom() {
        return nom;
    }

    /**
     * Estableix el nom de l'usuari.
     * 
     * @param nom El nou nom.
     * @throws IllegalArgumentException si el nom és buit.
     */
    public void setNom(String nom) {
        validarNom(nom);
        this.nom = nom;
    }

    /**
     * Obté l'adreça de correu electrònic de l'usuari.
     * 
     * @return L'email de l'usuari.
     */
    public String getEmail() {
        return email;
    }

    /**
     * Estableix l'email de l'usuari.
     * 
     * @param email El nou email.
     * @throws IllegalArgumentException si l'email no té un format vàlid.
     */
    public void setEmail(String email) {
        validarEmail(email);
        this.email = email;
    }

    /**
     * Obté la contrasenya de l'usuari.
     * 
     * @return La contrasenya.
     */
    public String getPassword() {
        return password;
    }

    /**
     * Estableix la contrasenya de l'usuari.
     * 
     * @param password La nova contrasenya.
     * @throws IllegalArgumentException si la contrasenya és massa curta.
     */
    public void setPassword(String password) {
        validarPassword(password);
        this.password = password;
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
