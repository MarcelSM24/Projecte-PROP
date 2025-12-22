package gestio.enquestes.domini.controladors;

import gestio.enquestes.domini.models.*;
import gestio.enquestes.domini.models.clustering.Clustering;
import gestio.enquestes.persistencia.PersistenciaException;
import gestio.enquestes.domini.models.clustering.distancies.TipusDistancia;
import gestio.enquestes.persistencia.CtrlPersistencia;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;
import java.io.IOException;

/**
 * Controlador principal del domini que coordina tots els controladors
 * específics.
 * 
 * Aquest controlador actua com a coordinador i punt d'entrada central per a
 * totes les
 * operacions del sistema, delegant les responsabilitats als controladors
 * específics:
 * - CtrlEnquesta: gestió d'enquestes i preguntes
 * - CtrlCategoria: gestió de categories
 * - CtrlResposta: gestió de respostes
 * - CtrlUsuari: gestió d'usuaris (administradors i contestadors)
 * - CtrlClustering: operacions de clustering
 * - CtrlPersistencia: importació, exportació i persistència de dades
 * 
 * Gestiona el cicle de vida de les dades i assegura la seva consistència.
 * 
 * @author Marcel Sanz Magnusson
 */
public class CtrlDomini {

    /** Controlador de clustering. */
    private CtrlClustering ctrlClustering;

    /** Controlador d'usuaris. */
    private CtrlUsuari ctrlUsuari;

    /** Controlador d'enquestes. */
    private CtrlEnquesta ctrlEnquesta;

    /** Controlador de categories. */
    private CtrlCategoria ctrlCategoria;

    /** Controlador de respostes. */
    private CtrlResposta ctrlResposta;

    /** Controlador de persistència. */
    private CtrlPersistencia ctrlPersistencia;

    /** Map d'enquestes carregades en memòria. */
    private Map<Integer, Enquesta> enquestes;

    /** Map de categories carregades en memòria. */
    private Map<String, Categoria> categories;

    /**
     * Constructor que inicialitza el controlador de domini i carrega les dades
     * persistides.
     * La persistència és obligatòria: si hi ha errors, es llança una excepció.
     *
     * @throws RuntimeException si no es pot inicialitzar la persistència.
     */
    public CtrlDomini() {
        try {
            this.ctrlPersistencia = new CtrlPersistencia();
        } catch (Exception e) {
            throw new RuntimeException(
                    "Error crític: No s'ha pogut inicialitzar la persistència. L'aplicació no pot funcionar sense persistència de dades.",
                    e);
        }

        this.ctrlClustering = new CtrlClustering();
        this.ctrlUsuari = new CtrlUsuari();
        this.ctrlCategoria = new CtrlCategoria(ctrlUsuari);
        this.enquestes = new HashMap<>();
        this.categories = new HashMap<>();
        this.ctrlEnquesta = new CtrlEnquesta(ctrlUsuari, ctrlCategoria);
        this.ctrlResposta = new CtrlResposta(ctrlEnquesta, ctrlUsuari);

        ctrlEnquesta.setEnquestes(enquestes);
        ctrlCategoria.setCategories(categories);
        ctrlCategoria.setEnquestes(enquestes);
        ctrlClustering.setEnquestes(enquestes);

        carregarDades();
    }

    /**
     * Carrega totes les dades des de la persistència.
     * Recupera categories, usuaris, enquestes i clusterings, restaurant les
     * relacions entre ells.
     *
     * @throws RuntimeException si hi ha errors crítics carregant les dades.
     */
    private void carregarDades() {
        try {
            List<Categoria> categoriesCarregades = ctrlPersistencia.carregarCategories();
            for (Categoria categoria : categoriesCarregades) {
                categories.put(categoria.getNom().toLowerCase(), categoria);
            }

            List<Usuari> usuarisCarregats = ctrlPersistencia.carregarUsuaris();
            for (Usuari usuariCarregat : usuarisCarregats) {
                if (!ctrlUsuari.existeixUsuari(usuariCarregat.getEmail())) {
                    if (usuariCarregat instanceof Administrador) {
                        Administrador adminCarregat = (Administrador) usuariCarregat;
                        try {
                            ctrlUsuari.crearAdministrador(
                                    adminCarregat.getIdUsuari(), adminCarregat.getNom(), adminCarregat.getEmail(),
                                    adminCarregat.getPassword());
                        } catch (IllegalArgumentException e) {
                            // Ignorar si ja existeix
                        }
                    } else if (usuariCarregat instanceof Contestador) {
                        Contestador contCarregat = (Contestador) usuariCarregat;
                        try {
                            ctrlUsuari.crearContestador(
                                    contCarregat.getIdUsuari(), contCarregat.getNom(), contCarregat.getEmail(),
                                    contCarregat.getPassword());
                        } catch (IllegalArgumentException e) {
                            // Ignorar si ja existeix
                        }
                    }
                }
            }

            List<Enquesta> enquestesCarregades = ctrlPersistencia.carregarEnquestes();
            int maxCodiEnquesta = 0;
            for (Enquesta enquesta : enquestesCarregades) {
                if (enquesta.getCategoria() != null) {
                    Categoria categoriaReal = categories.get(enquesta.getCategoria().getNom().toLowerCase());
                    if (categoriaReal != null) {
                        enquesta.actualitzarReferenciaCategoria(categoriaReal);
                    }
                }

                enquestes.put(enquesta.getCodiEnquesta(), enquesta);

                if (enquesta.getCodiEnquesta() > maxCodiEnquesta) {
                    maxCodiEnquesta = enquesta.getCodiEnquesta();
                }

                List<RespostaAEnquesta> respostes = ctrlPersistencia.carregarRespostes(enquesta.getCodiEnquesta());
                for (RespostaAEnquesta resposta : respostes) {
                    String emailContestador = resposta.getContestador().getEmail();
                    Contestador contestador = ctrlUsuari.obtenirContestador(emailContestador);

                    if (contestador == null) {
                        // Crear contestador placeholder per a usuaris eliminats
                        contestador = new Contestador(
                                "del_" + emailContestador.split("@")[0],
                                "Usuari Eliminat",
                                emailContestador,
                                "password");
                    }

                    resposta = new RespostaAEnquesta(contestador, enquesta, resposta.getRespostes());
                    enquesta.afegirResposta(resposta);
                    contestador.afegirResposta(resposta);
                }
            }

            Enquesta.inicialitzarNextCodi(maxCodiEnquesta);

            Map<String, Clustering> clusteringsCarregats = ctrlPersistencia
                    .carregarTotsClusteringsAmbReferencies(enquestes);
            for (Map.Entry<String, Clustering> entry : clusteringsCarregats.entrySet()) {
                ctrlClustering.afegirClustering(entry.getKey(), entry.getValue());
            }

        } catch (Exception e) {
            throw new RuntimeException("Error crític carregant dades de persistència: " + e.getMessage(), e);
        }
    }

