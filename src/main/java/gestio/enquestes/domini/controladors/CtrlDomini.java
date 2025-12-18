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
 * 
 * - CtrlImportacioExportacio: importació i exportació de dades en format CSV
 * 
 * Aquest controlador també gestiona la persistència de dades.
 * 
 * @author Marcel Sanz Magnusson
 */
public class CtrlDomini {

    // Controladors
    private CtrlClustering ctrlClustering;
    /** Controlador de clustering */
    private CtrlUsuari ctrlUsuari;
    /** Controlador d'usuaris */
    private CtrlEnquesta ctrlEnquesta;
    /** Controlador d'enquestes */
    private CtrlCategoria ctrlCategoria;
    /** Controlador de categories */
    private CtrlResposta ctrlResposta;
    /** Controlador de respostes */
    private CtrlPersistencia ctrlPersistencia;
    /** Controlador de persistència */

    // Models de dades (mantenim per compatibilitat i persistència)
    private Map<Integer, Enquesta> enquestes;
    /** Map d'enquestes */
    private Map<String, Categoria> categories;

    /** Map de categories */

    /**
     * Constructor que inicialitza el controlador de domini i carrega les dades
     * persistides.
     * La persistència és obligatòria: si hi ha errors, es llança una excepció.
     *
     * @throws RuntimeException si no es pot inicialitzar la persistència
     */
    public CtrlDomini() {
        try {
            this.ctrlPersistencia = new CtrlPersistencia();
        } catch (Exception e) {
            // La persistència és obligatòria, no podem continuar sense ella
            throw new RuntimeException("Error crític: No s'ha pogut inicialitzar la persistència. " +
                    "L'aplicació no pot funcionar sense persistència de dades.", e);
        }

        this.ctrlClustering = new CtrlClustering();
        this.ctrlUsuari = new CtrlUsuari();
        this.ctrlCategoria = new CtrlCategoria(ctrlUsuari);
        this.enquestes = new HashMap<>();
        this.categories = new HashMap<>();
        this.ctrlEnquesta = new CtrlEnquesta(ctrlUsuari, ctrlCategoria);
        this.ctrlResposta = new CtrlResposta(ctrlEnquesta, ctrlUsuari);

        // Inicialitzar referències entre controladors
        ctrlEnquesta.setEnquestes(enquestes);
        ctrlCategoria.setCategories(categories);
        ctrlCategoria.setEnquestes(enquestes);
        ctrlClustering.setEnquestes(enquestes);
        ctrlClustering.setEnquestes(enquestes);

        // Carregar dades persistides
        carregarDades();
    }

