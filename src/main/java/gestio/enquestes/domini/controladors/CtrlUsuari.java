package gestio.enquestes.domini.controladors;

import gestio.enquestes.domini.models.Administrador;
import gestio.enquestes.domini.models.Contestador;
import gestio.enquestes.domini.models.Usuari;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Controlador responsable de la gestió d'usuaris (administradors i
 * contestadors).
 * 
 * @author Victor Salinas
 */
public class CtrlUsuari {

    private Map<String, Administrador> administradors;
    private Map<String, Contestador> contestadors;

    public CtrlUsuari() {
        this.administradors = new HashMap<>();
        this.contestadors = new HashMap<>();
    }

    /**
     * Crea un nou administrador.
     *
     * @param idUsuari  ID de l'usuari
     * @param nom       Nom de l'usuari
     * @param email     Email de l'usuari
     * @param password  Contrasenya de l'usuari
     * @param codiAdmin Codi d'administrador
     * @return L'administrador creat
     * @throws IllegalArgumentException si ja existeix un usuari amb aquest email
     */
    public Administrador crearAdministrador(String idUsuari, String nom, String email, String password,
            String codiAdmin) {
        if (existeixUsuari(email)) {
            throw new IllegalArgumentException("Ja existeix un usuari amb l'email '" + email + "'");
        }

        Administrador admin = new Administrador(idUsuari, nom, email, password, codiAdmin);
        administradors.put(email, admin);
        return admin;
    }

    /**
     * Obté un administrador pel seu email.
     *
     * @param email Email de l'administrador
     * @return L'administrador o null si no existeix
     */
    public Administrador obtenirAdministrador(String email) {
        return administradors.get(email);
    }

    /**
     * Crea un nou contestador.
     *
     * @param idUsuari ID de l'usuari
     * @param nom      Nom de l'usuari
     * @param email    Email de l'usuari
     * @param password Contrasenya de l'usuari
     * @return El contestador creat
     * @throws IllegalArgumentException si ja existeix un usuari amb aquest email
     */
    public Contestador crearContestador(String idUsuari, String nom, String email, String password) {
        if (existeixUsuari(email)) {
            throw new IllegalArgumentException("Ja existeix un usuari amb l'email '" + email + "'");
        }

        Contestador contestador = new Contestador(idUsuari, nom, email, password);
        contestadors.put(email, contestador);
        return contestador;
    }

    /**
     * Obté un contestador pel seu email.
     *
     * @param email Email del contestador
     * @return El contestador o null si no existeix
     */
    public Contestador obtenirContestador(String email) {
        return contestadors.get(email);
    }

    /**
     * Obté tots els administradors.
     *
     * @return Llista immutable de tots els administradors
     */
    public List<Administrador> obtenirTotsAdministradors() {
        return Collections.unmodifiableList(new ArrayList<>(administradors.values()));
    }

    /**
     * Obté tots els contestadors.
     *
     * @return Llista immutable de tots els contestadors
     */
    public List<Contestador> obtenirTotsContestadors() {
        return Collections.unmodifiableList(new ArrayList<>(contestadors.values()));
    }

    /**
     * Comprova si existeix un usuari amb l'email donat.
     *
     * @param email Email a comprovar
     * @return true si existeix, false altrament
     */
    public boolean existeixUsuari(String email) {
        return administradors.containsKey(email) || contestadors.containsKey(email);
    }

    /**
     * Consulta usuaris aplicant filtres opcionals.
     *
     * @param rol   Rol de l'usuari ("Administrador", "Contestador" o null per a
     *              tots)
     * @param estat Estat de l'usuari (true per actiu, false per inactiu, null per a
     *              tots)
     * @param nom   Nom de l'usuari (coincidència parcial, case-insensitive, o null
     *              per a no filtrar)
     * @return Llista d'usuaris que compleixen els criteris
     */
    public List<Usuari> consultarUsuaris(String requestorEmail, String rol, Boolean estat, String nom) {
        if (!administradors.containsKey(requestorEmail)) {
            throw new IllegalArgumentException("Accés denegat: Només els administradors poden realitzar aquesta acció");
        }
        List<Usuari> resultats = new ArrayList<>();

        // Afegir administradors si el rol és null o "Administrador"
        if (rol == null || "Administrador".equalsIgnoreCase(rol)) {
            for (Administrador admin : administradors.values()) {
                if (compleixFiltres(admin, estat, nom)) {
                    resultats.add(admin);
                }
            }
        }

        // Afegir contestadors si el rol és null o "Contestador"
        if (rol == null || "Contestador".equalsIgnoreCase(rol)) {
            for (Contestador contestador : contestadors.values()) {
                if (compleixFiltres(contestador, estat, nom)) {
                    resultats.add(contestador);
                }
            }
        }

        return resultats;
    }

