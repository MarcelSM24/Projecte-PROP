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
 * Controlador de Domini responsable de la gestió del cicle de vida dels
 * usuaris.
 * 
 * Responsabilitats:
 * - Gestionar la creació, recuperació, modificació i eliminació d'usuaris
 * (Administradors i Contestadors).
 * - Mantenir en memòria les col·leccions d'usuaris actius.
 * - Validar regles de negoci relacionades amb usuaris (unicitat d'email,
 * permisos de modificació).
 * - Gestionar l'autenticació i inici de sessió.
 * - Proporcionar funcionalitats de cerca i filtratge d'usuaris.
 * 
 * No hereta de cap classe.
 * 
 * @author Victor Salinas
 */
public class CtrlUsuari {

    private Map<String, Administrador> administradors;
    private Map<String, Contestador> contestadors;
    private int proximId;

    public CtrlUsuari() {
        this.administradors = new HashMap<>();
        this.contestadors = new HashMap<>();
        this.proximId = 1;
    }

    /**
     * Crea un nou administrador.
     *
     * @param idUsuari ID de l'usuari
     * @param nom      Nom de l'usuari
     * @param email    Email de l'usuari
     * @param password Contrasenya de l'usuari
     * @return L'administrador creat
     * @throws IllegalArgumentException si ja existeix un usuari amb aquest email
     */
    public Administrador crearAdministrador(String idUsuari, String nom, String email, String password) {
        if (existeixUsuari(email)) {
            throw new IllegalArgumentException("Ja existeix un usuari amb l'email '" + email + "'");
        }

        if (idUsuari == null || idUsuari.trim().isEmpty()) {
            idUsuari = String.valueOf(proximId++);
        } else {
            actualitzarProximId(idUsuari);
        }

        Administrador admin = new Administrador(idUsuari, nom, email, password);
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

        if (idUsuari == null || idUsuari.trim().isEmpty()) {
            idUsuari = String.valueOf(proximId++);
        } else {
            actualitzarProximId(idUsuari);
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
     * @param rol Rol de l'usuari ("Administrador", "Contestador" o null per a
     *            tots)
     * @param nom Nom de l'usuari (coincidència parcial, case-insensitive, o null
     *            per a no filtrar)
     * @return Llista d'usuaris que compleixen els criteris
     */
    public List<Usuari> consultarUsuaris(String requestorEmail, String rol, String nom) {
        if (!administradors.containsKey(requestorEmail)) {
            throw new IllegalArgumentException("Accés denegat: Només els administradors poden realitzar aquesta acció");
        }
        List<Usuari> resultats = new ArrayList<>();

        // Afegir administradors si el rol és null o "Administrador"
        if (rol == null || "Administrador".equalsIgnoreCase(rol)) {
            for (Administrador admin : administradors.values()) {
                if (compleixFiltres(admin, nom)) {
                    resultats.add(admin);
                }
            }
        }

        // Afegir contestadors si el rol és null o "Contestador"
        if (rol == null || "Contestador".equalsIgnoreCase(rol)) {
            for (Contestador contestador : contestadors.values()) {
                if (compleixFiltres(contestador, nom)) {
                    resultats.add(contestador);
                }
            }
        }

        return resultats;
    }

    /**
     * Comprova si un usuari compleix els filtres d'estat i nom.
     */
    private boolean compleixFiltres(Usuari usuari, String nom) {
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
     * @throws IllegalArgumentException si l'usuari no existeix, no és un
     *                                  contestador,
     *                                  el nou email ja està en ús o les dades són
     *                                  invàlides
     */
    public void modificarUsuari(String requestorEmail, String currentEmail, String nouNom, String nouEmail,
            String nouPassword) {
        boolean esAdminRequestor = administradors.containsKey(requestorEmail);
        boolean esSelfModification = requestorEmail.equals(currentEmail);
        if (!esAdminRequestor && !esSelfModification) {
            throw new IllegalArgumentException(
                    "Accés denegat: Només els administradors poden modificar altres usuaris.");
        }

        Usuari usuari = null;
        boolean esAdmin = false;

        // Buscar l'usuari
        if (administradors.containsKey(currentEmail)) {
            // Si l'usuari objectiu és un administrador, només es pot modificar a si mateix
            if (!requestorEmail.equals(currentEmail)) {
                throw new IllegalArgumentException("Només pots modificar el teu propi compte d'administrador");
            }
            usuari = administradors.get(currentEmail);
            esAdmin = true;
        } else if (contestadors.containsKey(currentEmail)) {
            usuari = contestadors.get(currentEmail);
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
            usuari.setNom(nouNom);
        if (nouPassword != null)
            usuari.setPassword(nouPassword);

        // Gestionar canvi d'email (re-keying)
        if (nouEmail != null && !nouEmail.equals(currentEmail)) {
            usuari.setEmail(nouEmail);
            if (esAdmin) {
                administradors.remove(currentEmail);
                administradors.put(nouEmail, (Administrador) usuari);
            } else {
                contestadors.remove(currentEmail);
                contestadors.put(nouEmail, (Contestador) usuari);
            }
        }
    }

    /**
     * Ajusta el proper ID numèric a partir d'un ID existent carregat.
     * Evita reutilitzar IDs quan es creen nous usuaris després de carregar dades.
     */
    private void actualitzarProximId(String idUsuari) {
        try {
            int idNumeric = Integer.parseInt(idUsuari);
            if (idNumeric >= proximId) {
                proximId = idNumeric + 1;
            }
        } catch (NumberFormatException ignored) {
            // Si l'ID no és numèric, no modifiquem el comptador.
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
    }

    /**
     * Afegeix un usuari a la cache interna sense validacions de negoci.
     * Útil per sincronitzar estat després d'operacions de persistència directa.
     */
    public void afegirUsuariCache(Usuari usuari) {
        if (usuari instanceof Administrador) {
            administradors.put(usuari.getEmail(), (Administrador) usuari);
        } else if (usuari instanceof Contestador) {
            contestadors.put(usuari.getEmail(), (Contestador) usuari);
        }
    }
}