    /**
     * Guarda totes les dades a la persistència.
     * Emmagatzema l'estat actual de categories, usuaris, enquestes, respostes i
     * clusterings.
     *
     * @throws RuntimeException si hi ha errors guardant les dades.
     */
    private void guardarDades() {
        try {
            ctrlPersistencia.guardarTotesCategories(new ArrayList<>(categories.values()));

            for (Administrador admin : ctrlUsuari.obtenirTotsAdministradors()) {
                ctrlPersistencia.guardarUsuari(admin);
            }
            for (Contestador contestador : ctrlUsuari.obtenirTotsContestadors()) {
                ctrlPersistencia.guardarUsuari(contestador);
            }

            for (Enquesta enquesta : enquestes.values()) {
                ctrlPersistencia.guardarEnquesta(enquesta);
                for (RespostaAEnquesta resposta : enquesta.getRespostes()) {
                    ctrlPersistencia.guardarResposta(resposta, enquesta.getCodiEnquesta());
                }
            }

            for (Map.Entry<String, Clustering> entry : ctrlClustering.getAllClusterings().entrySet()) {
                ctrlPersistencia.guardarClustering(entry.getKey(), entry.getValue());
            }

        } catch (Exception e) {
            throw new RuntimeException("Error crític guardant dades a persistència: " + e.getMessage(), e);
        }
    }

    // ==================== GESTIÓ D'ENQUESTES ====================

    /**
     * Crea una nova enquesta al sistema.
     *
     * @param titol        Títol de l'enquesta.
     * @param descripcio   Descripció de l'enquesta.
     * @param nomCategoria Nom de la categoria associada.
     * @param creador      Nom de l'usuari creador (administrador).
     * @return El codi únic de l'enquesta creada.
     */
    public int crearEnquesta(String titol, String descripcio, String nomCategoria, String creador) {
        int codi = ctrlEnquesta.crearEnquesta(titol, descripcio, nomCategoria, creador);
        guardarDades();
        return codi;
    }

    /**
     * Obté una enquesta pel seu codi.
     *
     * @param codiEnquesta Codi de l'enquesta a cercar.
     * @return L'objecte Enquesta corresponent, o null si no existeix.
     */
    public Enquesta obtenirEnquesta(int codiEnquesta) {
        return ctrlEnquesta.obtenirEnquesta(codiEnquesta);
    }

    /**
     * Obté totes les enquestes del sistema.
     *
     * @return Llista amb totes les enquestes.
     */
    public List<Enquesta> obtenirTotesEnquestes() {
        return ctrlEnquesta.obtenirTotesEnquestes();
    }

    /**
     * Obté les enquestes que encara no han estat contestades per un usuari donat.
     *
     * @param emailContestador Email de l'usuari contestador.
     * @return Llista d'enquestes pendents de contestar.
     */
    public List<Enquesta> obtenirEnquestesNoContestades(String emailContestador) {
        return ctrlEnquesta.obtenirEnquestesNoContestades(emailContestador);
    }

    /**
     * Obté les enquestes que ja han estat contestades per un usuari donat.
     *
     * @param emailContestador Email de l'usuari contestador.
     * @return Llista d'enquestes ja contestades.
     */
    public List<Enquesta> obtenirEnquestesContestades(String emailContestador) {
        return ctrlEnquesta.obtenirEnquestesContestades(emailContestador);
    }

    /**
     * Elimina una enquesta del sistema.
     *
     * @param codiEnquesta Codi de l'enquesta a eliminar.
     */
    public void eliminarEnquesta(int codiEnquesta) {
        ctrlEnquesta.eliminarEnquesta(codiEnquesta);
        guardarDades();
    }

    /**
     * Modifica les dades bàsiques d'una enquesta.
     *
     * @param codiEnquesta    Codi de l'enquesta.
     * @param nouTitol        Nou títol.
     * @param novaDescripcio  Nova descripció.
     * @param nouNomCategoria Nou nom de categoria.
     */
    public void modificarEnquesta(int codiEnquesta, String nouTitol, String novaDescripcio, String nouNomCategoria) {
        ctrlEnquesta.modificarEnquesta(codiEnquesta, nouTitol, novaDescripcio, nouNomCategoria);
        guardarDades();
    }

