package gestio.enquestes.domini.models;

import java.util.*;

/**
 * Classe que representa un administrador dins del sistema.
 * Un administrador és un tipus especial d'usuari amb privilegis addicionals
 * per gestionar enquestes i usuaris.
 *
 * <p>
 * Inclou atributs específics com el codi d'administrador, el nombre
 * d'enquestes creades i actives, així com una llista d'enquestes gestionades.
 * </p>
 *
 * @author Victor Salinas
 */
public class Administrador extends Usuari {

    /** Codi d'administrador */
    private String codiAdmin;

    /** Nombre d'enquestes creades per l'administrador */
    private int enquestesCreades;

    /** Nombre d'enquestes actives gestionades per l'administrador */
    private int enquestesActives;

    /** Llista d'enquestes gestionades per l'administrador */
    private List<Enquesta> enquestes;

    /**
     * Constructora de la classe Administrador. Crea un nou usuari administrador amb
     * els parametres especificats.
     *
     * @param idUsuari  ID de l'usuari
     * @param nom       Nom de l'usuari
     * @param email     Email de l'usuari
     * @param password  Contrasenya de l'usuari
     * @param codiAdmin Codi d'administrador
     */
    /**
     * Constructora de la classe Administrador. Crea un nou usuari administrador amb
     * els parametres especificats.
     *
     * @param idUsuari  ID de l'usuari
     * @param nom       Nom de l'usuari
     * @param email     Email de l'usuari
     * @param password  Contrasenya de l'usuari
     * @param codiAdmin Codi d'administrador
     * @throws IllegalArgumentException si algun dels paràmetres no és vàlid
     */
    public Administrador(String idUsuari, String nom, String email, String password, String codiAdmin) {
        super(idUsuari, nom, email, password);
        validarCodiAdmin(codiAdmin);
        this.codiAdmin = codiAdmin;
        this.enquestesCreades = 0;
        this.enquestesActives = 0;
        this.enquestes = new ArrayList<>();
    }

    // Getters i setters de la classe Administrador

    /** @return codiAdmin */
    public String getCodiAdmin() {
        return codiAdmin;
    }

    /**
     * @param codiAdmin nou codiAdmin
     * @throws IllegalArgumentException si el codi d'administrador és buit
     */
    public void setCodiAdmin(String codiAdmin) {
        validarCodiAdmin(codiAdmin);
        this.codiAdmin = codiAdmin;
    }

    /**
     * Valida que el codi d'administrador no sigui buit.
     * 
     * @param codiAdmin Codi a validar
     */
    private void validarCodiAdmin(String codiAdmin) {
        if (codiAdmin == null || codiAdmin.trim().isEmpty()) {
            throw new IllegalArgumentException("El codi d'administrador no pot ser buit");
        }
    }

    /** @return enquestesCreades */
    public int getEnquestesCreades() {
        return enquestesCreades;
    }

    /** Incrementa en 1 el nombre d'enquestes creades */
    public void incrementarEnquestesCreades() {
        this.enquestesCreades++;
    }

    /** @return enquestesActives */
    public int getEnquestesActives() {
        return enquestesActives;
    }

    /** Incrementa en 1 el nombre d'enquestes actives */
    public void incrementarEnquestesActives() {
        this.enquestesActives++;
    }

    /** Decrementa en 1 el nombre d'enquestes actives */
    public void decrementarEnquestesActives() {
        this.enquestesActives--;
    }

    /** @return llista d'enquestes gestionades per l'administrador */
    public List<Enquesta> getEnquestes() {
        return enquestes;
    }

    /**
     * @param enquesta nova enquesta a afegir a la llista d'enquestes gestionades
     */
    public void afegirEnquesta(Enquesta enquesta) {
        this.enquestes.add(enquesta);
    }
}
