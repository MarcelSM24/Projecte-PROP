package gestio.enquestes.presentacio;

import gestio.enquestes.domini.controladors.CtrlDomini;

import java.util.List;
import java.util.Map;
import java.io.IOException;

/**
 * Controlador de la capa de presentació.
 * Gestiona la navegació entre vistes i la comunicació amb el domini.
 */
public class CtrlPresentacio {

    private CtrlDomini ctrlDomini;

    private VistaMenuPrincipal vistaMenuPrincipal;
    private VistaGestioEnquestes vistaGestioEnquestes;
    private VistaEnquestaActual vistaEnquestaActual;
    private VistaClustering vistaClustering;
    private VistaRespondreEnquesta vistaRespondreEnquesta;
    private VistaGestioCategories vistaGestioCategories;
    private VistaGestioUsuaris vistaGestioUsuaris;
    private VistaLogin vistaLogin;
    private VistaRegistre vistaRegistre;

    private Integer idEnquestaActual;
    private Map<String, Object> usuariAutenticat;

    public CtrlPresentacio() {
        this.ctrlDomini = new CtrlDomini();
    }

    public void setIdEnquestaActual(Integer id) {
        this.idEnquestaActual = id;
    }

    public Integer getIdEnquestaActual() {
        return this.idEnquestaActual;
    }

    public void setUsuariAutenticat(Map<String, Object> usuari) {
        this.usuariAutenticat = usuari;
    }

    public Map<String, Object> getUsuariAutenticat() {
        return this.usuariAutenticat;
    }

    public void inicialitzarPresentacio() {
        sincronitzacioVistaLogin();
    }