    /**
     * Filtra enquestes per categoria i/o creador.
     *
     * @param nomCategoria Nom de la categoria (opcional).
     * @param emailCreador Email del creador (opcional).
     * @return Llista d'enquestes que compleixen els criteris.
     */
    public List<Enquesta> filtrarEnquestes(String nomCategoria, String emailCreador) {
        return ctrlEnquesta.filtrarEnquestes(nomCategoria, emailCreador);
    }

    /**
     * Clona una enquesta existent.
     *
     * @param codiEnquesta Codi de l'enquesta a clonar.
     * @return Codi de la nova enquesta clonada.
     */
    public int clonarEnquesta(int codiEnquesta) {
        int codi = ctrlEnquesta.clonarEnquesta(codiEnquesta);
        guardarDades();
        return codi;
    }

    /**
     * Afegeix una pregunta numèrica a una enquesta.
     *
     * @param codiEnquesta Codi de l'enquesta.
     * @param enunciat     Text de la pregunta.
     * @param min          Valor mínim permès.
     * @param max          Valor màxim permès.
     */
    public void afegirPreguntaNumerica(int codiEnquesta, String enunciat, int min, int max) {
        ctrlEnquesta.afegirPreguntaNumerica(codiEnquesta, enunciat, min, max);
        guardarDades();
    }

    /**
     * Afegeix una pregunta d'opció única ordenada a una enquesta.
     *
     * @param codiEnquesta Codi de l'enquesta.
     * @param enunciat     Text de la pregunta.
     * @param opcions      Llista d'opcions ordenades.
     */
    public void afegirPreguntaUnicaOrdenada(int codiEnquesta, String enunciat, List<String> opcions) {
        ctrlEnquesta.afegirPreguntaUnicaOrdenada(codiEnquesta, enunciat, opcions);
        guardarDades();
    }

    /**
     * Afegeix una pregunta d'opció única no ordenada a una enquesta.
     *
     * @param codiEnquesta Codi de l'enquesta.
     * @param enunciat     Text de la pregunta.
     * @param opcions      Llista d'opcions disponibles.
     */
    public void afegirPreguntaUnicaNoOrdenada(int codiEnquesta, String enunciat, List<String> opcions) {
        ctrlEnquesta.afegirPreguntaUnicaNoOrdenada(codiEnquesta, enunciat, opcions);
        guardarDades();
    }

    /**
     * Afegeix una pregunta de selecció múltiple (conjunts) a una enquesta.
     *
     * @param codiEnquesta Codi de l'enquesta.
     * @param enunciat     Text de la pregunta.
     * @param opcions      Llista d'opcions disponibles.
     */
    public void afegirPreguntaConjuntsNoOrdenada(int codiEnquesta, String enunciat, List<String> opcions) {
        ctrlEnquesta.afegirPreguntaConjuntsNoOrdenada(codiEnquesta, enunciat, opcions);
        guardarDades();
    }

    /**
     * Afegeix una pregunta de text lliure a una enquesta.
     *
     * @param codiEnquesta Codi de l'enquesta.
     * @param enunciat     Text de la pregunta.
     */
    public void afegirPreguntaLliure(int codiEnquesta, String enunciat) {
        ctrlEnquesta.afegirPreguntaLliure(codiEnquesta, enunciat);
        guardarDades();
    }

    /**
     * Elimina una pregunta d'una enquesta.
     *
     * @param codiEnquesta Codi de l'enquesta.
     * @param index        Índex de la pregunta a eliminar.
     */
    public void eliminarPregunta(int codiEnquesta, int index) {
        ctrlEnquesta.eliminarPregunta(codiEnquesta, index);
        guardarDades();
    }

    /**
     * Modifica una pregunta numèrica existent.
     *
     * @param codiEnquesta Codi de l'enquesta.
     * @param index        Índex de la pregunta.
     * @param enunciat     Nou enunciat.
     * @param min          Nou valor mínim.
     * @param max          Nou valor màxim.
     */
    public void modificarPreguntaNumerica(int codiEnquesta, int index, String enunciat, int min, int max) {
        ctrlEnquesta.modificarPreguntaNumerica(codiEnquesta, index, enunciat, min, max);
        guardarDades();
    }

    /**
     * Modifica una pregunta d'opció única ordenada existent.
     *
     * @param codiEnquesta Codi de l'enquesta.
     * @param index        Índex de la pregunta.
     * @param enunciat     Nou enunciat.
     * @param opcions      Noves opcions.
     */
    public void modificarPreguntaUnicaOrdenada(int codiEnquesta, int index, String enunciat, List<String> opcions) {
        ctrlEnquesta.modificarPreguntaUnicaOrdenada(codiEnquesta, index, enunciat, opcions);
        guardarDades();
    }

    /**
     * Modifica una pregunta d'opció única no ordenada existent.
     *
     * @param codiEnquesta Codi de l'enquesta.
     * @param index        Índex de la pregunta.
     * @param enunciat     Nou enunciat.
     * @param opcions      Noves opcions.
     */
    public void modificarPreguntaUnicaNoOrdenada(int codiEnquesta, int index, String enunciat, List<String> opcions) {
        ctrlEnquesta.modificarPreguntaUnicaNoOrdenada(codiEnquesta, index, enunciat, opcions);
        guardarDades();
    }

    /**
     * Modifica una pregunta de conjunts no ordenada existent.
     *
     * @param codiEnquesta Codi de l'enquesta.
     * @param index        Índex de la pregunta.
     * @param enunciat     Nou enunciat.
     * @param opcions      Noves opcions.
     */
    public void modificarPreguntaConjuntsNoOrdenada(int codiEnquesta, int index, String enunciat,
            List<String> opcions) {
        ctrlEnquesta.modificarPreguntaConjuntsNoOrdenada(codiEnquesta, index, enunciat, opcions);
        guardarDades();
    }

