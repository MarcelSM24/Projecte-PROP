package gestio.enquestes.presentacio;

import gestio.enquestes.domini.controladors.CtrlDomini;

import java.util.List;
import java.util.Map;
import java.io.IOException;

/**
 * Controlador de la capa de presentació.
 * Gestiona la navegació entre vistes i la comunicació amb el domini.
 *
 * @author Carles Ramon Fortuny
 */
public class CtrlPresentacio {

    /** Instància del controlador de domini. */
    private CtrlDomini ctrlDomini;

    /** Vista del menú principal de l'aplicació. */
    private VistaMenuPrincipal vistaMenuPrincipal;

    /** Vista per a la llista i gestió general d'enquestes. */
    private VistaGestioEnquestes vistaGestioEnquestes;

    /** Vista per a la configuració i visualització de resultats de clustering. */
    private VistaEnquestaActual vistaEnquestaActual;

    /** Vista per a la configuració i visualització de resultats de clustering. */
    private VistaClustering vistaClustering;

    /** Vista dinàmica per permetre a un contestador respondre una enquesta. */
    private VistaRespondreEnquesta vistaRespondreEnquesta;

    /** Vista per a la creació i gestió de categories d'enquestes. */
    private VistaGestioCategories vistaGestioCategories;

    /** Vista per a la gestió d'usuaris (administradors i contestadors). */
    private VistaGestioUsuaris vistaGestioUsuaris;

    /** Vista de l'accés al sistema. */
    private VistaLogin vistaLogin;

    /** Vista per al registre de nous usuaris. */
    private VistaRegistre vistaRegistre;

    /** Identificador de l'enquesta que s'està tractant en el flux actual. */
    private Integer idEnquestaActual;

    /** Dades de l'usuari que ha iniciat sessió correctament. */
    private Map<String, Object> usuariAutenticat;

    /**
     * Constructor que inicialitza el controlador de domini associat.
     */
    public CtrlPresentacio() {
        this.ctrlDomini = new CtrlDomini();
    }

    /**
     * Estableix l'identificador de l'enquesta activa per al seu ús en les vistes.
     * 
     * @param id L'identificador de l'enquesta.
     */
    public void setIdEnquestaActual(Integer id) {
        this.idEnquestaActual = id;
    }

    /**
     * Obté l'identificador de l'enquesta que s'està gestionant actualment.
     * 
     * @return L'ID de l'enquesta actual.
     */
    public Integer getIdEnquestaActual() {
        return this.idEnquestaActual;
    }

    /**
     * Assigna l'usuari autenticat a la sessió actual del controlador.
     * 
     * @param usuari Mapa amb la informació de l'usuari (nom, email, rol, etc.).
     */
    public void setUsuariAutenticat(Map<String, Object> usuari) {
        this.usuariAutenticat = usuari;
    }

    /**
     * Obté la informació de l'usuari que té la sessió iniciada.
     * 
     * @return Mapa amb les dades de l'usuari autenticat.
     */
    public Map<String, Object> getUsuariAutenticat() {
        return this.usuariAutenticat;
    }

    /**
     * Arranca la interfície de l'aplicació mostrant la pantalla de Login.
     */
    public void inicialitzarPresentacio() {
        sincronitzacioVistaLogin();
    }

    /**
     * Finalitza la sessió de l'usuari actual i neteja l'entorn de treball.
     */
    public void tancarSessioUsuari() {
        if (usuariAutenticat != null) {
            try {
                String email = (String) usuariAutenticat.get("email");
                ctrlDomini.tancarSessio(email);
            } catch (Exception e) {

            }
            usuariAutenticat = null;
        }

        idEnquestaActual = null;

        if (vistaMenuPrincipal != null) {
            vistaMenuPrincipal.dispose();
            vistaMenuPrincipal = null;
        }
        if (vistaGestioEnquestes != null) {
            vistaGestioEnquestes.dispose();
            vistaGestioEnquestes = null;
        }
        if (vistaEnquestaActual != null) {
            vistaEnquestaActual.dispose();
            vistaEnquestaActual = null;
        }
        if (vistaClustering != null) {
            vistaClustering.dispose();
            vistaClustering = null;
        }
        if (vistaGestioCategories != null) {
            vistaGestioCategories.dispose();
            vistaGestioCategories = null;
        }
        if (vistaGestioUsuaris != null) {
            vistaGestioUsuaris.dispose();
            vistaGestioUsuaris = null;
        }
        if (vistaRespondreEnquesta != null) {
            vistaRespondreEnquesta.dispose();
            vistaRespondreEnquesta = null;
        }
        if (vistaRegistre != null) {
            vistaRegistre.dispose();
            vistaRegistre = null;
        }

        sincronitzacioVistaLogin();
    }

    /**
     * Obté l'adreça de correu electrònic de l'usuari que té la sessió iniciada.
     *
     * @return El correu electrònic de l'usuari autenticat.
     * @throws IllegalStateException Si s'intenta accedir a l'email sense un usuari
     *                               autenticat.
     */
    public String getEmailUsuariAutenticat() {
        if (usuariAutenticat == null) {
            throw new IllegalStateException("No hi ha cap usuari autenticat");
        }
        return (String) usuariAutenticat.get("email");
    }

    /**
     * Gestiona la transició visual cap a la pantalla d'accés (Login).
     */

