package gestio.enquestes.persistencia;

import gestio.enquestes.domini.models.*;
import gestio.enquestes.domini.models.clustering.Clustering;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Controlador principal de persistència que orquestra tots els DAOs
 * i proporciona una interfície unificada per a la gestió de dades.
 */
public class CtrlPersistencia {

    // DAOs
    private CategoriaDAO categoriaDAO;
    private UsuariDAO usuariDAO;
    private EnquestaDAO enquestaDAO;
    private RespostaDAO respostaDAO;
    private ClusteringDAO clusteringDAO;

    /**
     * Constructor que inicialitza tots els DAOs i el sistema de persistència.
     *
     * @throws PersistenciaException si hi ha un error en la inicialització.
     */
    public CtrlPersistencia() throws PersistenciaException {
        PathProvider.inicialitzar();
        PathProvider.assegurarDirectoriBase();

        this.categoriaDAO = new CategoriaDAO();
        this.usuariDAO = new UsuariDAO();
        this.enquestaDAO = new EnquestaDAO();
        this.respostaDAO = new RespostaDAO();
        this.clusteringDAO = new ClusteringDAO();
    }

    // ========== Gestió de Categories ==========

    /**
     * Carrega totes les categories.
     *
     * @return Llista de totes les categories.
     * @throws PersistenciaException si hi ha un error de lectura.
     */
    public List<Categoria> carregarCategories() throws PersistenciaException {
        return categoriaDAO.carregarTots();
    }

    /**
     * Carrega una categoria pel seu nom.
     *
     * @param nom Nom de la categoria.
     * @return Categoria trobada o null si no existeix.
     * @throws PersistenciaException si hi ha un error de lectura.
     */
    public Categoria carregarCategoria(String nom) throws PersistenciaException {
        return categoriaDAO.carregarPerNom(nom);
    }

    /**
     * Guarda una categoria.
     *
     * @param categoria Categoria a guardar.
     * @throws PersistenciaException si hi ha un error d'escriptura.
     */
    public void guardarCategoria(Categoria categoria) throws PersistenciaException {
        categoriaDAO.guardar(categoria);
    }

    /**
     * Guarda totes les categories de cop.
     *
     * @param categories Llista de totes les categories a guardar.
     * @throws PersistenciaException si hi ha un error d'escriptura.
     */
    public void guardarTotesCategories(List<Categoria> categories) throws PersistenciaException {
        categoriaDAO.guardarTotes(categories);
    }

    /**
     * Elimina una categoria.
     *
     * @param nom Nom de la categoria a eliminar.
     * @throws PersistenciaException si hi ha un error d'escriptura.
     */
    public void eliminarCategoria(String nom) throws PersistenciaException {
        categoriaDAO.eliminar(nom);
    }

    // ========== Gestió d'Usuaris ==========

    /**
     * Carrega tots els usuaris.
     *
     * @return Llista de tots els usuaris.
     * @throws PersistenciaException si hi ha un error de lectura.
     */
    public List<Usuari> carregarUsuaris() throws PersistenciaException {
        return usuariDAO.carregarTots();
    }

    /**
     * Carrega un usuari pel seu ID.
     *
     * @param idUsuari ID de l'usuari.
     * @return Usuari trobat o null si no existeix.
     * @throws PersistenciaException si hi ha un error de lectura.
     */
    public Usuari carregarUsuari(String idUsuari) throws PersistenciaException {
        return usuariDAO.carregarPerId(idUsuari);
    }

    /**
     * Carrega un usuari pel seu email.
     *
     * @param email Email de l'usuari.
     * @return Usuari trobat o null si no existeix.
     * @throws PersistenciaException si hi ha un error de lectura.
     */
    public Usuari carregarUsuariPerEmail(String email) throws PersistenciaException {
        return usuariDAO.carregarPerEmail(email);
    }

    /**
     * Guarda un usuari.
     *
     * @param usuari Usuari a guardar.
     * @throws PersistenciaException si hi ha un error d'escriptura.
     */
    public void guardarUsuari(Usuari usuari) throws PersistenciaException {
        usuariDAO.guardar(usuari);
    }

    /**
     * Elimina un usuari.
     *
     * @param idUsuari ID de l'usuari a eliminar.
     * @throws PersistenciaException si hi ha un error d'escriptura.
     */
    public void eliminarUsuari(String idUsuari) throws PersistenciaException {
        usuariDAO.eliminar(idUsuari);
    }

    // ========== Gestió d'Enquestes ==========

    /**
     * Carrega totes les enquestes.
     *
     * @return Llista de totes les enquestes.
     * @throws PersistenciaException si hi ha un error de lectura.
     */
    public List<Enquesta> carregarEnquestes() throws PersistenciaException {
        return enquestaDAO.carregarTots();
    }

    /**
     * Carrega una enquesta pel seu codi.
     *
     * @param codiEnquesta Codi de l'enquesta.
     * @return Enquesta trobada o null si no existeix.
     * @throws PersistenciaException si hi ha un error de lectura.
     */
    public Enquesta carregarEnquesta(int codiEnquesta) throws PersistenciaException {
        return enquestaDAO.carregarPerCodi(codiEnquesta);
    }

    /**
     * Guarda una enquesta.
     *
     * @param enquesta Enquesta a guardar.
     * @throws PersistenciaException si hi ha un error d'escriptura.
     */
    public void guardarEnquesta(Enquesta enquesta) throws PersistenciaException {
        enquestaDAO.guardar(enquesta);
    }

    /**
     * Elimina una enquesta.
     *
     * @param codiEnquesta Codi de l'enquesta a eliminar.
     * @throws PersistenciaException si hi ha un error d'escriptura.
     */
    public void eliminarEnquesta(int codiEnquesta) throws PersistenciaException {
        enquestaDAO.eliminar(codiEnquesta);
    }