    /**
     * Modifica una pregunta de text lliure existent.
     *
     * @param codiEnquesta Codi de l'enquesta.
     * @param index        Índex de la pregunta.
     * @param enunciat     Nou enunciat.
     */
    public void modificarPreguntaLliure(int codiEnquesta, int index, String enunciat) {
        ctrlEnquesta.modificarPreguntaLliure(codiEnquesta, index, enunciat);
        guardarDades();
    }

    // ==================== GESTIÓ DE CATEGORIES ====================

    /**
     * Crea una nova categoria.
     *
     * @param requestorEmail Email de l'usuari sol·licitant.
     * @param nom            Nom de la categoria.
     * @param descripcio     Descripció de la categoria.
     * @return La categoria creada.
     */
    public Categoria crearCategoria(String requestorEmail, String nom, String descripcio) {
        Categoria categoria = ctrlCategoria.crearCategoria(requestorEmail, nom, descripcio);
        guardarDades();
        return categoria;
    }

    /**
     * Crea una nova categoria sense descripció.
     *
     * @param requestorEmail Email de l'usuari sol·licitant.
     * @param nom            Nom de la categoria.
     * @return La categoria creada.
     */
    public Categoria crearCategoria(String requestorEmail, String nom) {
        return crearCategoria(requestorEmail, nom, "");
    }

    /**
     * Obté una categoria pel seu nom.
     *
     * @param nom Nom de la categoria.
     * @return L'objecte Categoria o null si no existeix.
     */
    public Categoria obtenirCategoria(String nom) {
        return ctrlCategoria.obtenirCategoria(nom);
    }

    /**
     * Obté totes les categories del sistema.
     *
     * @return Llista amb totes les categories.
     */
    public List<Categoria> obtenirTotesCategories() {
        return ctrlCategoria.obtenirTotesCategories();
    }

    /**
     * Actualitza una categoria existent.
     *
     * @param requestorEmail Email de l'usuari sol·licitant.
     * @param nomActual      Nom actual de la categoria.
     * @param nouNom         Nou nom de la categoria.
     * @param novaDescripcio Nova descripció de la categoria.
     */
    public void actualitzarCategoria(String requestorEmail, String nomActual, String nouNom, String novaDescripcio) {
        ctrlCategoria.actualitzarCategoria(requestorEmail, nomActual, nouNom, novaDescripcio);
        guardarDades();
    }

    /**
     * Modifica la descripció d'una categoria.
     *
     * @param requestorEmail Email de l'usuari sol·licitant.
     * @param nom            Nom de la categoria.
     * @param novaDescripcio Nova descripció.
     */
    public void modificarCategoria(String requestorEmail, String nom, String novaDescripcio) {
        ctrlCategoria.modificarCategoria(requestorEmail, nom, novaDescripcio);
        guardarDades();
    }

    /**
     * Modifica el nom i descripció d'una categoria.
     *
     * @param requestorEmail Email de l'usuari sol·licitant.
     * @param nomActual      Nom actual de la categoria.
     * @param nouNom         Nou nom de la categoria.
     * @param novaDescripcio Nova descripció.
     */
    public void modificarCategoria(String requestorEmail, String nomActual, String nouNom, String novaDescripcio) {
        ctrlCategoria.modificarCategoria(requestorEmail, nomActual, nouNom, novaDescripcio);
        guardarDades();
    }

    /**
     * Elimina una categoria.
     *
     * @param requestorEmail Email de l'usuari sol·licitant.
     * @param nom            Nom de la categoria a eliminar.
     */
    public void eliminarCategoria(String requestorEmail, String nom) {
        ctrlCategoria.eliminarCategoria(requestorEmail, nom);
        guardarDades();
    }

    // ==================== GESTIÓ D'USUARIS ====================

    /**
     * Crea un nou administrador al sistema.
     *
     * @param idUsuari ID únic de l'usuari.
     * @param nom      Nom real de l'usuari.
     * @param email    Correu electrònic (identificador d'accés).
     * @param password Contrasenya d'accés.
     * @return L'objecte Administrador creat.
     */
    public Administrador crearAdministrador(String idUsuari, String nom, String email, String password) {
        Administrador admin = ctrlUsuari.crearAdministrador(idUsuari, nom, email, password);
        guardarDades();
        return admin;
    }

    /**
     * Obté un administrador pel seu email.
     *
     * @param email Email de l'administrador.
     * @return L'administrador o null si no existeix.
     */
    public Administrador obtenirAdministrador(String email) {
        return ctrlUsuari.obtenirAdministrador(email);
    }

    /**
     * Crea un nou contestador al sistema.
     *
     * @param idUsuari ID únic de l'usuari.
     * @param nom      Nom real de l'usuari.
     * @param email    Correu electrònic (identificador d'accés).
     * @param password Contrasenya d'accés.
     * @return L'objecte Contestador creat.
     */
    public Contestador crearContestador(String idUsuari, String nom, String email, String password) {
        Contestador contestador = ctrlUsuari.crearContestador(idUsuari, nom, email, password);
        guardarDades();
        return contestador;
    }

    /**
     * Obté un contestador pel seu email.
     *
     * @param email Email del contestador.
     * @return El contestador o null si no existeix.
     */
    public Contestador obtenirContestador(String email) {
        return ctrlUsuari.obtenirContestador(email);
    }