    /**
     * Obre el manual d'ajuda corresponent al Login.
     */
    public void obrirManualLogin() {
        obrirManual("/extres/ManualRegistreiLogin.pdf");
    }

    /**
     * Obre el manual d'ajuda corresponent al rol de l'usuari actual.
     */
    public void obrirManualRol() {
        if (usuariAutenticat != null) {
            String rol = (String) usuariAutenticat.get("rol");
            if ("Administrador".equals(rol)) {
                obrirManual("/extres/ManualAdministrador.pdf");
            } else {
                obrirManual("/extres/ManualContestador.pdf");
            }
        }
    }

    /**
     * Mètode auxiliar per obrir un fitxer PDF, compatible amb execució JAR.
     * 
     * @param resourcePath Ruta del recurs dins del classpath (ex:
     *                     /extres/manual.pdf).
     */
    private void obrirManual(String resourcePath) {
        try {
            // Intentem obtenir el recurs del classpath (dins del JAR o build folder)
            java.io.InputStream in = getClass().getResourceAsStream(resourcePath);

            if (in == null) {
                // Fallback per si estem executant des de l'IDE i el path relatiu funciona
                // (debug)
                // Encara que l'ideal es fer servir sempre getResourceAsStream
                javax.swing.JOptionPane.showMessageDialog(null,
                        "No s'ha trobat el manual al recurs: " + resourcePath, "Error",
                        javax.swing.JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Creem un fitxer temporal per poder-lo obrir amb el sistema operatiu
            java.io.File tempFile = java.io.File.createTempFile("manual_temp", ".pdf");
            tempFile.deleteOnExit(); // Neteja automàtica en tancar l'app

            // Copiem el contingut del recurs al fitxer temporal
            java.nio.file.Files.copy(in, tempFile.toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            in.close();

            // Obrim el fitxer temporal
            if (java.awt.Desktop.isDesktopSupported()) {
                java.awt.Desktop.getDesktop().open(tempFile);
            } else {
                javax.swing.JOptionPane.showMessageDialog(null,
                        "No s'ha pogut obrir el manual: Desktop no suportat.", "Error",
                        javax.swing.JOptionPane.ERROR_MESSAGE);
            }

        } catch (java.io.IOException e) {
            e.printStackTrace();
            javax.swing.JOptionPane.showMessageDialog(null,
                    "Error en obrir el manual: " + e.getMessage(), "Error",
                    javax.swing.JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Gestiona la transició visual cap a la pantalla d'accés (Login).
     */
    public void sincronitzacioVistaLogin() {
        if (vistaLogin == null) {
            vistaLogin = new VistaLogin(this);
        }
        vistaLogin.ferVisible();

        if (vistaRegistre != null)
            vistaRegistre.ferInvisible();
        if (vistaMenuPrincipal != null)
            vistaMenuPrincipal.ferInvisible();
        if (vistaGestioEnquestes != null)
            vistaGestioEnquestes.ferInvisible();
        if (vistaEnquestaActual != null)
            vistaEnquestaActual.ferInvisible();
        if (vistaClustering != null)
            vistaClustering.ferInvisible();
        if (vistaGestioCategories != null)
            vistaGestioCategories.ferInvisible();
        if (vistaGestioUsuaris != null)
            vistaGestioUsuaris.ferInvisible();
    }

    /**
     * Gestiona la transició visual cap a la pantalla de registre de nous usuaris.
     */
    public void sincronitzacioVistaRegistre() {
        if (vistaRegistre == null) {
            vistaRegistre = new VistaRegistre(this);
        }
        vistaRegistre.ferVisible();

        if (vistaLogin != null)
            vistaLogin.ferInvisible();
    }

    /**
     * Activa la vista del Menú Principal de l'aplicació.
     */
    public void sincronitzacioVistaPrincipal() {
        if (vistaMenuPrincipal == null) {
            vistaMenuPrincipal = new VistaMenuPrincipal(this);
        }
        vistaMenuPrincipal.ferVisible();

        if (vistaLogin != null)
            vistaLogin.ferInvisible();
        if (vistaRegistre != null)
            vistaRegistre.ferInvisible();
        if (vistaGestioEnquestes != null)
            vistaGestioEnquestes.ferInvisible();
        if (vistaEnquestaActual != null)
            vistaEnquestaActual.ferInvisible();
        if (vistaClustering != null)
            vistaClustering.ferInvisible();
        if (vistaGestioCategories != null)
            vistaGestioCategories.ferInvisible();
        if (vistaGestioUsuaris != null)
            vistaGestioUsuaris.ferInvisible();
    }

    /**
     * Mostra la vista de gestió d'enquestes, permetent la visualització de la
     * llista
     * d'enquestes disponibles.
     */
    public void sincronitzacioVistaGestioEnquestes() {
        if (vistaGestioEnquestes == null) {
            vistaGestioEnquestes = new VistaGestioEnquestes(this);
        }
        vistaGestioEnquestes.ferVisible();
        if (vistaMenuPrincipal != null)
            vistaMenuPrincipal.ferInvisible();
        if (vistaEnquestaActual != null)
            vistaEnquestaActual.ferInvisible();
        if (vistaClustering != null)
            vistaClustering.ferInvisible();
    }

    /**
     * Prepara i mostra la vista detallada de l'enquesta actual.
     *
     * @param modoEdicio Cert si la vista ha de permetre modificacions, fals per a
     *                   només lectura.
     */
    public void sincronitzacioVistaEnquestaActual(boolean modoEdicio) {
        if (vistaEnquestaActual == null) {
            vistaEnquestaActual = new VistaEnquestaActual(this);
        }
        vistaEnquestaActual.actualitzarDades();
        vistaEnquestaActual.setModoEdicio(modoEdicio);
        vistaEnquestaActual.ferVisible();

        if (vistaGestioEnquestes != null)
            vistaGestioEnquestes.ferInvisible();
        if (vistaMenuPrincipal != null)
            vistaMenuPrincipal.ferInvisible();
    }

    /**
     * Sobrecàrrega del mètode de sincronització d'enquesta actual que activa
     * el mode d'edició per defecte.
     */
    public void sincronitzacioVistaEnquestaActual() {
        sincronitzacioVistaEnquestaActual(true);
    }

    /**
     * Activa la vista d'anàlisi de dades (Clustering) per a l'enquesta
     * seleccionada.
     */
    public void sincronitzacioVistaClustering() {
        if (vistaClustering == null) {
            vistaClustering = new VistaClustering(this);
        }
        vistaClustering.ferVisible();
        if (vistaMenuPrincipal != null)
            vistaMenuPrincipal.ferInvisible();
        if (vistaEnquestaActual != null)
            vistaEnquestaActual.ferInvisible();
    }

    /**
     * Mostra la interfície de gestió de categories d'enquestes.
     */
    public void sincronitzacioVistaGestioCategories() {
        if (vistaGestioCategories == null) {
            vistaGestioCategories = new VistaGestioCategories(this);
        }
        vistaGestioCategories.ferVisible();
        if (vistaMenuPrincipal != null)
            vistaMenuPrincipal.ferInvisible();
    }

    /**
     * Mostra la interfície de gestió d'usuaris per a l'administrador.
     */
    public void sincronitzacioVistaGestioUsuaris() {
        if (vistaGestioUsuaris == null) {
            vistaGestioUsuaris = new VistaGestioUsuaris(this);
        }
        vistaGestioUsuaris.ferVisible();
        if (vistaMenuPrincipal != null)
            vistaMenuPrincipal.ferInvisible();
    }

    /**
     * Crea una nova enquesta al sistema.
     *
     * @param titol      Títol de l'enquesta.
     * @param descripcio Descripció de l'enquesta.
     * @param categoria  Nom de la categoria a la qual pertany l'enquesta.
     * @param creador    Correu electrònic de l'administrador creador.
     * @return Identificador de la nova enquesta creada.
     * @throws Exception Si es produeix un error durant la creació.
     */
    public Integer crearEnquesta(String titol, String descripcio, String categoria, String creador) throws Exception {
        Integer id = ctrlDomini.crearEnquesta(titol, descripcio, categoria, creador);
        this.idEnquestaActual = id;
        return id;
    }

    /**
     * Obté la llista completa d'enquestes disponibles al sistema.
     *
     * @return Llista de mapes amb la informació bàsica de cada enquesta (id, títol,
     *         categoria, data de creació).
     */
    public List<Map<String, Object>> obtenirTotesEnquestes() {
        return ctrlDomini.obtenirTotesEnquestes().stream()
                .map(e -> {
                    Map<String, Object> info = new java.util.HashMap<>();
                    info.put("id", e.getCodiEnquesta());
                    info.put("titol", e.getTitol());
                    info.put("categoria", e.getCategoria().getNom());
                    java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm");
                    String dataCreacioStr = e.getDataCreacio() != null
                            ? sdf.format(e.getDataCreacio())
                            : "";
                    info.put("dataCreacio", dataCreacioStr);
                    return info;
                })
                .collect(java.util.stream.Collectors.toList());
    }

    /**
     * Obté les enquestes que un contestador encara no ha respost.
     *
     * @param emailContestador Correu electrònic del contestador.
     * @return Llista de mapes amb la informació de les enquestes pendents de
     *         respondre.
     */
    public List<Map<String, Object>> obtenirEnquestesNoContestades(String emailContestador) {
        return ctrlDomini.obtenirEnquestesNoContestades(emailContestador).stream()
                .map(e -> {
                    Map<String, Object> info = new java.util.HashMap<>();
                    info.put("id", e.getCodiEnquesta());
                    info.put("titol", e.getTitol());
                    info.put("categoria", e.getCategoria().getNom());
                    return info;
                })
                .collect(java.util.stream.Collectors.toList());
    }

    /**
     * Obté les enquestes que un contestador ja ha respost.
     *
     * @param emailContestador Correu electrònic del contestador.
     * @return Llista de mapes amb la informació de les enquestes contestades,
     *         incloent la data de resposta.
     */
    public List<Map<String, Object>> obtenirEnquestesContestades(String emailContestador) {
        return ctrlDomini.obtenirEnquestesContestades(emailContestador).stream()
                .map(e -> {
                    Map<String, Object> info = new java.util.HashMap<>();
                    info.put("id", e.getCodiEnquesta());
                    info.put("titol", e.getTitol());
                    info.put("categoria", e.getCategoria().getNom());

                    java.time.LocalDateTime dataResposta = null;
                    for (gestio.enquestes.domini.models.RespostaAEnquesta resposta : e.getRespostes()) {
                        if (resposta.getContestador().getEmail().equals(emailContestador)) {
                            dataResposta = resposta.getDataResposta();
                            break;
                        }
                    }

                    if (dataResposta != null) {
                        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm");
                        java.util.Date dataRespostaDate = java.sql.Timestamp.valueOf(dataResposta);
                        String dataRespostaStr = sdf.format(dataRespostaDate);
                        info.put("dataResposta", dataRespostaStr);
                    } else {
                        info.put("dataResposta", "");
                    }

                    return info;
                })
                .collect(java.util.stream.Collectors.toList());
    }

    /**
     * Obté la informació detallada d'una enquesta específica.
     *
     * @param id Identificador de l'enquesta.
     * @return Mapa amb la informació completa de l'enquesta.
     */
    public Map<String, Object> obtenirInfoEnquestaActual(Integer id) {
        return ctrlDomini.obtenirInfoEnquesta(id);
    }

    /**
     * Obté la llista de preguntes d'una enquesta.
     *
     * @param id Identificador de l'enquesta.
     * @return Llista de mapes amb la informació de cada pregunta.
     */
    public List<Map<String, Object>> obtenirPreguntesEnquesta(Integer id) {
        return ctrlDomini.obtenirInfoPreguntes(id);
    }

    /**
     * Modifica les dades bàsiques d'una enquesta existent.
     *
     * @param id              Identificador de l'enquesta a modificar.
     * @param nouTitol        Nou títol de l'enquesta.
     * @param novaDescripcio  Nova descripció de l'enquesta.
     * @param nouNomCategoria Nom de la nova categoria assignada.
     * @throws Exception Si es produeix un error durant la modificació.
     */
    public void modificarEnquesta(Integer id, String nouTitol, String novaDescripcio, String nouNomCategoria)
            throws Exception {
        ctrlDomini.modificarEnquesta(id, nouTitol, novaDescripcio, nouNomCategoria);
    }

    /**
     * Crea una còpia exacta d'una enquesta existent.
     *
     * @param id Identificador de l'enquesta a clonar.
     * @return Identificador de la nova enquesta clonada.
     * @throws Exception Si es produeix un error durant la clonació.
     */
    public Integer clonarEnquesta(Integer id) throws Exception {
        return ctrlDomini.clonarEnquesta(id);
    }

    /**
     * Elimina una enquesta del sistema.
     *
     * @param id Identificador de l'enquesta a eliminar.
     * @throws Exception Si es produeix un error durant l'eliminació.
     */
    public void eliminarEnquesta(Integer id) throws Exception {
        ctrlDomini.eliminarEnquesta(id);
    }

    /**
     * Exporta una enquesta a un fitxer CSV.
     *
     * @param id         Identificador de l'enquesta a exportar.
     * @param rutaFitxer Ruta del fitxer on es desarà l'exportació.
     * @throws Exception Si es produeix un error durant l'exportació.
     */
    public void exportarEnquestaCSV(Integer id, String rutaFitxer) throws Exception {
        ctrlDomini.exportarEnquestaCSV(id, rutaFitxer);
    }

    /**
     * Exporta els resultats d'una enquesta a un fitxer.
     *
     * @param id         Identificador de l'enquesta.
     * @param rutaFitxer Ruta del fitxer on es desaran els resultats.
     * @throws Exception Si es produeix un error durant l'exportació.
     */
    public void exportarResultats(Integer id, String rutaFitxer) throws Exception {
        ctrlDomini.exportarResultats(id, rutaFitxer);
    }

    /**
     * Afegeix una pregunta de tipus numèric a una enquesta.
     *
     * @param idEnquesta Identificador de l'enquesta.
     * @param enunciat   Text de la pregunta.
     * @param min        Valor mínim permès.
     * @param max        Valor màxim permès.
     * @throws Exception Si es produeix un error durant l'addició.
     */
    public void afegirPreguntaNumerica(Integer idEnquesta, String enunciat, int min, int max) throws Exception {
        ctrlDomini.afegirPreguntaNumerica(idEnquesta, enunciat, min, max);
    }

    /**
     * Afegeix una pregunta de resposta lliure a una enquesta.
     *
     * @param idEnquesta Identificador de l'enquesta.
     * @param enunciat   Text de la pregunta.
     * @throws Exception Si es produeix un error durant l'addició.
     */
    public void afegirPreguntaLliure(Integer idEnquesta, String enunciat) throws Exception {
        ctrlDomini.afegirPreguntaLliure(idEnquesta, enunciat);
    }

    /**
     * Afegeix una pregunta d'elecció única amb opcions ordenades a una enquesta.
     *
     * @param idEnquesta Identificador de l'enquesta.
     * @param enunciat   Text de la pregunta.
     * @param opcions    Llista d'opcions de resposta.
     * @throws Exception Si es produeix un error durant l'addició.
     */
    public void afegirPreguntaUnicaOrdenada(Integer idEnquesta, String enunciat, List<String> opcions)
            throws Exception {
        ctrlDomini.afegirPreguntaUnicaOrdenada(idEnquesta, enunciat, opcions);
    }

    /**
     * Afegeix una pregunta d'elecció única amb opcions no ordenades a una enquesta.
     *
     * @param idEnquesta Identificador de l'enquesta.
     * @param enunciat   Text de la pregunta.
     * @param opcions    Llista d'opcions de resposta.
     * @throws Exception Si es produeix un error durant l'addició.
     */
    public void afegirPreguntaUnicaNoOrdenada(Integer idEnquesta, String enunciat, List<String> opcions)
            throws Exception {
        ctrlDomini.afegirPreguntaUnicaNoOrdenada(idEnquesta, enunciat, opcions);
    }

    /**
     * Afegeix una pregunta de conjunts no ordenats a una enquesta.
     *
     * @param idEnquesta Identificador de l'enquesta.
     * @param enunciat   Text de la pregunta.
     * @param opcions    Llista d'opcions de resposta.
     * @throws Exception Si es produeix un error durant l'addició.
     */
    public void afegirPreguntaConjuntsNoOrdenada(Integer idEnquesta, String enunciat, List<String> opcions)
            throws Exception {
        ctrlDomini.afegirPreguntaConjuntsNoOrdenada(idEnquesta, enunciat, opcions);
    }

    /**
     * Elimina una pregunta d'una enquesta.
     *
     * @param idEnquesta Identificador de l'enquesta.
     * @param index      Índex de la pregunta a eliminar.
     * @throws Exception Si es produeix un error durant l'eliminació.
     */
    public void eliminarPregunta(int idEnquesta, int index) throws Exception {
        ctrlDomini.eliminarPregunta(idEnquesta, index);
    }

    /**
     * Modifica una pregunta de tipus numèric existent.
     *
     * @param idEnquesta Identificador de l'enquesta.
     * @param index      Índex de la pregunta a modificar.
     * @param enunciat   Nou text de la pregunta.
     * @param min        Nou valor mínim permès.
     * @param max        Nou valor màxim permès.
     * @throws Exception Si es produeix un error durant la modificació.
     */
    public void modificarPreguntaNumerica(int idEnquesta, int index, String enunciat, int min, int max)
            throws Exception {
        ctrlDomini.modificarPreguntaNumerica(idEnquesta, index, enunciat, min, max);
    }

    /**
     * Modifica una pregunta de resposta lliure existent.
     *
     * @param idEnquesta Identificador de l'enquesta.
     * @param index      Índex de la pregunta a modificar.
     * @param enunciat   Nou text de la pregunta.
     * @throws Exception Si es produeix un error durant la modificació.
     */
    public void modificarPreguntaLliure(int idEnquesta, int index, String enunciat) throws Exception {
        ctrlDomini.modificarPreguntaLliure(idEnquesta, index, enunciat);
    }

    /**
     * Modifica una pregunta d'elecció única ordenada existent.
     *
     * @param idEnquesta Identificador de l'enquesta.
     * @param index      Índex de la pregunta a modificar.
     * @param enunciat   Nou text de la pregunta.
     * @param opcions    Nova llista d'opcions de resposta.
     * @throws Exception Si es produeix un error durant la modificació.
     */
    public void modificarPreguntaUnicaOrdenada(int idEnquesta, int index, String enunciat, List<String> opcions)
            throws Exception {
        ctrlDomini.modificarPreguntaUnicaOrdenada(idEnquesta, index, enunciat, opcions);
    }

    /**
     * Modifica una pregunta d'elecció única no ordenada existent.
     *
     * @param idEnquesta Identificador de l'enquesta.
     * @param index      Índex de la pregunta a modificar.
     * @param enunciat   Nou text de la pregunta.
     * @param opcions    Nova llista d'opcions de resposta.
     * @throws Exception Si es produeix un error durant la modificació.
     */
    public void modificarPreguntaUnicaNoOrdenada(int idEnquesta, int index, String enunciat, List<String> opcions)
            throws Exception {
        ctrlDomini.modificarPreguntaUnicaNoOrdenada(idEnquesta, index, enunciat, opcions);
    }

    /**
     * Modifica una pregunta de conjunts no ordenats existent.
     *
     * @param idEnquesta Identificador de l'enquesta.
     * @param index      Índex de la pregunta a modificar.
     * @param enunciat   Nou text de la pregunta.
     * @param opcions    Nova llista d'opcions de resposta.
     * @throws Exception Si es produeix un error durant la modificació.
     */
    public void modificarPreguntaConjuntsNoOrdenada(int idEnquesta, int index, String enunciat, List<String> opcions)
            throws Exception {
        ctrlDomini.modificarPreguntaConjuntsNoOrdenada(idEnquesta, index, enunciat, opcions);
    }

    /**
     * Executa l'algorisme de clustering sobre les respostes d'una enquesta.
     *
     * @param idEnquesta Identificador de l'enquesta.
     * @param k          Nombre de clústeres a generar.
     * @param algoritme  Nom de l'algorisme a utilitzar.
     * @param distancia  Tipus de distància a aplicar.
     * @return Identificador del clustering generat.
     * @throws Exception Si es produeix un error durant l'execució.
     */
    public String executarClustering(Integer idEnquesta, Integer k, String algoritme, String distancia)
            throws Exception {
        return ctrlDomini.executarClustering(idEnquesta.intValue(), k, algoritme, distancia);
    }

    /**
     * Obté la informació detallada d'un clustering específic.
     *
     * @param id Identificador del clustering.
     * @return Mapa amb la informació del clustering.
     */
    public Map<String, Object> obtenirInfoClustering(String id) {
        return ctrlDomini.obtenirInfoClustering(id);
    }

    /**
     * Obté la llista d'identificadors de tots els clusterings disponibles.
     *
     * @return Llista d'identificadors de clustering.
     */
    public List<String> obtenirIdsClusterings() {
        return ctrlDomini.obtenirIdsClusterings();
    }

    /**
     * Gestiona la transició visual cap a la pantalla per respondre una enquesta.
     *
     * @param idEnquesta       Identificador de l'enquesta a respondre.
     * @param emailContestador Correu electrònic del contestador.
     */
    public void sincronitzacioVistaRespondreEnquesta(int idEnquesta, String emailContestador) {
        if (vistaRespondreEnquesta == null) {
            vistaRespondreEnquesta = new VistaRespondreEnquesta(this, idEnquesta, emailContestador);
        } else {
            vistaRespondreEnquesta.dispose();
            vistaRespondreEnquesta = new VistaRespondreEnquesta(this, idEnquesta, emailContestador);
        }
        vistaRespondreEnquesta.setVisible(true);

        if (vistaMenuPrincipal != null)
            vistaMenuPrincipal.ferInvisible();
        if (vistaGestioEnquestes != null)
            vistaGestioEnquestes.ferInvisible();
    }

    /**
     * Desa la resposta d'un contestador a una enquesta.
     *
     * @param idEnquesta       Identificador de l'enquesta.
     * @param emailContestador Correu electrònic del contestador.
     * @param respostes        Llista de mapes amb les respostes a cada pregunta.
     */
    public void guardarResposta(int idEnquesta, String emailContestador, List<Map<String, Object>> respostes) {
        ctrlDomini.afegirRespostaAEnquestaAmbDades(idEnquesta, emailContestador, respostes);
    }

    /**
     * Importa una enquesta des d'un fitxer CSV.
     *
     * @param pathFitxer Ruta del fitxer CSV a importar.
     * @throws IOException Si es produeix un error durant la lectura del fitxer.
     */
    public void importarEnquestaCSV(String pathFitxer) throws IOException {
        String emailUsuari = getEmailUsuariAutenticat();
        ctrlDomini.importarEnquestaCSV(pathFitxer, emailUsuari);
    }

    /**
     * Importa respostes d'una enquesta des d'un fitxer CSV.
     *
     * @param codiEnquesta Identificador de l'enquesta.
     * @param pathFitxer   Ruta del fitxer CSV a importar.
     * @throws IOException Si es produeix un error durant la lectura del fitxer.
     */
    public void importarRespostesCSV(int codiEnquesta, String pathFitxer) throws IOException {
        ctrlDomini.importarRespostesCSV(codiEnquesta, pathFitxer);
    }

    /**
     * Importa la resposta d'un contestador específic des d'un fitxer CSV.
     *
     * @param codiEnquesta     Identificador de l'enquesta.
     * @param emailContestador Correu electrònic del contestador.
     * @param pathFitxer       Ruta del fitxer CSV a importar.
     * @throws IOException Si es produeix un error durant la lectura del fitxer.
     */
    public void importarMevaRespostaCSV(int codiEnquesta, String emailContestador, String pathFitxer)
            throws IOException {
        ctrlDomini.importarMevaRespostaCSV(codiEnquesta, emailContestador, pathFitxer);
    }

    /**
     * Obté la resposta d'un usuari a una enquesta específica.
     *
     * @param codiEnquesta     Identificador de l'enquesta.
     * @param emailContestador Correu electrònic del contestador.
     * @return Llista de mapes amb les respostes de l'usuari.
     */
    public List<Map<String, Object>> obtenirRespostaUsuari(int codiEnquesta, String emailContestador) {
        return ctrlDomini.obtenirRespostaUsuari(codiEnquesta, emailContestador);
    }

    /**
     * Exporta la resposta d'un contestador a un fitxer CSV.
     *
     * @param codiEnquesta     Identificador de l'enquesta.
     * @param emailContestador Correu electrònic del contestador.
     * @param rutaFitxer       Ruta del fitxer on es desarà l'exportació.
     * @throws IOException Si es produeix un error durant l'escriptura del fitxer.
     */
    public void exportarRespostaContestadorCSV(int codiEnquesta, String emailContestador, String rutaFitxer)
            throws IOException {
        ctrlDomini.exportarRespostaContestadorCSV(codiEnquesta, emailContestador, rutaFitxer);
    }

    /**
     * Obté la informació de totes les respostes d'una enquesta.
     *
     * @param codiEnquesta Identificador de l'enquesta.
     * @return Llista de mapes amb la informació de cada resposta.
     */
    public List<Map<String, Object>> obtenirInfoRespostes(int codiEnquesta) {
        return ctrlDomini.obtenirInfoRespostes(codiEnquesta);
    }

    /**
     * Crea una nova categoria d'enquestes.
     *
     * @param nom        Nom de la categoria.
     * @param descripcio Descripció de la categoria.
     * @throws Exception Si es produeix un error durant la creació.
     */
    public void crearCategoria(String nom, String descripcio) throws Exception {
        String emailUsuari = getEmailUsuariAutenticat();
        ctrlDomini.crearCategoria(emailUsuari, nom, descripcio);
    }

    /**
     * Obté la llista de totes les categories disponibles.
     *
     * @return Llista de mapes amb la informació de cada categoria (nom i
     *         descripció).
     */
    public List<Map<String, Object>> obtenirTotesCategories() {
        return ctrlDomini.obtenirTotesCategories().stream()
                .map(c -> {
                    Map<String, Object> info = new java.util.HashMap<>();
                    info.put("nom", c.getNom());
                    info.put("descripcio", c.getDescripcio());
                    return info;
                })
                .collect(java.util.stream.Collectors.toList());
    }

    /**
     * Modifica les dades d'una categoria existent.
     *
     * @param nomActual      Nom actual de la categoria.
     * @param nouNom         Nou nom de la categoria.
     * @param novaDescripcio Nova descripció de la categoria.
     * @throws Exception Si es produeix un error durant la modificació.
     */
    public void modificarCategoria(String nomActual, String nouNom, String novaDescripcio) throws Exception {
        String emailUsuari = getEmailUsuariAutenticat();
        ctrlDomini.actualitzarCategoria(emailUsuari, nomActual, nouNom, novaDescripcio);
    }

    /**
     * Elimina una categoria del sistema.
     *
     * @param nom Nom de la categoria a eliminar.
     * @throws Exception Si es produeix un error durant l'eliminació.
     */
    public void eliminarCategoria(String nom) throws Exception {
        String emailUsuari = getEmailUsuariAutenticat();
        ctrlDomini.eliminarCategoria(emailUsuari, nom);
    }

    /**
     * Crea un nou usuari amb rol d'administrador.
     *
     * @param id       Identificador de l'usuari.
     * @param nom      Nom de l'usuari.
     * @param email    Correu electrònic de l'usuari.
     * @param password Contrasenya de l'usuari.
     * @throws Exception Si es produeix un error durant la creació.
     */
    public void crearAdministrador(String id, String nom, String email, String password)
            throws Exception {
        ctrlDomini.crearAdministrador(id, nom, email, password);
    }

    /**
     * Crea un nou usuari amb rol de contestador.
     *
     * @param id       Identificador de l'usuari.
     * @param nom      Nom de l'usuari.
     * @param email    Correu electrònic de l'usuari.
     * @param password Contrasenya de l'usuari.
     * @throws Exception Si es produeix un error durant la creació.
     */
    public void crearContestador(String id, String nom, String email, String password) throws Exception {
        ctrlDomini.crearContestador(id, nom, email, password);
    }

    /**
     * Obté la llista de tots els administradors del sistema.
     *
     * @return Llista de mapes amb la informació de cada administrador (id, nom,
     *         email).
     */
    public List<Map<String, Object>> obtenirTotsAdministradors() {
        return ctrlDomini.obtenirTotsAdministradors().stream()
                .map(a -> {
                    Map<String, Object> info = new java.util.HashMap<>();
                    info.put("id", a.getIdUsuari());
                    info.put("nom", a.getNom());
                    info.put("email", a.getEmail());
                    return info;
                })
                .collect(java.util.stream.Collectors.toList());
    }

    /**
     * Obté la llista de tots els contestadors del sistema.
     *
     * @return Llista de mapes amb la informació de cada contestador (id, nom,
     *         email).
     */
    public List<Map<String, Object>> obtenirTotsContestadors() {
        return ctrlDomini.obtenirTotsContestadors().stream()
                .map(c -> {
                    Map<String, Object> info = new java.util.HashMap<>();
                    info.put("id", c.getIdUsuari());
                    info.put("nom", c.getNom());
                    info.put("email", c.getEmail());
                    return info;
                })
                .collect(java.util.stream.Collectors.toList());
    }

    /**
     * Modifica les dades d'un usuari existent.
     *
     * @param requestorEmail Correu electrònic de l'usuari que fa la petició.
     * @param currentEmail   Correu electrònic actual de l'usuari a modificar.
     * @param nouNom         Nou nom de l'usuari.
     * @param nouEmail       Nou correu electrònic de l'usuari.
     * @param nouPassword    Nova contrasenya de l'usuari.
     * @throws Exception Si es produeix un error durant la modificació.
     */
    public void modificarUsuari(String requestorEmail, String currentEmail, String nouNom, String nouEmail,
            String nouPassword) throws Exception {
        ctrlDomini.modificarUsuari(requestorEmail, currentEmail, nouNom, nouEmail, nouPassword);
    }

    /**
     * Elimina un usuari del sistema.
     *
     * @param requestorEmail Correu electrònic de l'usuari que fa la petició.
     * @param email          Correu electrònic de l'usuari a eliminar.
     * @throws Exception Si es produeix un error durant l'eliminació.
     */
    public void eliminarUsuari(String requestorEmail, String email) throws Exception {
        ctrlDomini.eliminarUsuari(requestorEmail, email);
    }

    /**
     * Obté la informació d'un administrador específic.
     *
     * @param email Correu electrònic de l'administrador.
     * @return Mapa amb la informació de l'administrador, o null si no existeix.
     */
    public Map<String, Object> obtenirAdministrador(String email) {
        gestio.enquestes.domini.models.Administrador admin = ctrlDomini.obtenirAdministrador(email);
        if (admin == null) {
            return null;
        }
        Map<String, Object> info = new java.util.HashMap<>();
        info.put("id", admin.getIdUsuari());
        info.put("nom", admin.getNom());
        info.put("email", admin.getEmail());
        info.put("enquestesCreades", admin.getEnquestesCreades());
        info.put("enquestesActives", admin.getEnquestesActives());
        return info;
    }

    /**
     * Obté la informació d'un contestador específic.
     *
     * @param email Correu electrònic del contestador.
     * @return Mapa amb la informació del contestador, o null si no existeix.
     */
    public Map<String, Object> obtenirContestador(String email) {
        gestio.enquestes.domini.models.Contestador contestador = ctrlDomini.obtenirContestador(email);
        if (contestador == null) {
            return null;
        }
        Map<String, Object> info = new java.util.HashMap<>();
        info.put("id", contestador.getIdUsuari());
        info.put("nom", contestador.getNom());
        info.put("email", contestador.getEmail());
        info.put("enquestesContestades", contestador.getEnquestesContestades());
        return info;
    }

    /**
     * Consulta usuaris del sistema segons criteris de filtratge.
     *
     * @param requestorEmail Correu electrònic de l'usuari que fa la petició.
     * @param rol            Rol dels usuaris a consultar ("Administrador",
     *                       "Contestador" o null per tots).
     * @param nom            Nom dels usuaris a cercar (o null per tots).
     * @return Llista de mapes amb la informació dels usuaris que compleixen els
     *         criteris.
     */
    public List<Map<String, Object>> consultarUsuaris(String requestorEmail, String rol, String nom) {
        return ctrlDomini.consultarUsuaris(requestorEmail, rol, nom).stream()
                .map(u -> {
                    Map<String, Object> info = new java.util.HashMap<>();
                    info.put("id", u.getIdUsuari());
                    info.put("nom", u.getNom());
                    info.put("email", u.getEmail());
                    if (u instanceof gestio.enquestes.domini.models.Administrador) {
                        info.put("rol", "Administrador");
                        gestio.enquestes.domini.models.Administrador admin = (gestio.enquestes.domini.models.Administrador) u;
                        info.put("enquestesCreades", admin.getEnquestesCreades());
                        info.put("enquestesActives", admin.getEnquestesActives());
                    } else if (u instanceof gestio.enquestes.domini.models.Contestador) {
                        info.put("rol", "Contestador");
                        gestio.enquestes.domini.models.Contestador cont = (gestio.enquestes.domini.models.Contestador) u;
                        info.put("enquestesContestades", cont.getEnquestesContestades());
                    }
                    return info;
                })
                .collect(java.util.stream.Collectors.toList());
    }

    /**
     * Comprova si existeix un usuari amb el correu electrònic especificat.
     *
     * @param email Correu electrònic a comprovar.
     * @return Cert si l'usuari existeix, fals altrament.
     */
    public boolean existeixUsuari(String email) {
        return ctrlDomini.obtenirAdministrador(email) != null || ctrlDomini.obtenirContestador(email) != null;
    }

    /**
     * Autentica un usuari amb el seu correu electrònic i contrasenya.
     *
     * @param email    Correu electrònic de l'usuari.
     * @param password Contrasenya de l'usuari.
     * @return Mapa amb la informació de l'usuari autenticat.
     * @throws Exception Si les credencials són incorrectes o es produeix un error.
     */
    public Map<String, Object> autenticarUsuari(String email, String password) throws Exception {
        gestio.enquestes.domini.models.Usuari usuari = ctrlDomini.autenticarUsuari(email, password);
        Map<String, Object> info = new java.util.HashMap<>();
        info.put("id", usuari.getIdUsuari());
        info.put("nom", usuari.getNom());
        info.put("email", usuari.getEmail());
        if (usuari instanceof gestio.enquestes.domini.models.Administrador) {
            info.put("rol", "Administrador");
            gestio.enquestes.domini.models.Administrador admin = (gestio.enquestes.domini.models.Administrador) usuari;
            info.put("enquestesCreades", admin.getEnquestesCreades());
            info.put("enquestesActives", admin.getEnquestesActives());
        } else if (usuari instanceof gestio.enquestes.domini.models.Contestador) {
            info.put("rol", "Contestador");
            gestio.enquestes.domini.models.Contestador cont = (gestio.enquestes.domini.models.Contestador) usuari;
            info.put("enquestesContestades", cont.getEnquestesContestades());
        }
        return info;
    }

    /**
     * Esborra un clustering del sistema.
     *
     * @param id Identificador del clustering a esborrar.
     */
    public void esborrarClustering(String id) {
        ctrlDomini.esborrarClustering(id);
    }

    /**
     * Avalua la qualitat d'un clustering utilitzant una mètrica específica.
     *
     * @param id Identificador del clustering a avaluar.
     * @return Valor numèric que representa la qualitat del clustering.
     */
    public double avaluarClustering(String id) {
        return ctrlDomini.avaluarClustering(id);
    }

    /**
     * Exporta els resultats d'un clustering a un fitxer CSV.
     *
     * @param idClustering Identificador del clustering.
     * @param rutaFitxer   Ruta del fitxer on es desarà l'exportació.
     * @throws IOException Si es produeix un error durant l'escriptura del fitxer.
     */
    public void exportarClusteringCSV(String idClustering, String rutaFitxer) throws IOException {
        ctrlDomini.exportarClusteringCSV(idClustering, rutaFitxer);
    }

}
