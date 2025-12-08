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

    private String getEmailUsuariAutenticat() {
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
    }

    public void sincronitzacioVistaEnquestaActual() {
        if (vistaEnquestaActual == null) {
            vistaEnquestaActual = new VistaEnquestaActual(this);
        }
        // Actualitzar dades de la vista abans de mostrar-la
        vistaEnquestaActual.actualitzarDades();
        vistaEnquestaActual.ferVisible();

        if (vistaGestioEnquestes != null)
            vistaGestioEnquestes.ferInvisible();
        if (vistaMenuPrincipal != null)
            vistaMenuPrincipal.ferInvisible();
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

    // Clustering
    public String executarClustering(Integer idEnquesta, int k, String algoritme, String distancia) throws Exception {
        return ctrlDomini.executarClustering(idEnquesta, k, algoritme, distancia);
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
        ctrlDomini.importarEnquestaCSV(pathFitxer);
    }

    public void importarRespostesCSV(int codiEnquesta, String pathFitxer) throws IOException {
        ctrlDomini.importarRespostesCSV(codiEnquesta, pathFitxer);
    }

    public List<Map<String, Object>> obtenirRespostaUsuari(int codiEnquesta, String emailContestador) {
        return ctrlDomini.obtenirRespostaUsuari(codiEnquesta, emailContestador);
    }

    public void exportarRespostaContestadorCSV(int codiEnquesta, String emailContestador, String rutaFitxer)
            throws IOException {
        ctrlDomini.exportarRespostaContestadorCSV(codiEnquesta, emailContestador, rutaFitxer);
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
        ctrlDomini.modificarCategoria(emailUsuari, nomActual, nouNom, novaDescripcio);
    }

    public void eliminarCategoria(String nom) throws Exception {
        String emailUsuari = getEmailUsuariAutenticat();
        ctrlDomini.eliminarCategoria(emailUsuari, nom);
    }

    // --- Gestió d'Usuaris ---

    public void crearAdministrador(String id, String nom, String email, String password, String codiAdmin)
            throws Exception {
        ctrlDomini.crearAdministrador(id, nom, email, password, codiAdmin);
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
            String nouPassword, Boolean nouActiu) throws Exception {
        ctrlDomini.modificarUsuari(requestorEmail, currentEmail, nouNom, nouEmail, nouPassword, nouActiu);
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
        info.put("actiu", admin.isActiu());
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
        info.put("actiu", contestador.isActiu());
        info.put("enquestesContestades", contestador.getEnquestesContestades());
        return info;
    }

    public List<Map<String, Object>> consultarUsuaris(String requestorEmail, String rol, Boolean estat, String nom) {
        return ctrlDomini.consultarUsuaris(requestorEmail, rol, estat, nom).stream()
                .map(u -> {
                    Map<String, Object> info = new java.util.HashMap<>();
                    info.put("id", u.getIdUsuari());
                    info.put("nom", u.getNom());
                    info.put("email", u.getEmail());
                    info.put("actiu", u.isActiu());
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
        info.put("actiu", usuari.isActiu());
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

    public void tancarSessio(String email) throws Exception {
        ctrlDomini.tancarSessio(email);
    }

    // --- Clustering Avançat ---

    public void esborrarClustering(String id) {
        ctrlDomini.esborrarClustering(id);
    }

    public double avaluarClustering(String id) {
        return ctrlDomini.avaluarClustering(id);
    }

}