    /**
     * Obté una llista de tots els administradors del sistema.
     *
     * @return Llista d'administradors.
     */
    public List<Administrador> obtenirTotsAdministradors() {
        return ctrlUsuari.obtenirTotsAdministradors();
    }

    /**
     * Obté una llista de tots els contestadors del sistema.
     *
     * @return Llista de contestadors.
     */
    public List<Contestador> obtenirTotsContestadors() {
        return ctrlUsuari.obtenirTotsContestadors();
    }

    /**
     * Consulta i filtra usuaris segons criteris.
     *
     * @param requestorEmail Email de l'usuari sol·licitant.
     * @param rol            Rol a filtrar (opcional).
     * @param nom            Nom a filtrar (parcial, opcional).
     * @return Llista d'usuaris que coincideixen amb el filtre.
     */
    public List<Usuari> consultarUsuaris(String requestorEmail, String rol, String nom) {
        return ctrlUsuari.consultarUsuaris(requestorEmail, rol, nom);
    }

    /**
     * Modifica les dades d'un usuari.
     *
     * @param requestorEmail Email de l'usuari sol·licitant.
     * @param currentEmail   Email actual de l'usuari a modificar.
     * @param nouNom         Nou nom.
     * @param nouEmail       Nou email.
     * @param nouPassword    Nova contrasenya.
     */
    public void modificarUsuari(String requestorEmail, String currentEmail, String nouNom, String nouEmail,
            String nouPassword) {
        ctrlUsuari.modificarUsuari(requestorEmail, currentEmail, nouNom, nouEmail, nouPassword);
        guardarDades();
    }

    /**
     * Elimina un usuari del sistema.
     *
     * @param requestorEmail Email de l'usuari sol·licitant.
     * @param email          Email de l'usuari a eliminar.
     */
    public void eliminarUsuari(String requestorEmail, String email) {
        Contestador c = ctrlUsuari.obtenirContestador(email);
        String idToDelete = (c != null) ? c.getIdUsuari() : null;

        ctrlUsuari.eliminarUsuari(requestorEmail, email);

        if (idToDelete != null) {
            try {
                ctrlPersistencia.eliminarUsuari(idToDelete);
            } catch (Exception e) {
                // Ignorar error d'eliminació física si ja no existeix
            }
        }
        guardarDades();
    }

    /**
     * Autentica un usuari al sistema.
     *
     * @param email    Correu electrònic.
     * @param password Contrasenya.
     * @return L'objecte Usuari si l'autenticació és correcta.
     */
    public Usuari autenticarUsuari(String email, String password) {
        return ctrlUsuari.autenticarUsuari(email, password);
    }

    /**
     * Tanca la sessió d'un usuari.
     *
     * @param email Email de l'usuari que tanca sessió.
     */
    public void tancarSessio(String email) {
        ctrlUsuari.tancarSessio(email);
    }

    // ==================== GESTIÓ DE RESPOSTES ====================

    /**
     * Afegeix una resposta completa a una enquesta.
     *
     * @param codiEnquesta     Codi de l'enquesta resposta.
     * @param emailContestador Email de l'usuari que respon.
     * @param respostes        Llista d'objectes RespostaAPregunta.
     * @return L'objecte RespostaAEnquesta creat.
     */
    public RespostaAEnquesta afegirRespostaAEnquesta(int codiEnquesta, String emailContestador,
            List<RespostaAPregunta> respostes) {
        RespostaAEnquesta resposta = ctrlResposta.afegirRespostaAEnquesta(codiEnquesta, emailContestador, respostes);
        guardarDades();
        return resposta;
    }

    /**
     * Importa una enquesta des d'un fitxer CSV.
     *
     * @param rutaFitxer     Camí al fitxer CSV.
     * @param requestorEmail Email de l'usuari sol·licitant.
     * @return El codi de l'enquesta importada.
     * @throws IOException si hi ha errors d'entrada/sortida.
     */
    public int importarEnquestaCSV(String rutaFitxer, String requestorEmail) throws IOException {
        int[] errors = new int[1]; // [0] = format
        Enquesta imported = ctrlPersistencia.importarEnquestaCSV(rutaFitxer, errors);
        int codi = importarEnquesta(imported, requestorEmail);

        if (errors[0] > 0) {
            throw new IOException(
                    "No s'han pogut importar " + errors[0] + " respostes a causa d'un format incorrecte.");
        }
        return codi;
    }

    /**
     * Processa la importació d'una enquesta i la guarda al sistema.
     *
     * @param imported       Objecte Enquesta importat (DTO).
     * @param requestorEmail Email de l'usuari sol·licitant.
     * @return El codi de la nova enquesta.
     */
    public int importarEnquesta(Enquesta imported, String requestorEmail) {
        try {
            Enquesta novaEnquesta = ctrlPersistencia.guardarEnquestaImportada(imported, requestorEmail);

            ctrlEnquesta.getEnquestes().put(novaEnquesta.getCodiEnquesta(), novaEnquesta);
            ctrlCategoria.afegirCategoriaCache(novaEnquesta.getCategoria());

            for (RespostaAEnquesta resp : novaEnquesta.getRespostes()) {
                ctrlUsuari.afegirUsuariCache(resp.getContestador());
            }

            return novaEnquesta.getCodiEnquesta();
        } catch (PersistenciaException e) {
            throw new RuntimeException("Error en la importació: " + e.getMessage(), e);
        }
    }

