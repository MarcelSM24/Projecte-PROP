package gestio.enquestes.domini.models;

import java.util.*;

/**
 * Classe que representa un usuari amb rol d'Administrador.
 * 
 * Responsabilitats:
 * - Estendre la funcionalitat base d'Usuari amb atributs específics de gestió.
 * - Mantenir el registre d'enquestes creades i actives per aquest
 * administrador.
 * - Emmagatzemar la llista d'enquestes que gestiona.
 * 
 * Hereta de la classe abstracta Usuari.
 * 
 * @author Victor Salinas
 */
public class Administrador extends Usuari {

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
     * @param idUsuari ID de l'usuari
     * @param nom      Nom de l'usuari
     * @param email    Email de l'usuari
     * @param password Contrasenya de l'usuari
     */
    /**
     * Constructora de la classe Administrador. Crea un nou usuari administrador amb
     * els parametres especificats.
     *
     * @param idUsuari ID de l'usuari
     * @param nom      Nom de l'usuari
     * @param email    Email de l'usuari
     * @param password Contrasenya de l'usuari
     * @throws IllegalArgumentException si algun dels paràmetres no és vàlid
     */
    public Administrador(String idUsuari, String nom, String email, String password) {
        super(idUsuari, nom, email, password);
        this.enquestesCreades = 0;
        this.enquestesActives = 0;
        this.enquestes = new ArrayList<>();
    }

    // Getters i setters de la classe Administrador

    /**
     * Obté el nombre total d'enquestes creades per l'administrador.
     * 
     * @return El nombre d'enquestes creades.
     */
    public int getEnquestesCreades() {
        return enquestesCreades;
    }

    /**
     * Incrementa en una unitat el comptador d'enquestes creades.
     */
    public void incrementarEnquestesCreades() {
        this.enquestesCreades++;
    }

    /**
     * Obté el nombre d'enquestes actualment actives gestionades per
     * l'administrador.
     * 
     * @return El nombre d'enquestes actives.
     */
    public int getEnquestesActives() {
        return enquestesActives;
    }

    /**
     * Incrementa en una unitat el comptador d'enquestes actives.
     */
    public void incrementarEnquestesActives() {
        this.enquestesActives++;
    }

    /**
     * Decrementa en una unitat el comptador d'enquestes actives.
     */
    public void decrementarEnquestesActives() {
        this.enquestesActives--;
    }

    /**
     * Obté la llista d'enquestes gestionades per l'administrador.
     * 
     * @return La llista d'enquestes.
     */
    public List<Enquesta> getEnquestes() {
        return enquestes;
    }

    /**
     * Afegeix una nova enquesta a la llista d'enquestes gestionades.
     * 
     * @param enquesta La nova enquesta a afegir.
     */
    public void afegirEnquesta(Enquesta enquesta) {
        this.enquestes.add(enquesta);
    }
}