    /**
     * Carrega totes les dades des de la persistència.
     * La persistència és obligatòria, per tant sempre ha d'estar disponible.
     *
     * @throws RuntimeException si hi ha errors carregant les dades
     */
    private void carregarDades() {
        try {
            // Carregar categories
            List<Categoria> categoriesCarregades = ctrlPersistencia.carregarCategories();
            for (Categoria categoria : categoriesCarregades) {
                categories.put(categoria.getNom().toLowerCase(), categoria);
            }

            // Carregar usuaris (utilitzem els mètodes de creació, però només si no
            // existeixen)
            List<Usuari> usuarisCarregats = ctrlPersistencia.carregarUsuaris();
            for (Usuari usuariCarregat : usuarisCarregats) {
                // Crear o recuperar l'usuari dins de ctrlUsuari
                if (!ctrlUsuari.existeixUsuari(usuariCarregat.getEmail())) {
                    if (usuariCarregat instanceof Administrador) {
                        Administrador adminCarregat = (Administrador) usuariCarregat;
                        try {
                            ctrlUsuari.crearAdministrador(
                                    adminCarregat.getIdUsuari(), adminCarregat.getNom(), adminCarregat.getEmail(),
                                    adminCarregat.getPassword());
                        } catch (IllegalArgumentException e) {
                            // Usuari ja existeix, ignorar
                        }
                    } else if (usuariCarregat instanceof Contestador) {
                        Contestador contCarregat = (Contestador) usuariCarregat;
                        try {
                            ctrlUsuari.crearContestador(
                                    contCarregat.getIdUsuari(), contCarregat.getNom(), contCarregat.getEmail(),
                                    contCarregat.getPassword());
                        } catch (IllegalArgumentException e) {
                            // Usuari ja existeix, ignorar
                        }
                    }
                } else {
                    // Ja existeix: recuperar i sincronitzar estat actiu
                    // Ja existeix: ignorem l'estat anterior (no es controla activitat)
                    // simplement mantenim les dades carregades actuals.
                }
            }

            // Carregar enquestes
            List<Enquesta> enquestesCarregades = ctrlPersistencia.carregarEnquestes();
            int maxCodiEnquesta = 0;
            for (Enquesta enquesta : enquestesCarregades) {
                // Restaurar referència de categoria: assegurar que apunta al objecte Categoria
                // del mapa
                if (enquesta.getCategoria() != null) {
                    Categoria categoriaReal = categories.get(enquesta.getCategoria().getNom().toLowerCase());
                    if (categoriaReal != null) {
                        // Actualitzar la referència al objecte Categoria del mapa
                        enquesta.actualitzarReferenciaCategoria(categoriaReal);
                    }
                }

                enquestes.put(enquesta.getCodiEnquesta(), enquesta);

                // Actualitzar el màxim codi d'enquesta per inicialitzar correctament nextCodi
                if (enquesta.getCodiEnquesta() > maxCodiEnquesta) {
                    maxCodiEnquesta = enquesta.getCodiEnquesta();
                }

                // Les preguntes ja tenen la referència a l'enquesta quan es carreguen

                // Carregar i restaurar respostes
                List<RespostaAEnquesta> respostes = ctrlPersistencia.carregarRespostes(enquesta.getCodiEnquesta());
                for (RespostaAEnquesta resposta : respostes) {
                    // Restaurar referències - usar email del contestador placeholder
                    String emailContestador = resposta.getContestador().getEmail();
                    Contestador contestador = ctrlUsuari.obtenirContestador(emailContestador);

                    if (contestador == null) {
                        // Usuari eliminat: creem un contestador "fantasma" per mantenir la resposta
                        // El marquem com a eliminat al nom per claredat
                        contestador = new Contestador(
                                "del_" + emailContestador.split("@")[0], // ID temporal
                                "Usuari Eliminat", // Nom indicatiu
                                emailContestador,
                                "password" // Password placeholder
                        );
                        // No l'afegim a ctrlUsuari, així no es guardarà a usuaris.csv però sí a memòria
                        // per les respostes
                    }

                    resposta = new RespostaAEnquesta(contestador, enquesta, resposta.getRespostes());
                    enquesta.afegirResposta(resposta);
                    contestador.afegirResposta(resposta);
                }
            }

            // Inicialitzar correctament el generador d'IDs per assegurar que siguin
            // consecutius
            Enquesta.inicialitzarNextCodi(maxCodiEnquesta);

            // Carregar clusterings amb referències restaurades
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
     * La persistència és obligatòria, per tant sempre ha d'estar disponible.
     *
     * @throws RuntimeException si hi ha errors guardant les dades
     */
    private void guardarDades() {
        try {
            // Guardar categories (totes de cop per evitar duplicats)
            ctrlPersistencia.guardarTotesCategories(new ArrayList<>(categories.values()));

            // Guardar usuaris
            for (Administrador admin : ctrlUsuari.obtenirTotsAdministradors()) {
                ctrlPersistencia.guardarUsuari(admin);
            }
            for (Contestador contestador : ctrlUsuari.obtenirTotsContestadors()) {
                ctrlPersistencia.guardarUsuari(contestador);
            }

            // Guardar enquestes
            for (Enquesta enquesta : enquestes.values()) {
                ctrlPersistencia.guardarEnquesta(enquesta);

                // Guardar respostes
                for (RespostaAEnquesta resposta : enquesta.getRespostes()) {
                    ctrlPersistencia.guardarResposta(resposta, enquesta.getCodiEnquesta());
                }
            }

            // Guardar clusterings amb els seus IDs
            for (Map.Entry<String, Clustering> entry : ctrlClustering.getAllClusterings().entrySet()) {
                ctrlPersistencia.guardarClustering(entry.getKey(), entry.getValue());
            }

        } catch (Exception e) {
            throw new RuntimeException("Error crític guardant dades a persistència: " + e.getMessage(), e);
        }
    }

    // ==================== GESTIÓ D'ENQUESTES ====================

    /**
     * Crea una nova enquesta.
     *
     * @param titol        Títol de l'enquesta
     * @param descripcio   Descripció de l'enquesta
     * @param nomCategoria Nom de la categoria
     * @param creador      Nom del creador (ha de ser un administrador existent)
     * @return El codi de l'enquesta creada
     * @throws IllegalArgumentException si la categoria no existeix o el creador no
     *                                  és un administrador
     */
    public int crearEnquesta(String titol, String descripcio, String nomCategoria, String creador) {
        int codi = ctrlEnquesta.crearEnquesta(titol, descripcio, nomCategoria, creador);
        guardarDades();
        return codi;
    }

    /**
     * Obté una enquesta pel seu codi.
     *
     * @param codiEnquesta Codi de l'enquesta
     * @return L'enquesta o null si no existeix
     */
    public Enquesta obtenirEnquesta(int codiEnquesta) {
        return ctrlEnquesta.obtenirEnquesta(codiEnquesta);
    }

    public List<Enquesta> obtenirTotesEnquestes() {
        return ctrlEnquesta.obtenirTotesEnquestes();
    }

    public List<Enquesta> obtenirEnquestesNoContestades(String emailContestador) {
        return ctrlEnquesta.obtenirEnquestesNoContestades(emailContestador);
    }

    public List<Enquesta> obtenirEnquestesContestades(String emailContestador) {
        return ctrlEnquesta.obtenirEnquestesContestades(emailContestador);
    }

    public void eliminarEnquesta(int codiEnquesta) {
        ctrlEnquesta.eliminarEnquesta(codiEnquesta);
        guardarDades();
    }

    public void modificarEnquesta(int codiEnquesta, String nouTitol, String novaDescripcio, String nouNomCategoria) {
        ctrlEnquesta.modificarEnquesta(codiEnquesta, nouTitol, novaDescripcio, nouNomCategoria);
        guardarDades();
    }

    public List<Enquesta> filtrarEnquestes(String nomCategoria, String emailCreador) {
        return ctrlEnquesta.filtrarEnquestes(nomCategoria, emailCreador);
    }

    public int clonarEnquesta(int codiEnquesta) {
        int codi = ctrlEnquesta.clonarEnquesta(codiEnquesta);
        guardarDades();
        return codi;
    }

    /**
     * Afegeix una pregunta numèrica a una enquesta.
     *
     * @param codiEnquesta Codi de l'enquesta
     * @param enunciat     Enunciat de la pregunta
     * @param min          Valor mínim
     * @param max          Valor màxim
     * @throws IllegalArgumentException si l'enquesta no existeix
     */
    public void afegirPreguntaNumerica(int codiEnquesta, String enunciat, int min, int max) {
        ctrlEnquesta.afegirPreguntaNumerica(codiEnquesta, enunciat, min, max);
        guardarDades();
    }

    public void afegirPreguntaUnicaOrdenada(int codiEnquesta, String enunciat, List<String> opcions) {
        ctrlEnquesta.afegirPreguntaUnicaOrdenada(codiEnquesta, enunciat, opcions);
        guardarDades();
    }

    public void afegirPreguntaUnicaNoOrdenada(int codiEnquesta, String enunciat, List<String> opcions) {
        ctrlEnquesta.afegirPreguntaUnicaNoOrdenada(codiEnquesta, enunciat, opcions);
        guardarDades();
    }

    public void afegirPreguntaConjuntsNoOrdenada(int codiEnquesta, String enunciat, List<String> opcions) {
        ctrlEnquesta.afegirPreguntaConjuntsNoOrdenada(codiEnquesta, enunciat, opcions);
        guardarDades();
    }

    public void afegirPreguntaLliure(int codiEnquesta, String enunciat) {
        ctrlEnquesta.afegirPreguntaLliure(codiEnquesta, enunciat);
        guardarDades();
    }

    public void eliminarPregunta(int codiEnquesta, int index) {
        ctrlEnquesta.eliminarPregunta(codiEnquesta, index);
        guardarDades();
    }

    public void modificarPreguntaNumerica(int codiEnquesta, int index, String enunciat, int min, int max) {
        ctrlEnquesta.modificarPreguntaNumerica(codiEnquesta, index, enunciat, min, max);
        guardarDades();
    }

    public void modificarPreguntaUnicaOrdenada(int codiEnquesta, int index, String enunciat, List<String> opcions) {
        ctrlEnquesta.modificarPreguntaUnicaOrdenada(codiEnquesta, index, enunciat, opcions);
        guardarDades();
    }

    public void modificarPreguntaUnicaNoOrdenada(int codiEnquesta, int index, String enunciat, List<String> opcions) {
        ctrlEnquesta.modificarPreguntaUnicaNoOrdenada(codiEnquesta, index, enunciat, opcions);
        guardarDades();
    }

    public void modificarPreguntaConjuntsNoOrdenada(int codiEnquesta, int index, String enunciat,
            List<String> opcions) {
        ctrlEnquesta.modificarPreguntaConjuntsNoOrdenada(codiEnquesta, index, enunciat, opcions);
        guardarDades();
    }

    public void modificarPreguntaLliure(int codiEnquesta, int index, String enunciat) {
        ctrlEnquesta.modificarPreguntaLliure(codiEnquesta, index, enunciat);
        guardarDades();
    }

    // ==================== GESTIÓ DE CATEGORIES ====================

    /**
     * Crea una nova categoria.
     *
     * @param requestorEmail Email de l'usuari que fa la petició
     * @param nom            Nom de la categoria
     * @param descripcio     Descripció de la categoria (opcional)
     * @return La categoria creada
     * @throws IllegalArgumentException si la categoria ja existeix o l'usuari no
     *                                  és administrador
     */
    public Categoria crearCategoria(String requestorEmail, String nom, String descripcio) {
        Categoria categoria = ctrlCategoria.crearCategoria(requestorEmail, nom, descripcio);
        guardarDades();
        return categoria;
    }

    public Categoria crearCategoria(String requestorEmail, String nom) {
        return crearCategoria(requestorEmail, nom, "");
    }

    public Categoria obtenirCategoria(String nom) {
        return ctrlCategoria.obtenirCategoria(nom);
    }

    public List<Categoria> obtenirTotesCategories() {
        return ctrlCategoria.obtenirTotesCategories();
    }

    /**
     * Actualitza una categoria existent (CU08).
     *
     * @param requestorEmail Email de l'usuari que fa la petició
     * @param nomActual      Nom actual de la categoria
     * @param nouNom         Nou nom de la categoria
     * @param novaDescripcio Nova descripció
     * @throws IllegalArgumentException si la categoria no existeix, el nou nom ja
     *                                  existeix o l'usuari no és administrador
     */
    public void actualitzarCategoria(String requestorEmail, String nomActual, String nouNom, String novaDescripcio) {
        ctrlCategoria.actualitzarCategoria(requestorEmail, nomActual, nouNom, novaDescripcio);
        guardarDades();
    }

    public void modificarCategoria(String requestorEmail, String nom, String novaDescripcio) {
        ctrlCategoria.modificarCategoria(requestorEmail, nom, novaDescripcio);
        guardarDades();
    }

    public void modificarCategoria(String requestorEmail, String nomActual, String nouNom, String novaDescripcio) {
        ctrlCategoria.modificarCategoria(requestorEmail, nomActual, nouNom, novaDescripcio);
        guardarDades();
    }

    public void eliminarCategoria(String requestorEmail, String nom) {
        ctrlCategoria.eliminarCategoria(requestorEmail, nom);
        guardarDades();
    }

    // ==================== GESTIÓ D'USUARIS ====================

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
        Administrador admin = ctrlUsuari.crearAdministrador(idUsuari, nom, email, password);

        // Guardar a persistència
        guardarDades();

        return admin;
    }

    /**
     * Obté un administrador pel seu email.
     *
     * @param email Email de l'administrador
     * @return L'administrador o null si no existeix
     */
    public Administrador obtenirAdministrador(String email) {
        return ctrlUsuari.obtenirAdministrador(email);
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
        Contestador contestador = ctrlUsuari.crearContestador(idUsuari, nom, email, password);

        // Guardar a persistència
        guardarDades();

        return contestador;
    }

    /**
     * Obté un contestador pel seu email.
     *
     * @param email Email del contestador
     * @return El contestador o null si no existeix
     */
    public Contestador obtenirContestador(String email) {
        return ctrlUsuari.obtenirContestador(email);
    }

    /**
     * Obté tots els administradors.
     *
     * @return Llista immutable de tots els administradors
     */
    public List<Administrador> obtenirTotsAdministradors() {
        return ctrlUsuari.obtenirTotsAdministradors();
    }

    /**
     * Obté tots els contestadors.
     *
     * @return Llista immutable de tots els contestadors
     */
    public List<Contestador> obtenirTotsContestadors() {
        return ctrlUsuari.obtenirTotsContestadors();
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
        return ctrlUsuari.consultarUsuaris(requestorEmail, rol, nom);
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
        ctrlUsuari.modificarUsuari(requestorEmail, currentEmail, nouNom, nouEmail, nouPassword);

        // Guardar a persistència
        guardarDades();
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
        // Obtenir ID abans d'eliminar de memòria
        Contestador c = ctrlUsuari.obtenirContestador(email);
        String idToDelete = (c != null) ? c.getIdUsuari() : null;

        ctrlUsuari.eliminarUsuari(requestorEmail, email);

        // Eliminar de persistència explícitament usant l'ID
        if (idToDelete != null) {
            try {
                ctrlPersistencia.eliminarUsuari(idToDelete);
            } catch (Exception e) {
                // Ignorar si no existeix al fitxer o ja s'ha esborrat
            }
        }

        // Guardar a persistència (per si de cas hi ha altres canvis)
        guardarDades();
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
        return ctrlUsuari.autenticarUsuari(email, password);
    }

    /**
     * Tanca la sessió d'un usuari.
     *
     * @param email Email de l'usuari
     * @throws IllegalArgumentException si l'usuari no existeix o no està connectat
     */
    public void tancarSessio(String email) {
        ctrlUsuari.tancarSessio(email);
    }

    // ==================== GESTIÓ DE RESPOSTES ====================

    /**
     * Afegeix una resposta a una enquesta.
     *
     * @param codiEnquesta     Codi de l'enquesta
     * @param emailContestador Email del contestador
     * @param respostes        Llista de respostes a les preguntes
     * @return La resposta a l'enquesta creada
     * @throws IllegalArgumentException si l'enquesta o el contestador no existeixen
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
     * @param rutaFitxer     Ruta del fitxer CSV
     * @param requestorEmail Email de l'usuari que fa la petició
     * @return Codi de l'enquesta importada
     * @throws IOException si hi ha errors de lectura
     */
    public int importarEnquestaCSV(String rutaFitxer, String requestorEmail) throws IOException {
        Enquesta imported = ctrlPersistencia.importarEnquestaCSV(rutaFitxer);
        return importarEnquesta(imported, requestorEmail);
    }

    /**
     * Importa una enquesta des d'un objecte Enquesta (DTO).
     * S'encarrega de crear la categoria si no existeix, crear l'enquesta i afegir
     * les preguntes.
     * 
     * @param imported       L'objecte Enquesta amb les dades a importar
     * @param requestorEmail Email de l'usuari que fa la petició
     * @return El codi de la nova enquesta
     */
    public int importarEnquesta(Enquesta imported, String requestorEmail) {
        try {
            // Delegar la lògica de creació i persistència a CtrlPersistencia
            Enquesta novaEnquesta = ctrlPersistencia.guardarEnquestaImportada(imported, requestorEmail);

            // Sincronitzar estat en memòria (caches)
            ctrlEnquesta.getEnquestes().put(novaEnquesta.getCodiEnquesta(), novaEnquesta);
            ctrlCategoria.afegirCategoriaCache(novaEnquesta.getCategoria());

            // Sincronitzar usuaris nous (contestadors creats durant importació)
            for (RespostaAEnquesta resp : novaEnquesta.getRespostes()) {
                ctrlUsuari.afegirUsuariCache(resp.getContestador());
            }

            return novaEnquesta.getCodiEnquesta();
        } catch (PersistenciaException e) {
            System.err.println("Error important enquesta: " + e.getMessage());
            // Retornem -1 o llancem excepció runtime si cal, però mantenim signatura per
            // ara
            throw new RuntimeException("Error en la importació: " + e.getMessage(), e);
        }
    }

    /**
     * Afegeix una resposta a una enquesta utilitzant dades estructurades.
     *
     * @param codiEnquesta     Codi de l'enquesta
     * @param emailContestador Email del contestador
     * @param dadesRespostes   Llista de mapes amb les dades de cada resposta
     *                         Cada mapa ha de contenir:
     *                         - "tipus": String amb el tipus de pregunta
     *                         ("PreguntaNumerica", "PreguntaUnicaOrdenada", etc.)
     *                         - Per PreguntaNumerica: "valor" (int), "valorMax"
     *                         (int), "valorMin" (int)
     *                         - Per PreguntaUnicaOrdenada: "index" (int),
     *                         "numOpcions" (int)
     *                         - Per PreguntaUnicaNoOrdenada: "index" (int)
     *                         - Per PreguntaConjuntsNoOrdenada: "indices"
     *                         (List<Integer>), "numOpcions" (int)
     *                         - Per PreguntaLliure: "text" (String)
     * @throws IllegalArgumentException si l'enquesta o el contestador no
     *                                  existeixen, o si les dades són invàlides
     */
    public void afegirRespostaAEnquestaAmbDades(int codiEnquesta, String emailContestador,
            List<Map<String, Object>> dadesRespostes) {
        ctrlResposta.afegirRespostaAEnquestaAmbDades(codiEnquesta, emailContestador, dadesRespostes);
        guardarDades();
    }

    /**
     * Crea una resposta numèrica.
     *
     * @param valor Valor numèric
     * @param max   Valor màxim
     * @param min   Valor mínim
     * @return La resposta creada
     */
    public RespostaAPregunta crearRespostaNumerica(int valor, int max, int min) {
        return ctrlResposta.crearRespostaNumerica(valor, max, min);
    }

    public RespostaAPregunta crearRespostaUnicaOrdenada(int index, int numOpcions) {
        return ctrlResposta.crearRespostaUnicaOrdenada(index, numOpcions);
    }

    public RespostaAPregunta crearRespostaUnicaNoOrdenada(int index) {
        return ctrlResposta.crearRespostaUnicaNoOrdenada(index);
    }

    public RespostaAPregunta crearRespostaConjuntsNoOrdenada(List<Integer> indices, int numOpcions) {
        return ctrlResposta.crearRespostaConjuntsNoOrdenada(indices, numOpcions);
    }

    public RespostaAPregunta crearRespostaLliure(String text) {
        return ctrlResposta.crearRespostaLliure(text);
    }

    /**
     * Obté informació sobre les preguntes d'una enquesta.
     *
     * @param codiEnquesta Codi de l'enquesta
     * @return Llista de mapes amb informació de cada pregunta
     * @throws IllegalArgumentException si l'enquesta no existeix
     */
    public List<Map<String, Object>> obtenirInfoPreguntes(int codiEnquesta) {
        return ctrlEnquesta.obtenirInfoPreguntes(codiEnquesta);
    }

    public Map<String, Object> obtenirInfoEnquesta(int codiEnquesta) {
        return ctrlEnquesta.obtenirInfoEnquesta(codiEnquesta);
    }

    public List<Map<String, Object>> obtenirInfoRespostes(int codiEnquesta) {
        return ctrlResposta.obtenirInfoRespostes(codiEnquesta);
    }

    public List<Map<String, Object>> obtenirRespostaUsuari(int codiEnquesta, String emailContestador) {
        return ctrlResposta.obtenirRespostaUsuari(codiEnquesta, emailContestador);
    }

    /**
     * Obté informació sobre un clustering.
     *
     * @param idClustering ID del clustering
     * @return Map amb informació del clustering o null si no existeix
     */
    public Map<String, Object> obtenirInfoClustering(String idClustering) {
        return ctrlClustering.obtenirInfoClustering(idClustering);
    }

    /**
     * Obté la llista d'IDs de tots els clusterings.
     *
     * @return Llista d'IDs de clusterings
     */
    public List<String> obtenirIdsClusterings() {
        return new ArrayList<>(ctrlClustering.getAllClusterings().keySet());
    }

    // ==================== GESTIÓ DE CLUSTERING ====================

    /**
     * Executa clustering sobre una enquesta.
     *
     * @param codiEnquesta   Codi de l'enquesta a clusteritzar
     * @param k              Nombre de clusters (null per selecció automàtica)
     * @param nomAlgoritme   Nom de l'algoritme de clustering
     * @param tipusDistancia Tipus de distància global
     * @return ID del clustering creat
     * @throws IllegalArgumentException si l'enquesta no existeix o no té respostes
     */
    public String executarClustering(int codiEnquesta, Integer k, String nomAlgoritme, TipusDistancia tipusDistancia) {
        String idClustering = ctrlClustering.executarClustering(codiEnquesta, k, nomAlgoritme, tipusDistancia);
        guardarDades();
        return idClustering;
    }

    /**
     * Executa clustering sobre una enquesta (sobrecàrrega per compatibilitat amb
     * int k).
     *
     * @param codiEnquesta   Codi de l'enquesta a clusteritzar
     * @param k              Nombre de clusters
     * @param nomAlgoritme   Nom de l'algoritme de clustering
     * @param tipusDistancia Tipus de distància global
     * @return ID del clustering creat
     * @throws IllegalArgumentException si l'enquesta no existeix o no té respostes
     */
    public String executarClustering(int codiEnquesta, int k, String nomAlgoritme, TipusDistancia tipusDistancia) {
        return executarClustering(codiEnquesta, Integer.valueOf(k), nomAlgoritme, tipusDistancia);
    }

    /**
     * Executa clustering utilitzant la distància Manhattan per defecte.
     *
     * @param codiEnquesta Codi de l'enquesta a clusteritzar
     * @param k            Nombre de clusters
     * @param nomAlgoritme Nom de l'algoritme de clustering
     * @return ID del clustering creat
     */
    public String executarClustering(int codiEnquesta, int k, String nomAlgoritme) {
        String idClustering = ctrlClustering.executarClustering(codiEnquesta, k, nomAlgoritme);
        guardarDades();
        return idClustering;
    }

    /**
     * Executa clustering sobre una enquesta utilitzant un String per especificar el
     * tipus de distància.
     *
     * @param codiEnquesta      Codi de l'enquesta a clusteritzar
     * @param k                 Nombre de clusters (null per selecció automàtica)
     * @param nomAlgoritme      Nom de l'algoritme de clustering
     * @param tipusDistanciaStr Tipus de distància com a String ("MANHATTAN" o
     *                          "EUCLIDIANA")
     * @return ID del clustering creat
     * @throws IllegalArgumentException si l'enquesta no existeix, no té respostes,
     *                                  o el tipus de distància és invàlid
     */
    public String executarClustering(int codiEnquesta, Integer k, String nomAlgoritme, String tipusDistanciaStr) {
        String idClustering = ctrlClustering.executarClustering(codiEnquesta, k, nomAlgoritme, tipusDistanciaStr);
        guardarDades();
        return idClustering;
    }

    /**
     * Avalua un clustering existent amb el Coeficient de Silhouette.
     *
     * @param idClustering ID del clustering
     * @return Coeficient de Silhouette
     */
    public double avaluarClustering(String idClustering) {
        return ctrlClustering.avaluarClustering(idClustering);
    }

    /**
     * Obté un clustering pel seu ID.
     *
     * @param idClustering ID del clustering
     * @return El clustering o null si no existeix
     */
    public Clustering obtenirClustering(String idClustering) {
        return ctrlClustering.getClustering(idClustering);
    }

    /**
     * Obté tots els clusterings.
     *
     * @return Map immutable amb tots els clusterings
     */
    public Map<String, Clustering> obtenirTotsClusterings() {
        return ctrlClustering.getAllClusterings();
    }

    /**
     * Esborra un clustering.
     *
     * @param idClustering ID del clustering a esborrar
     * @return true si s'ha esborrat correctament, false si no existeix
     */
    public boolean esborrarClustering(String idClustering) {
        boolean esborrat = ctrlClustering.esborrarClustering(idClustering);
        if (esborrat) {
            // Eliminar també de la persistència
            try {
                ctrlPersistencia.eliminarClustering(idClustering);
            } catch (Exception e) {
                System.err.println("Error eliminant clustering de la persistència: " + e.getMessage());
                // No llançar excepció perquè ja s'ha eliminat de memòria
            }
        }
        return esborrat;
    }

    /**
     * Configura si s'ha d'avaluar automàticament el clustering després
     * d'executar-lo.
     *
     * @param avaluarAutomaticament true per avaluar automàticament, false altrament
     */
    public void setAvaluarAutomaticament(boolean avaluarAutomaticament) {
        ctrlClustering.setAvaluarAutomaticament(avaluarAutomaticament);
    }

    /**
     * Obté si s'avalua automàticament el clustering.
     *
     * @return true si s'avalua automàticament, false altrament
     */
    public boolean isAvaluarAutomaticament() {
        return ctrlClustering.isAvaluarAutomaticament();
    }

    // ==================== IMPORTACIÓ/EXPORTACIÓ CSV ====================

    public int importarEnquestaCSV(String rutaFitxer) throws IOException {
        // 1. Persistència: Llegir fitxer i obtenir objecte DTO
        Enquesta imported = ctrlPersistencia.importarEnquestaCSV(rutaFitxer);

        // 2. Domini: Reconciliar i crear entitats
        int nouCodi = ctrlEnquesta.importarEnquesta(imported);

        // 3. Domini: Processar respostes importades (si n'hi ha)
        if (imported.getRespostes() != null && !imported.getRespostes().isEmpty()) {
            // Convertim les respostes importades al format que entén CtrlResposta per
            // importació massiva
            List<Map.Entry<String, List<RespostaAPregunta>>> dadesRespostes = new ArrayList<>();
            for (RespostaAEnquesta r : imported.getRespostes()) {
                dadesRespostes.add(Map.entry(r.getContestador().getEmail(), r.getRespostes()));
            }
            ctrlResposta.importarRespostesRaw(nouCodi, dadesRespostes);
        }

        guardarDades(); // Persist changes
        return nouCodi;
    }

    public void exportarEnquestaCSV(int codiEnquesta, String rutaFitxer) throws IOException {
        Enquesta enquesta = ctrlEnquesta.obtenirEnquesta(codiEnquesta);
        if (enquesta == null)
            throw new IllegalArgumentException("Enquesta " + codiEnquesta + " no existeix");
        ctrlPersistencia.exportarEnquestaCSV(enquesta, rutaFitxer);
    }

    /**
     * Exporta els resultats d'una enquesta a CSV (CU17 - opcional).
     *
     * @param codiEnquesta Codi de l'enquesta
     * @param rutaFitxer   Ruta del fitxer CSV de sortida
     * @throws IOException              si hi ha error escrivint el fitxer
     * @throws IllegalArgumentException si l'enquesta no té respostes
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
     * Exporta la resposta d'un contestador a una enquesta a CSV (CU23).
     *
     * @param codiEnquesta     Codi de l'enquesta
     * @param emailContestador Email del contestador
     * @param rutaFitxer       Ruta del fitxer CSV de sortida
     * @throws IOException              si hi ha error escrivint el fitxer
     * @throws IllegalArgumentException si l'enquesta o contestador no existeixen o
     *                                  no hi ha resposta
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
     * Exporta un clustering a un fitxer CSV (CU30).
     * 
     * Format del fitxer:
     * - Secció 1: Configuració (k, algorisme, distància, mètriques)
     * - Secció 2: Centroides de cada cluster
     * - Secció 3: Membres de cada cluster
     *
     * @param idClustering ID del clustering a exportar
     * @param rutaFitxer   Ruta del fitxer CSV de sortida
     * @throws IOException              si hi ha error escrivint el fitxer
     * @throws IllegalArgumentException si el clustering no existeix
     */
    public void exportarClusteringCSV(String idClustering, String rutaFitxer) throws IOException {
        Clustering c = ctrlClustering.getClustering(idClustering);
        if (c == null)
            throw new IllegalArgumentException("Clustering " + idClustering + " no existeix");

        ctrlPersistencia.exportarClusteringCSV(c, rutaFitxer);
    }

    /**
     * Importa respostes a una enquesta existent des d'un fitxer CSV (CU19).
     * NOMÉS PER ADMINISTRADORS: Permet importar múltiples respostes.
     * 
     * Suporta dos formats:
     * 1. Format amb capçalera CONTESTADOR
     * 2. Format sense capçalera (només respostes)
     *
     * @param codiEnquesta Codi de l'enquesta
     * @param pathFitxer   Ruta del fitxer CSV
     * @throws IOException              si hi ha error de lectura
     * @throws IllegalArgumentException si l'enquesta no existeix o el format és
     *                                  incorrecte
     */
    public void importarRespostesCSV(int codiEnquesta, String pathFitxer) throws IOException {
        // 1. Persistència: Llegir fitxer i obtenir dades raw
        List<Map.Entry<String, List<RespostaAPregunta>>> imported = ctrlPersistencia.importarRespostesCSV(pathFitxer);

        // 2. Domini: Processar les dades
        ctrlResposta.importarRespostesRaw(codiEnquesta, imported);

        guardarDades();
    }

    /**
     * Importa la resposta d'un contestador des d'un fitxer CSV.
     * NOMÉS PER CONTESTADORS: Permet importar només UNA resposta (la pròpia).
     * 
     * Format del fitxer: Una sola línia amb les respostes separades per comes.
     * Exemple: 4, vermell, futbol, lectura;música, comentari
     * 
     * @param codiEnquesta     Codi de l'enquesta
     * @param emailContestador Email del contestador que importa la resposta
     * @param pathFitxer       Ruta del fitxer CSV
     * @throws IOException              si hi ha error de lectura
     * @throws IllegalArgumentException si l'enquesta no existeix, el contestador no
     *                                  existeix,
     *                                  ja ha respost, o el format és incorrecte
     */
    public void importarMevaRespostaCSV(int codiEnquesta, String emailContestador, String pathFitxer)
            throws IOException {
        // 1. Verificació prèvia
        Enquesta enquesta = ctrlEnquesta.obtenirEnquesta(codiEnquesta);
        if (enquesta == null)
            throw new IllegalArgumentException("Enquesta " + codiEnquesta + " no existeix");

        Contestador contestador = ctrlUsuari.obtenirContestador(emailContestador);
        if (contestador == null)
            throw new IllegalArgumentException("Contestador " + emailContestador + " no existeix");

        // 2. Persistència: Llegir dades
        List<Map.Entry<String, List<RespostaAPregunta>>> imported = ctrlPersistencia.importarRespostesCSV(pathFitxer);

        // 3. Filtrar només la meva resposta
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

        // 4. Delegar al controlador de respostes
        ctrlResposta.importarRespostesRaw(codiEnquesta, meva);

        guardarDades();
    }

}