    /**
     * Afegeix una resposta utilitzant dades en format mapa (per JSON/API).
     *
     * @param codiEnquesta     Codi de l'enquesta.
     * @param emailContestador Email del contestador.
     * @param dadesRespostes   Llista de mapes amb les dades de resposta.
     */
    public void afegirRespostaAEnquestaAmbDades(int codiEnquesta, String emailContestador,
            List<Map<String, Object>> dadesRespostes) {
        ctrlResposta.afegirRespostaAEnquestaAmbDades(codiEnquesta, emailContestador, dadesRespostes);
        guardarDades();
    }

    /**
     * Crea un objecte de resposta numèrica.
     *
     * @param valor Valor respost.
     * @param max   Valor màxim possible.
     * @param min   Valor mínim possible.
     * @return Objecte RespostaAPregunta.
     */
    public RespostaAPregunta crearRespostaNumerica(int valor, int max, int min) {
        return ctrlResposta.crearRespostaNumerica(valor, max, min);
    }

    /**
     * Crea un objecte de resposta d'opció única ordenada.
     *
     * @param index      Índex de l'opció seleccionada.
     * @param numOpcions Nombre total d'opcions.
     * @return Objecte RespostaAPregunta.
     */
    public RespostaAPregunta crearRespostaUnicaOrdenada(int index, int numOpcions) {
        return ctrlResposta.crearRespostaUnicaOrdenada(index, numOpcions);
    }

    /**
     * Crea un objecte de resposta d'opció única no ordenada.
     *
     * @param index Índex de l'opció seleccionada.
     * @return Objecte RespostaAPregunta.
     */
    public RespostaAPregunta crearRespostaUnicaNoOrdenada(int index) {
        return ctrlResposta.crearRespostaUnicaNoOrdenada(index);
    }

    /**
     * Crea un objecte de resposta de conjunts no ordenats.
     *
     * @param indices    Llista d'índexs seleccionats.
     * @param numOpcions Nombre total d'opcions.
     * @return Objecte RespostaAPregunta.
     */
    public RespostaAPregunta crearRespostaConjuntsNoOrdenada(List<Integer> indices, int numOpcions) {
        return ctrlResposta.crearRespostaConjuntsNoOrdenada(indices, numOpcions);
    }

    /**
     * Crea un objecte de resposta de text lliure.
     *
     * @param text Text respost.
     * @return Objecte RespostaAPregunta.
     */
    public RespostaAPregunta crearRespostaLliure(String text) {
        return ctrlResposta.crearRespostaLliure(text);
    }

    /**
     * Obté informació estructurada de les preguntes d'una enquesta.
     *
     * @param codiEnquesta Codi de l'enquesta.
     * @return Llista de mapes amb detalls de cada pregunta.
     */
    public List<Map<String, Object>> obtenirInfoPreguntes(int codiEnquesta) {
        return ctrlEnquesta.obtenirInfoPreguntes(codiEnquesta);
    }

    /**
     * Obté informació general d'una enquesta.
     *
     * @param codiEnquesta Codi de l'enquesta.
     * @return Map amb dades de l'enquesta.
     */
    public Map<String, Object> obtenirInfoEnquesta(int codiEnquesta) {
        return ctrlEnquesta.obtenirInfoEnquesta(codiEnquesta);
    }

    /**
     * Obté informació de totes les respostes d'una enquesta.
     *
     * @param codiEnquesta Codi de l'enquesta.
     * @return Llista de mapes amb dades de les respostes.
     */
    public List<Map<String, Object>> obtenirInfoRespostes(int codiEnquesta) {
        return ctrlResposta.obtenirInfoRespostes(codiEnquesta);
    }

    /**
     * Obté la resposta d'un usuari específic a una enquesta.
     *
     * @param codiEnquesta     Codi de l'enquesta.
     * @param emailContestador Email de l'usuari.
     * @return Llista de mapes amb les respostes detallades.
     */
    public List<Map<String, Object>> obtenirRespostaUsuari(int codiEnquesta, String emailContestador) {
        return ctrlResposta.obtenirRespostaUsuari(codiEnquesta, emailContestador);
    }

    /**
     * Obté informació detallada d'un clustering.
     *
     * @param idClustering Identificador del clustering.
     * @return Map amb la informació del clustering.
     */
    public Map<String, Object> obtenirInfoClustering(String idClustering) {
        return ctrlClustering.obtenirInfoClustering(idClustering);
    }

    /**
     * Obté els identificadors de tots els clusterings existents.
     *
     * @return Llista d'IDs de clusterings.
     */
    public List<String> obtenirIdsClusterings() {
        return new ArrayList<>(ctrlClustering.getAllClusterings().keySet());
    }

    // ==================== GESTIÓ DE CLUSTERING ====================

    /**
     * Executa l'algoritme de clustering sobre una enquesta.
     *
     * @param codiEnquesta   Codi de l'enquesta.
     * @param k              Nombre de clústers (null per automàtic).
     * @param nomAlgoritme   Algoritme a utilitzar.
     * @param tipusDistancia Tipus de distància (ENUM).
     * @return ID del nou clustering generat.
     */
    public String executarClustering(int codiEnquesta, Integer k, String nomAlgoritme, TipusDistancia tipusDistancia) {
        String idClustering = ctrlClustering.executarClustering(codiEnquesta, k, nomAlgoritme, tipusDistancia);
        guardarDades();
        return idClustering;
    }

    /**
     * Executa clustering (sobrecàrrega amb k primitiu).
     *
     * @param codiEnquesta   Codi de l'enquesta.
     * @param k              Nombre de clústers.
     * @param nomAlgoritme   Algoritme a utilitzar.
     * @param tipusDistancia Tipus de distància (ENUM).
     * @return ID del nou clustering generat.
     */
    public String executarClustering(int codiEnquesta, int k, String nomAlgoritme, TipusDistancia tipusDistancia) {
        return executarClustering(codiEnquesta, Integer.valueOf(k), nomAlgoritme, tipusDistancia);
    }