    /**
     * Comprova si un usuari compleix els filtres d'estat i nom.
     */
    private boolean compleixFiltres(Usuari usuari, Boolean estat, String nom) {
        // Filtre per estat
        if (estat != null && usuari.isActiu() != estat) {
            return false;
        }

        // Filtre per nom
        if (nom != null && !nom.isEmpty()) {
            if (!usuari.getNom().toLowerCase().contains(nom.toLowerCase())) {
                return false;
            }
        }

        return true;
    }

    /**
     * Modifica les dades d'un contestador existent.
     *
     * @param currentEmail Email actual de l'usuari a modificar
     * @param nouNom       Nou nom (o null per no modificar)
     * @param nouEmail     Nou email (o null per no modificar)
     * @param nouPassword  Nova contrasenya (o null per no modificar)
     * @param nouActiu     Nou estat (o null per no modificar)
     * @throws IllegalArgumentException si l'usuari no existeix, no és un
     *                                  contestador,
     *                                  el nou email ja està en ús o les dades són
     *                                  invàlides
     */
    public void modificarUsuari(String requestorEmail, String currentEmail, String nouNom, String nouEmail,
            String nouPassword,
            Boolean nouActiu) {
        if (!administradors.containsKey(requestorEmail)) {
            throw new IllegalArgumentException("Accés denegat: Només els administradors poden realitzar aquesta acció");
        }
        Contestador contestador = null;

        // Buscar l'usuari i verificar que sigui un contestador
        if (administradors.containsKey(currentEmail)) {
            throw new IllegalArgumentException("No es pot modificar un administrador");
        } else if (contestadors.containsKey(currentEmail)) {
            contestador = contestadors.get(currentEmail);
        } else {
            throw new IllegalArgumentException("No existeix cap usuari amb l'email '" + currentEmail + "'");
        }

        // Validar nou email si canvia
        if (nouEmail != null && !nouEmail.equals(currentEmail)) {
            if (existeixUsuari(nouEmail)) {
                throw new IllegalArgumentException("Ja existeix un usuari amb l'email '" + nouEmail + "'");
            }
        }

        // Modificar camps bàsics
        if (nouNom != null)
            contestador.setNom(nouNom);
        if (nouPassword != null)
            contestador.setPassword(nouPassword);
        if (nouActiu != null)
            contestador.setActiu(nouActiu);

        // Gestionar canvi d'email (re-keying)
        if (nouEmail != null && !nouEmail.equals(currentEmail)) {
            contestador.setEmail(nouEmail);
            contestadors.remove(currentEmail);
            contestadors.put(nouEmail, contestador);
        }
    }

    /**
     * Elimina un usuari del sistema.
     * Només es poden eliminar contestadors.
     *
     * @param email Email de l'usuari a eliminar
     * @throws IllegalArgumentException si l'usuari no existeix o és un
     *                                  administrador
     */
    public void eliminarUsuari(String requestorEmail, String email) {
        if (!administradors.containsKey(requestorEmail)) {
            throw new IllegalArgumentException("Accés denegat: Només els administradors poden realitzar aquesta acció");
        }
        if (administradors.containsKey(email)) {
            throw new IllegalArgumentException("No es pot eliminar un administrador");
        } else if (contestadors.containsKey(email)) {
            contestadors.remove(email);
        } else {
            throw new IllegalArgumentException("No existeix cap usuari amb l'email '" + email + "'");
        }
    }

    /**
     * Autentica un usuari amb email i contrasenya.
     *
     * @param email    Email de l'usuari
     * @param password Contrasenya de l'usuari
     * @return L'usuari autenticat
     * @throws IllegalArgumentException si les credencials són incorrectes o el
     *                                  compte està inactiu
     */
    public Usuari autenticarUsuari(String email, String password) {
        Usuari usuari = null;

        // Buscar l'usuari
        if (administradors.containsKey(email)) {
            usuari = administradors.get(email);
        } else if (contestadors.containsKey(email)) {
            usuari = contestadors.get(email);
        } else {
            throw new IllegalArgumentException("Credencials incorrectes");
        }

        // Validar contrasenya
        if (!usuari.getPassword().equals(password)) {
            throw new IllegalArgumentException("Credencials incorrectes");
        }

        // Validar si ja està connectat
        if (usuari.isActiu()) {
            throw new IllegalArgumentException("L'usuari ja està connectat");
        }

        // Marcar com a connectat
        usuari.setActiu(true);

        return usuari;
    }

    /**
     * Tanca la sessió d'un usuari.
     *
     * @param email Email de l'usuari
     * @throws IllegalArgumentException si l'usuari no existeix o no està connectat
     */
    public void tancarSessio(String email) {
        Usuari usuari = null;

        // Buscar l'usuari
        if (administradors.containsKey(email)) {
            usuari = administradors.get(email);
        } else if (contestadors.containsKey(email)) {
            usuari = contestadors.get(email);
        } else {
            throw new IllegalArgumentException("No existeix cap usuari amb l'email '" + email + "'");
        }

        // Validar si està connectat
        if (!usuari.isActiu()) {
            throw new IllegalArgumentException("L'usuari no està connectat");
        }

        // Marcar com a desconnectat
        usuari.setActiu(false);
    }
}