    public void tancarSessioUsuari() {
        if (usuariAutenticat != null) {
            try {
                String email = (String) usuariAutenticat.get("email");
                ctrlDomini.tancarSessio(email);
            } catch (Exception e) {
                // Ignorar errors al tancar sessió
            }
            usuariAutenticat = null;
        }

        // Netejar l'estat de la sessió
        idEnquestaActual = null;

        // Destruir totes les vistes excepte la de login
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

    public String getEmailUsuariAutenticat() {
        if (usuariAutenticat == null) {
            throw new IllegalStateException("No hi ha cap usuari autenticat");
        }
        return (String) usuariAutenticat.get("email");
    }

    // --- Navegació ---

    public void sincronitzacioVistaLogin() {
        if (vistaLogin == null) {
            vistaLogin = new VistaLogin(this);
        }
        vistaLogin.ferVisible();

        // Amagar altres vistes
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

    public void sincronitzacioVistaRegistre() {
        if (vistaRegistre == null) {
            vistaRegistre = new VistaRegistre(this);
        }
        vistaRegistre.ferVisible();

        if (vistaLogin != null)
            vistaLogin.ferInvisible();
    }

    public void sincronitzacioVistaPrincipal() {
        if (vistaMenuPrincipal == null) {
            vistaMenuPrincipal = new VistaMenuPrincipal(this);
        }
        vistaMenuPrincipal.ferVisible();

        // Amagar altres vistes si cal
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

    public void sincronitzacioVistaEnquestaActual(boolean modoEdicio) {
        if (vistaEnquestaActual == null) {
            vistaEnquestaActual = new VistaEnquestaActual(this);
        }
        // Actualitzar dades de la vista abans de mostrar-la
        vistaEnquestaActual.actualitzarDades();
        vistaEnquestaActual.setModoEdicio(modoEdicio);
        vistaEnquestaActual.ferVisible();

        if (vistaGestioEnquestes != null)
            vistaGestioEnquestes.ferInvisible();
        if (vistaMenuPrincipal != null)
            vistaMenuPrincipal.ferInvisible();
        if (vistaMenuPrincipal != null)
            vistaMenuPrincipal.ferInvisible();
    }

    // Overload per defecte (true = editable, compatibilitat) encara que caldria
    // revisar usages
    public void sincronitzacioVistaEnquestaActual() {
        sincronitzacioVistaEnquestaActual(true);
    }

    public void sincronitzacioVistaClustering() {
        if (vistaClustering == null) {
            vistaClustering = new VistaClustering(this);
        }
        vistaClustering.ferVisible();
        // Podem venir del menú principal o de l'enquesta actual
        if (vistaMenuPrincipal != null)
            vistaMenuPrincipal.ferInvisible();
        if (vistaEnquestaActual != null)
            vistaEnquestaActual.ferInvisible();
    }

    public void sincronitzacioVistaGestioCategories() {
        if (vistaGestioCategories == null) {
            vistaGestioCategories = new VistaGestioCategories(this);
        }
        vistaGestioCategories.ferVisible();
        if (vistaMenuPrincipal != null)
            vistaMenuPrincipal.ferInvisible();
    }

    public void sincronitzacioVistaGestioUsuaris() {
        if (vistaGestioUsuaris == null) {
            vistaGestioUsuaris = new VistaGestioUsuaris(this);
        }
        vistaGestioUsuaris.ferVisible();
        if (vistaMenuPrincipal != null)
            vistaMenuPrincipal.ferInvisible();
    }

    // --- Mètodes de Domini (Delegació) ---

    // Enquestes
    public Integer crearEnquesta(String titol, String descripcio, String categoria, String creador) throws Exception {
        // El domini validarà que la categoria i l'administrador existeixen
        Integer id = ctrlDomini.crearEnquesta(titol, descripcio, categoria, creador);
        this.idEnquestaActual = id;
        return id;
    }

    public List<Map<String, Object>> obtenirTotesEnquestes() {
        return ctrlDomini.obtenirTotesEnquestes().stream()
                .map(e -> {
                    Map<String, Object> info = new java.util.HashMap<>();
                    info.put("id", e.getCodiEnquesta());
                    info.put("titol", e.getTitol());
                    info.put("categoria", e.getCategoria().getNom());
                    // Formatear data de creació
                    java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm");
                    String dataCreacioStr = e.getDataCreacio() != null
                            ? sdf.format(e.getDataCreacio())
                            : "";
                    info.put("dataCreacio", dataCreacioStr);
                    return info;
                })
                .collect(java.util.stream.Collectors.toList());
    }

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

    public List<Map<String, Object>> obtenirEnquestesContestades(String emailContestador) {
        return ctrlDomini.obtenirEnquestesContestades(emailContestador).stream()
                .map(e -> {
                    Map<String, Object> info = new java.util.HashMap<>();
                    info.put("id", e.getCodiEnquesta());
                    info.put("titol", e.getTitol());
                    info.put("categoria", e.getCategoria().getNom());

                    // Buscar la fecha de resposta d'aquest contestador per a aquesta enquesta
                    java.time.LocalDateTime dataResposta = null;
                    for (gestio.enquestes.domini.models.RespostaAEnquesta resposta : e.getRespostes()) {
                        if (resposta.getContestador().getEmail().equals(emailContestador)) {
                            dataResposta = resposta.getDataResposta();
                            break;
                        }
                    }

                    // Formatear data de resposta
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

    public Map<String, Object> obtenirInfoEnquestaActual(Integer id) {
        return ctrlDomini.obtenirInfoEnquesta(id);
    }

    public List<Map<String, Object>> obtenirPreguntesEnquesta(Integer id) {
        return ctrlDomini.obtenirInfoPreguntes(id);
    }

    public void modificarEnquesta(Integer id, String nouTitol, String novaDescripcio, String nouNomCategoria)
            throws Exception {
        ctrlDomini.modificarEnquesta(id, nouTitol, novaDescripcio, nouNomCategoria);
    }

    public Integer clonarEnquesta(Integer id) throws Exception {
        return ctrlDomini.clonarEnquesta(id);
    }

    public void eliminarEnquesta(Integer id) throws Exception {
        ctrlDomini.eliminarEnquesta(id);
    }

    public void exportarEnquestaCSV(Integer id, String rutaFitxer) throws Exception {
        ctrlDomini.exportarEnquestaCSV(id, rutaFitxer);
    }

    public void exportarResultats(Integer id, String rutaFitxer) throws Exception {
        ctrlDomini.exportarResultats(id, rutaFitxer);
    }

    // Preguntes
    public void afegirPreguntaNumerica(Integer idEnquesta, String enunciat, int min, int max) throws Exception {
        ctrlDomini.afegirPreguntaNumerica(idEnquesta, enunciat, min, max);
    }

    public void afegirPreguntaLliure(Integer idEnquesta, String enunciat) throws Exception {
        ctrlDomini.afegirPreguntaLliure(idEnquesta, enunciat);
    }

    public void afegirPreguntaUnicaOrdenada(Integer idEnquesta, String enunciat, List<String> opcions)
            throws Exception {
        ctrlDomini.afegirPreguntaUnicaOrdenada(idEnquesta, enunciat, opcions);
    }

    public void afegirPreguntaUnicaNoOrdenada(Integer idEnquesta, String enunciat, List<String> opcions)
            throws Exception {
        ctrlDomini.afegirPreguntaUnicaNoOrdenada(idEnquesta, enunciat, opcions);
    }

    public void afegirPreguntaConjuntsNoOrdenada(Integer idEnquesta, String enunciat, List<String> opcions)
            throws Exception {
        ctrlDomini.afegirPreguntaConjuntsNoOrdenada(idEnquesta, enunciat, opcions);
    }

    public void eliminarPregunta(int idEnquesta, int index) throws Exception {
        ctrlDomini.eliminarPregunta(idEnquesta, index);
    }

    public void modificarPreguntaNumerica(int idEnquesta, int index, String enunciat, int min, int max)
            throws Exception {
        ctrlDomini.modificarPreguntaNumerica(idEnquesta, index, enunciat, min, max);
    }

    public void modificarPreguntaLliure(int idEnquesta, int index, String enunciat) throws Exception {
        ctrlDomini.modificarPreguntaLliure(idEnquesta, index, enunciat);
    }

    public void modificarPreguntaUnicaOrdenada(int idEnquesta, int index, String enunciat, List<String> opcions)
            throws Exception {
        ctrlDomini.modificarPreguntaUnicaOrdenada(idEnquesta, index, enunciat, opcions);
    }

    public void modificarPreguntaUnicaNoOrdenada(int idEnquesta, int index, String enunciat, List<String> opcions)
            throws Exception {
        ctrlDomini.modificarPreguntaUnicaNoOrdenada(idEnquesta, index, enunciat, opcions);
    }

    public void modificarPreguntaConjuntsNoOrdenada(int idEnquesta, int index, String enunciat, List<String> opcions)
            throws Exception {
        ctrlDomini.modificarPreguntaConjuntsNoOrdenada(idEnquesta, index, enunciat, opcions);
    }

    // Clustering
    public String executarClustering(Integer idEnquesta, Integer k, String algoritme, String distancia)
            throws Exception {
        return ctrlDomini.executarClustering(idEnquesta.intValue(), k, algoritme, distancia);
    }

    public Map<String, Object> obtenirInfoClustering(String id) {
        return ctrlDomini.obtenirInfoClustering(id);
    }

    public List<String> obtenirIdsClusterings() {
        return ctrlDomini.obtenirIdsClusterings();
    }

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

    // --- Gestió de Respostes (CU18, CU19, CU20, CU21, CU23) ---

    public void guardarResposta(int idEnquesta, String emailContestador, List<Map<String, Object>> respostes) {
        ctrlDomini.afegirRespostaAEnquestaAmbDades(idEnquesta, emailContestador, respostes);
    }

    public void importarEnquestaCSV(String pathFitxer) throws IOException {
        String emailUsuari = getEmailUsuariAutenticat();
        ctrlDomini.importarEnquestaCSV(pathFitxer, emailUsuari);
    }

    public void importarRespostesCSV(int codiEnquesta, String pathFitxer) throws IOException {
        ctrlDomini.importarRespostesCSV(codiEnquesta, pathFitxer);
    }

    public void importarMevaRespostaCSV(int codiEnquesta, String emailContestador, String pathFitxer)
            throws IOException {
        ctrlDomini.importarMevaRespostaCSV(codiEnquesta, emailContestador, pathFitxer);
    }

    public List<Map<String, Object>> obtenirRespostaUsuari(int codiEnquesta, String emailContestador) {
        return ctrlDomini.obtenirRespostaUsuari(codiEnquesta, emailContestador);
    }

    public void exportarRespostaContestadorCSV(int codiEnquesta, String emailContestador, String rutaFitxer)
            throws IOException {
        ctrlDomini.exportarRespostaContestadorCSV(codiEnquesta, emailContestador, rutaFitxer);
    }

    public List<Map<String, Object>> obtenirInfoRespostes(int codiEnquesta) {
        return ctrlDomini.obtenirInfoRespostes(codiEnquesta);
    }

    // --- Gestió de Categories ---

    public void crearCategoria(String nom, String descripcio) throws Exception {
        String emailUsuari = getEmailUsuariAutenticat();
        ctrlDomini.crearCategoria(emailUsuari, nom, descripcio);
    }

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

    public void modificarCategoria(String nomActual, String nouNom, String novaDescripcio) throws Exception {
        String emailUsuari = getEmailUsuariAutenticat();
        ctrlDomini.actualitzarCategoria(emailUsuari, nomActual, nouNom, novaDescripcio);
    }

    public void eliminarCategoria(String nom) throws Exception {
        String emailUsuari = getEmailUsuariAutenticat();
        ctrlDomini.eliminarCategoria(emailUsuari, nom);
    }

    // --- Gestió d'Usuaris ---

    public void crearAdministrador(String id, String nom, String email, String password)
            throws Exception {
        ctrlDomini.crearAdministrador(id, nom, email, password);
    }

    public void crearContestador(String id, String nom, String email, String password) throws Exception {
        ctrlDomini.crearContestador(id, nom, email, password);
    }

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

    public void modificarUsuari(String requestorEmail, String currentEmail, String nouNom, String nouEmail,
            String nouPassword) throws Exception {
        ctrlDomini.modificarUsuari(requestorEmail, currentEmail, nouNom, nouEmail, nouPassword);
    }

    public void eliminarUsuari(String requestorEmail, String email) throws Exception {
        ctrlDomini.eliminarUsuari(requestorEmail, email);
    }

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

    public boolean existeixUsuari(String email) {
        return ctrlDomini.obtenirAdministrador(email) != null || ctrlDomini.obtenirContestador(email) != null;
    }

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

    // --- Clustering Avançat ---

    public void esborrarClustering(String id) {
        ctrlDomini.esborrarClustering(id);
    }

    public double avaluarClustering(String id) {
        return ctrlDomini.avaluarClustering(id);
    }

    public void exportarClusteringCSV(String idClustering, String rutaFitxer) throws IOException {
        ctrlDomini.exportarClusteringCSV(idClustering, rutaFitxer);
    }

}