    /**
     * Executa clustering amb distància per defecte.
     *
     * @param codiEnquesta Codi de l'enquesta.
     * @param k            Nombre de clústers.
     * @param nomAlgoritme Algoritme a utilitzar.
     * @return ID del nou clustering generat.
     */
    public String executarClustering(int codiEnquesta, int k, String nomAlgoritme) {
        String idClustering = ctrlClustering.executarClustering(codiEnquesta, k, nomAlgoritme);
        guardarDades();
        return idClustering;
    }

    /**
     * Executa clustering especificant distància com string.
     *
     * @param codiEnquesta      Codi de l'enquesta.
     * @param k                 Nombre de clústers.
     * @param nomAlgoritme      Algoritme a utilitzar.
     * @param tipusDistanciaStr Distància ("EUCLIDIANA", "MANHATTAN").
     * @return ID del nou clustering generat.
     */
    public String executarClustering(int codiEnquesta, Integer k, String nomAlgoritme, String tipusDistanciaStr) {
        String idClustering = ctrlClustering.executarClustering(codiEnquesta, k, nomAlgoritme, tipusDistanciaStr);
        guardarDades();
        return idClustering;
    }

    /**
     * Avalua un clustering amb el coeficient de Silhouette.
     *
     * @param idClustering ID del clustering.
     * @return Valor del coeficient de Silhouette.
     */
    public double avaluarClustering(String idClustering) {
        return ctrlClustering.avaluarClustering(idClustering);
    }

    /**
     * Obté un objecte Clustering directament.
     *
     * @param idClustering ID del clustering.
     * @return Objecte Clustering o null.
     */
    public Clustering obtenirClustering(String idClustering) {
        return ctrlClustering.getClustering(idClustering);
    }

    /**
     * Obté tots els objectes Clustering.
     *
     * @return Map amb ID i objecte Clustering.
     */
    public Map<String, Clustering> obtenirTotsClusterings() {
        return ctrlClustering.getAllClusterings();
    }

    /**
     * Esborra un clustering de memòria i persistència.
     *
     * @param idClustering ID del clustering a esborrar.
     * @return true si s'ha esborrat amb èxit.
     */
    public boolean esborrarClustering(String idClustering) {
        boolean esborrat = ctrlClustering.esborrarClustering(idClustering);
        if (esborrat) {
            try {
                ctrlPersistencia.eliminarClustering(idClustering);
            } catch (Exception e) {
                System.err.println("Error eliminant clustering de la persistència: " + e.getMessage());
            }
        }
        return esborrat;
    }

    /**
     * Configura l'avaluació automàtica del clustering.
     *
     * @param avaluarAutomaticament true per activar, false per desactivar.
     */
    public void setAvaluarAutomaticament(boolean avaluarAutomaticament) {
        ctrlClustering.setAvaluarAutomaticament(avaluarAutomaticament);
    }

    /**
     * Comprova si l'avaluació automàtica està activada.
     *
     * @return true si està activada.
     */
    public boolean isAvaluarAutomaticament() {
        return ctrlClustering.isAvaluarAutomaticament();
    }

    // ==================== IMPORTACIÓ/EXPORTACIÓ CSV ====================

    /**
     * Importa una enquesta des d'un fitxer CSV (mètode simplificat).
     *
     * @param rutaFitxer Camí al fitxer.
     * @return Codi de l'enquesta importada.
     * @throws IOException si hi ha errors.
     */
    public int importarEnquestaCSV(String rutaFitxer) throws IOException {
        int[] formatErrors = new int[1];
        Enquesta imported = ctrlPersistencia.importarEnquestaCSV(rutaFitxer, formatErrors);
        int nouCodi = ctrlEnquesta.importarEnquesta(imported);

        if (imported.getRespostes() != null && !imported.getRespostes().isEmpty()) {
            List<Map.Entry<String, List<RespostaAPregunta>>> dadesRespostes = new ArrayList<>();
            for (RespostaAEnquesta r : imported.getRespostes()) {
                dadesRespostes.add(Map.entry(r.getContestador().getEmail(), r.getRespostes()));
            }
            // Passing a dummy error array as we've already counted parsing errors?
            // Actually, internal logic might have more errors. Let's track them.
            int[] internalErrors = new int[2];
            ctrlResposta.importarRespostesRaw(nouCodi, dadesRespostes, internalErrors);
            formatErrors[0] += internalErrors[0];
        }

        guardarDades(); // Save valuable data first!

        if (formatErrors[0] > 0) {
            throw new IOException("No s'han pogut importar algunes respostes a causa d'un format incorrecte.");
        }

        return nouCodi;
    }

    /**
     * Exporta una enquesta a CSV.
     *
     * @param codiEnquesta Codi de l'enquesta.
     * @param rutaFitxer   Ruta destí.
     * @throws IOException si hi ha errors.
     */
    public void exportarEnquestaCSV(int codiEnquesta, String rutaFitxer) throws IOException {
        Enquesta enquesta = ctrlEnquesta.obtenirEnquesta(codiEnquesta);
        if (enquesta == null)
            throw new IllegalArgumentException("Enquesta " + codiEnquesta + " no existeix");
        ctrlPersistencia.exportarEnquestaCSV(enquesta, rutaFitxer);
    }