    // ========== Gestió de Respostes ==========

    /**
     * Carrega totes les respostes d'una enquesta.
     *
     * @param codiEnquesta Codi de l'enquesta.
     * @return Llista de respostes a l'enquesta.
     * @throws PersistenciaException si hi ha un error de lectura.
     */
    public List<RespostaAEnquesta> carregarRespostes(int codiEnquesta) throws PersistenciaException {
        return respostaDAO.carregarPerEnquesta(codiEnquesta);
    }

    /**
     * Guarda una resposta a una enquesta.
     *
     * @param resposta     Resposta a guardar.
     * @param codiEnquesta Codi de l'enquesta a la qual pertany la resposta.
     * @return ID assignat a la resposta.
     * @throws PersistenciaException si hi ha un error d'escriptura.
     */
    public String guardarResposta(RespostaAEnquesta resposta, int codiEnquesta) throws PersistenciaException {
        return respostaDAO.guardar(resposta, codiEnquesta);
    }

    /**
     * Elimina una resposta.
     *
     * @param idResposta ID de la resposta a eliminar.
     * @throws PersistenciaException si hi ha un error d'escriptura.
     */
    public void eliminarResposta(String idResposta) throws PersistenciaException {
        respostaDAO.eliminar(idResposta);
    }

    // ========== Gestió de Clustering ==========

    /**
     * Carrega tots els clusterings d'una enquesta.
     *
     * @param codiEnquesta Codi de l'enquesta.
     * @return Llista de clusterings de l'enquesta.
     * @throws PersistenciaException si hi ha un error de lectura.
     */
    public List<Clustering> carregarClusterings(int codiEnquesta) throws PersistenciaException {
        return clusteringDAO.carregarPerEnquesta(codiEnquesta);
    }

    /**
     * Guarda un clustering.
     *
     * @param clustering Clustering a guardar.
     * @return ID assignat al clustering.
     * @throws PersistenciaException si hi ha un error d'escriptura.
     */
    public String guardarClustering(Clustering clustering) throws PersistenciaException {
        clusteringDAO.guardar(clustering);
        return clustering.getId();
    }

    /**
     * Guarda un clustering amb un ID específic.
     *
     * @param idClustering ID del clustering.
     * @param clustering   Clustering a guardar.
     * @return ID assignat al clustering.
     * @throws PersistenciaException si hi ha un error d'escriptura.
     */
    public String guardarClustering(String idClustering, Clustering clustering) throws PersistenciaException {
        return clusteringDAO.guardar(idClustering, clustering);
    }

    /**
     * Elimina un clustering.
     *
     * @param idClustering ID del clustering a eliminar.
     * @throws PersistenciaException si hi ha un error d'escriptura.
     */
    public void eliminarClustering(String idClustering) throws PersistenciaException {
        clusteringDAO.eliminar(idClustering);
    }

    /**
     * Carrega tots els clusterings guardats.
     *
     * @return Map amb tots els clusterings (id -> clustering).
     * @throws PersistenciaException si hi ha un error de lectura.
     */
    public Map<String, Clustering> carregarTotsClusterings() throws PersistenciaException {
        List<Clustering> llista = clusteringDAO.carregarTots();
        Map<String, Clustering> map = new HashMap<>();
        for (Clustering c : llista) {
            map.put(c.getId(), c);
        }
        return map;
    }

    /**
     * Carrega tots els clusterings guardats i restaura les referències a les
     * enquestes reals.
     *
     * @param enquestes Map d'enquestes reals (codiEnquesta -> Enquesta).
     * @return Map amb tots els clusterings amb referències restaurades (id ->
     *         clustering).
     * @throws PersistenciaException si hi ha un error de lectura.
     */
    public Map<String, Clustering> carregarTotsClusteringsAmbReferencies(Map<Integer, Enquesta> enquestes)
            throws PersistenciaException {
        return clusteringDAO.carregarTotsAmbReferencies(enquestes);
    }

    // ========== Serialització per a Importació/Exportació CSV ==========

    /**
     * Serialitza una llista de preguntes a un string utilitzant el format de
     * persistència.
     *
     * @param preguntes Llista de preguntes a serialitzar.
     * @return String serialitzat amb el format de persistència.
     */
    public String serialitzarPreguntes(List<Pregunta> preguntes) {
        return enquestaDAO.serialitzarPreguntes(preguntes);
    }

    /**
     * Deserialitza una llista de preguntes des d'un string utilitzant el format de
     * persistència.
     *
     * @param preguntesStr String serialitzat amb el format de persistència.
     * @param enquesta     Enquesta a la qual pertanyen les preguntes.
     * @return Llista de preguntes deserialitzades.
     */
    public List<Pregunta> deserialitzarPreguntes(String preguntesStr, Enquesta enquesta) {
        return enquestaDAO.deserialitzarPreguntes(preguntesStr, enquesta);
    }

    /**
     * Serialitza una llista de respostes a un string utilitzant el format de
     * persistència.
     *
     * @param respostes Llista de respostes a serialitzar.
     * @return String serialitzat amb el format de persistència.
     */
    public String serialitzarRespostes(List<RespostaAPregunta> respostes) {
        return respostaDAO.serialitzarRespostes(respostes);
    }

    /**
     * Deserialitza una llista de respostes des d'un string utilitzant el format de
     * persistència.
     *
     * @param respostesStr String serialitzat amb el format de persistència.
     * @return Llista de respostes deserialitzades.
     */
    public List<RespostaAPregunta> deserialitzarRespostes(String respostesStr) {
        return respostaDAO.deserialitzarRespostes(respostesStr);
    }
}