    /**
     * Exporta els resultats (respostes) d'una enquesta a CSV.
     *
     * @param codiEnquesta Codi de l'enquesta.
     * @param rutaFitxer   Ruta destí.
     * @throws IOException si hi ha errors.
     */
    public void exportarResultats(int codiEnquesta, String rutaFitxer) throws IOException {
        Enquesta enquesta = ctrlEnquesta.obtenirEnquesta(codiEnquesta);
        if (enquesta == null)
            throw new IllegalArgumentException("Enquesta " + codiEnquesta + " no existeix");
        if (enquesta.getNumRespostes() == 0)
            throw new IllegalArgumentException("L'enquesta no té respostes");

        ctrlPersistencia.exportarResultats(enquesta, rutaFitxer);
    }

    /**
     * Exporta la resposta d'un contestador específic a CSV.
     *
     * @param codiEnquesta     Codi de l'enquesta.
     * @param emailContestador Email del contestador.
     * @param rutaFitxer       Ruta destí.
     * @throws IOException si hi ha errors.
     */
    public void exportarRespostaContestadorCSV(int codiEnquesta, String emailContestador, String rutaFitxer)
            throws IOException {
        Enquesta enquesta = ctrlEnquesta.obtenirEnquesta(codiEnquesta);
        if (enquesta == null)
            throw new IllegalArgumentException("Enquesta " + codiEnquesta + " no existeix");

        RespostaAEnquesta target = null;
        for (RespostaAEnquesta r : enquesta.getRespostes()) {
            if (r.getContestador().getEmail().equals(emailContestador)) {
                target = r;
                break;
            }
        }
        if (target == null)
            throw new IllegalArgumentException(
                    "L'usuari " + emailContestador + " no ha respost l'enquesta " + codiEnquesta);

        ctrlPersistencia.exportarRespostaContestadorCSV(target, rutaFitxer);
    }

    /**
     * Exporta un clustering a CSV.
     *
     * @param idClustering ID del clustering.
     * @param rutaFitxer   Ruta destí.
     * @throws IOException si hi ha errors.
     */
    public void exportarClusteringCSV(String idClustering, String rutaFitxer) throws IOException {
        Clustering c = ctrlClustering.getClustering(idClustering);
        if (c == null)
            throw new IllegalArgumentException("Clustering " + idClustering + " no existeix");

        ctrlPersistencia.exportarClusteringCSV(c, rutaFitxer);
    }

    /**
     * Importa respostes massives a una enquesta des de CSV (Admin).
     *
     * @param codiEnquesta Codi de l'enquesta.
     * @param pathFitxer   Ruta del fitxer CSV.
     * @throws IOException si hi ha errors.
     */
    public void importarRespostesCSV(int codiEnquesta, String pathFitxer) throws IOException {
        int[] errors = new int[2]; // [0] = format, [1] = duplicat
        List<Map.Entry<String, List<RespostaAPregunta>>> imported = ctrlPersistencia.importarRespostesCSV(pathFitxer,
                errors);
        ctrlResposta.importarRespostesRaw(codiEnquesta, imported, errors);
        guardarDades();

        StringBuilder errorMsg = new StringBuilder();
        if (errors[0] > 0) {
            errorMsg.append(errors[0] + " respostes no s'han importat perquè el format és incorrecte.");
        }
        if (errors[1] > 0) {
            if (errorMsg.length() > 0)
                errorMsg.append("\n\n");
            errorMsg.append(
                    errors[1] + " respostes s'han descartat perquè l'usuari ja havia respost l'enquesta anteriorment.");
        }

        if (errorMsg.length() > 0) {
            throw new IOException(errorMsg.toString());
        }
    }

    /**
     * Importa la resposta pròpia d'un contestador des de CSV.
     *
     * @param codiEnquesta     Codi de l'enquesta.
     * @param emailContestador Email del contestador.
     * @param pathFitxer       Ruta del fitxer CSV.
     * @throws IOException si hi ha errors.
     */
    public void importarMevaRespostaCSV(int codiEnquesta, String emailContestador, String pathFitxer)
            throws IOException {
        Enquesta enquesta = ctrlEnquesta.obtenirEnquesta(codiEnquesta);
        if (enquesta == null)
            throw new IllegalArgumentException("Enquesta " + codiEnquesta + " no existeix");

        Contestador contestador = ctrlUsuari.obtenirContestador(emailContestador);
        if (contestador == null)
            throw new IllegalArgumentException("Contestador " + emailContestador + " no existeix");

        int[] errors = new int[2]; // [0] = format, [1] = duplicat
        List<Map.Entry<String, List<RespostaAPregunta>>> imported = ctrlPersistencia.importarRespostesCSV(pathFitxer,
                errors);

        List<Map.Entry<String, List<RespostaAPregunta>>> meva = new ArrayList<>();
        boolean found = false;
        for (Map.Entry<String, List<RespostaAPregunta>> entry : imported) {
            if (entry.getKey().equals(emailContestador)) {
                meva.add(entry);
                found = true;
                break;
            }
        }

        if (!found)
            throw new IllegalArgumentException("No s'ha trobat resposta per " + emailContestador);

        ctrlResposta.importarRespostesRaw(codiEnquesta, meva, errors);

        guardarDades();

        StringBuilder errorMsg = new StringBuilder();
        if (errors[0] > 0) {
            errorMsg.append(errors[0] + " errors. La teva resposta no s'ha importat perquè el format és incorrecte.");
        }
        if (errors[1] > 0) {
            if (errorMsg.length() > 0)
                errorMsg.append("\n\n");
            errorMsg.append(errors[1]
                    + " intents duplicats. La teva resposta s'ha descartat perquè ja havies respost l'enquesta anteriorment.");
        }

        if (errorMsg.length() > 0) {
            throw new IOException(errorMsg.toString());
        }
    }
}
