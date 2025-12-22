package gestio.enquestes.persistencia;

import gestio.enquestes.domini.models.Categoria;
import gestio.enquestes.domini.models.Contestador;
import gestio.enquestes.domini.models.Enquesta;
import gestio.enquestes.domini.models.RespostaAEnquesta;
import gestio.enquestes.domini.models.clustering.Cluster;
import gestio.enquestes.domini.models.clustering.Clustering;
import gestio.enquestes.domini.models.RespostaAPregunta;
import gestio.enquestes.domini.models.Usuari;
import gestio.enquestes.domini.models.Pregunta;
import gestio.enquestes.domini.models.PreguntaConjuntsNoOrdenada;

import gestio.enquestes.domini.models.PreguntaUnicaNoOrdenada;
import gestio.enquestes.domini.models.PreguntaUnicaOrdenada;
import gestio.enquestes.domini.models.RespostaConjuntsNoOrdenada;
import gestio.enquestes.domini.models.RespostaLliure;
import gestio.enquestes.domini.models.RespostaNumerica;
import gestio.enquestes.domini.models.RespostaUnicaNoOrdenada;
import gestio.enquestes.domini.models.RespostaUnicaOrdenada;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.time.format.DateTimeFormatter;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Controlador principal de la capa de Persistència.
 * Actua com a façana per a tots els objectes d'accés a dades (DAO) del sistema.
 * 
 * Responsabilitats:
 * - Orquestrar les operacions de lectura i escriptura per a totes les entitats
 * (Usuaris, Enquestes, Categories, Respostes, Clustering).
 * - Gestionar la càrrega i desat de dades en fitxers (CSV i formats propis).
 * - Proporcionar funcionalitats d'importació i exportació de dades.
 * - Assegurar la integritat referencial durant la càrrega de dades
 * (reconstrucció de relacions).
 * 
 * No hereta de cap classe, però utilitza múltiples DAOs per delegar la feina
 * específica.
 * 
 * @author Victor Salinas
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

    /**
     * Exporta una enquesta a un fitxer CSV utilitzant el format de persistència.
     *
     * @param enquesta   Enquesta a exportar
     * @param rutaFitxer Ruta del fitxer CSV de sortida
     * @throws IOException si hi ha error escrivint el fitxer
     */
    public void exportarEnquestaCSV(Enquesta enquesta, String rutaFitxer) throws IOException {
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        List<String> lines = new ArrayList<>();

        // Capçalera d'enquestes
        lines.add("codiEnquesta;titol;descripcio;categoriaNom;creador;dataCreacio;preguntes");

        // Dades de l'enquesta
        List<String> líniaEnquesta = new ArrayList<>();
        líniaEnquesta.add("0"); // Codi temporal
        líniaEnquesta.add(enquesta.getTitol() != null ? enquesta.getTitol() : "");
        líniaEnquesta.add(enquesta.getDescripcio() != null ? enquesta.getDescripcio() : "");
        líniaEnquesta.add(enquesta.getCategoria() != null ? enquesta.getCategoria().getNom() : "");
        líniaEnquesta.add(enquesta.getCreador() != null ? enquesta.getCreador() : "");
        líniaEnquesta.add(enquesta.getDataCreacio() != null ? String.valueOf(enquesta.getDataCreacio().getTime()) : "");
        líniaEnquesta.add(serialitzarPreguntes(enquesta.getPreguntes()));
        lines.add(String.join(";", líniaEnquesta.stream()
                .map(CsvUtils::escapar)
                .collect(java.util.stream.Collectors.toList())));

        // Capçalera de respostes
        lines.add("idResposta;contestadorId;enquestaCodi;dataResposta;respostes");

        // Dades de les respostes
        for (RespostaAEnquesta resposta : enquesta.getRespostes()) {
            List<String> líniaResposta = new ArrayList<>();
            líniaResposta.add("0"); // ID temporal
            líniaResposta.add(resposta.getContestador() != null ? resposta.getContestador().getEmail() : "");
            líniaResposta.add("0"); // Codi d'enquesta temporal
            líniaResposta
                    .add(resposta.getDataResposta() != null ? resposta.getDataResposta().format(dateFormatter) : "");
            líniaResposta.add(serialitzarRespostes(resposta.getRespostes()));
            lines.add(String.join(";", líniaResposta.stream()
                    .map(CsvUtils::escapar)
                    .collect(java.util.stream.Collectors.toList())));
        }

        Files.write(Paths.get(rutaFitxer), lines, StandardCharsets.UTF_8);
    }

    /**
     * Exporta els resultats d'una enquesta a CSV en format llegible.
     *
     * @param enquesta   Enquesta a exportar
     * @param rutaFitxer Ruta del fitxer CSV de sortida
     * @throws IOException si hi ha error escrivint el fitxer
     */
    public void exportarResultats(Enquesta enquesta, String rutaFitxer) throws IOException {
        List<String> lines = new ArrayList<>();

        // Capçalera: Contestador + preguntes
        StringBuilder header = new StringBuilder("Contestador");
        for (int i = 0; i < enquesta.getPreguntes().size(); i++) {
            header.append(",Pregunta ").append(i + 1);
        }
        lines.add(header.toString());

        // Dades de respostes
        for (RespostaAEnquesta resposta : enquesta.getRespostes()) {
            StringBuilder sb = new StringBuilder();
            sb.append(resposta.getContestador().getNom());

            List<RespostaAPregunta> respostesUsuari = resposta.getRespostes();
            List<Pregunta> preguntes = enquesta.getPreguntes();

            for (int i = 0; i < respostesUsuari.size(); i++) {
                sb.append(",");
                if (i < preguntes.size()) {
                    sb.append(formatRespostaCSV(respostesUsuari.get(i), preguntes.get(i)));
                } else {
                    sb.append("");
                }
            }
            lines.add(sb.toString());
        }

        Files.write(Paths.get(rutaFitxer), lines);
    }

    /**
     * Exporta la resposta d'un contestador a una enquesta a CSV.
     *
     * @param resposta   Resposta a exportar
     * @param rutaFitxer Ruta del fitxer CSV de sortida
     * @throws IOException si hi ha error escrivint el fitxer
     */
    public void exportarRespostaContestadorCSV(RespostaAEnquesta resposta, String rutaFitxer) throws IOException {
        List<String> capçalera = List.of("idResposta", "contestadorId", "enquestaCodi", "dataResposta", "respostes");
        List<List<String>> dades = new ArrayList<>();
        List<String> fila = new ArrayList<>();

        fila.add("0"); // ID placeholder
        fila.add(resposta.getContestador().getEmail());
        fila.add(String.valueOf(resposta.getEnquesta().getCodiEnquesta()));

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        fila.add(java.time.LocalDateTime.now().format(formatter));

        fila.add(serialitzarRespostes(resposta.getRespostes()));
        dades.add(fila);

        try {
            CsvUtils.escriureFitxer(Paths.get(rutaFitxer), capçalera, dades);
        } catch (PersistenciaException e) {
            throw new IOException(e);
        }
    }

    /**
     * Exporta un clustering a un fitxer CSV.
     *
     * @param clustering Clustering a exportar
     * @param rutaFitxer Ruta del fitxer CSV de sortida
     * @throws IOException si hi ha error escrivint el fitxer
     */
    public void exportarClusteringCSV(Clustering clustering, String rutaFitxer) throws IOException {
        List<String> lines = new ArrayList<>();
        Enquesta enquesta = clustering.getEnquesta();

        lines.add("ID," + clustering.getId());
        lines.add("Nombre de clusters (k)," + clustering.getK());
        lines.add("Tipus de distància," + clustering.getTipusDistancia().toString());
        lines.add("Nombre d'individus," + clustering.getNumIndividus());

        Double silhouette = clustering.getCoeficientSilhouette();
        lines.add(
                "Coeficient de Silhouette," + (silhouette != null ? String.format("%.4f", silhouette) : "No calculat"));
        lines.add("");

        // Capçalera amb els enunciats de les preguntes
        StringBuilder headerCentroides = new StringBuilder("Cluster ID");
        for (Pregunta pregunta : enquesta.getPreguntes()) {
            headerCentroides.append(",\"").append(pregunta.getEnunciatPregunta()).append("\"");
        }
        lines.add(headerCentroides.toString());

        // Dades dels centroides
        for (Cluster cluster : clustering.getClusters()) {
            StringBuilder sb = new StringBuilder();
            sb.append(cluster.getId());
            List<RespostaAPregunta> centroide = clustering.calcularCentroideHeterogeni(cluster);
            List<Pregunta> preguntes = enquesta.getPreguntes();

            for (int i = 0; i < centroide.size(); i++) {
                sb.append(",");
                if (i < preguntes.size()) {
                    sb.append(formatRespostaCSV(centroide.get(i), preguntes.get(i)));
                }
            }
            lines.add(sb.toString());
        }

        lines.add("");
        lines.add("Cluster ID,Mida,Índex Individu,Nom Contestador");

        List<RespostaAEnquesta> respostes = enquesta.getRespostes();
        for (Cluster cluster : clustering.getClusters()) {
            for (Integer indexIndividu : cluster.getIndexsIndividus()) {
                StringBuilder sb = new StringBuilder();
                sb.append(cluster.getId()).append(",");
                sb.append(cluster.getMida()).append(",");
                sb.append(indexIndividu).append(",");

                if (indexIndividu < respostes.size()) {
                    String nomContestador = respostes.get(indexIndividu).getContestador().getNom();
                    sb.append("\"").append(nomContestador).append("\"");
                } else {
                    sb.append("Desconegut");
                }
                lines.add(sb.toString());
            }
        }

        Files.write(Paths.get(rutaFitxer), lines);
    }

    /**
     * Importa les dades d'una enquesta des d'un CSV.
     * Retorna enquestes amb dades bàsiques, preguntes i respostes (amb usuaris
     * placeholder).
     *
     * @param rutaFitxer Ruta del fitxer CSV
     * @param errors     Array d'enters per comptar errors: [0] = format
     * @return Enquesta importada (amb IDs i referències que caldrà reconciliar al
     *         domini)
     * @throws IOException si hi ha error de lectura o format incorrecte
     */
    public Enquesta importarEnquestaCSV(String rutaFitxer, int[] errors) throws IOException {
        List<String> lines = Files.readAllLines(Paths.get(rutaFitxer), StandardCharsets.UTF_8);
        if (lines.isEmpty())
            throw new IOException("El fitxer CSV està buit");

        Enquesta enquesta = null;
        int i = 0;

        // Cercar i processar la línia de l'enquesta
        while (i < lines.size()) {
            String line = lines.get(i).trim();
            if (line.startsWith("codiEnquesta;titol")) { // Capçalera detectada
                i++; // Saltem capçalera
                if (i < lines.size()) {
                    List<String> campsEnquesta = CsvUtils.parsejarLínia(lines.get(i));
                    enquesta = enquestaDAO.parsejarLínia(campsEnquesta);
                    i++; // Saltem línia de lades
                }
                break;
            }
            i++;
        }

        if (enquesta == null) {
            throw new IOException("No s'ha trobat cap definició d'enquesta vàlida al fitxer CSV.");
        }

        // Cercar i processar les respostes
        while (i < lines.size()) {
            String line = lines.get(i).trim();
            if (line.isEmpty()) {
                i++;
                continue;
            }

            // Si trobem capçalera de respostes, seguim
            if (line.startsWith("idResposta;contestadorId")) {
                i++;
                continue;
            }

            // Intentem parsejar com a resposta
            List<String> campsResposta = CsvUtils.parsejarLínia(line);
            // Validació bàsica per assegurar que és una línia de resposta
            if (campsResposta.size() >= 5) {
                try {
                    RespostaAEnquesta resposta = respostaDAO.parsejarLínia(campsResposta);
                    if (resposta != null) {
                        // Vinculem la resposta a l'enquesta importada
                        Contestador contestador = resposta.getContestador();
                        List<RespostaAPregunta> respostesDetall = resposta.getRespostes();

                        if (respostesDetall.size() == enquesta.getPreguntes().size()) {
                            RespostaAEnquesta novaResposta = new RespostaAEnquesta(contestador, enquesta,
                                    respostesDetall);
                            novaResposta.setId(resposta.getId());
                            enquesta.afegirResposta(novaResposta);
                        } else {
                            if (errors != null && errors.length > 0)
                                errors[0]++;
                        }
                    }
                } catch (Exception e) {
                    if (errors != null && errors.length > 0)
                        errors[0]++;
                    // Ignorem línies mal formades
                }
            } else {
                if (errors != null && errors.length > 0)
                    errors[0]++;
            }
            i++;
        }

        return enquesta;

    }

    /**
     * Importa respostes des d'un CSV.
     *
     * @param rutaFitxer Ruta del fitxer
     * @param errors     Array d'enters per comptar errors: [0] = format
     * @return Llista de parells {@code <Email, List<RespostaAPregunta>>}
     * @throws IOException si error
     */
    public List<Map.Entry<String, List<RespostaAPregunta>>> importarRespostesCSV(String rutaFitxer, int[] errors)
            throws IOException {
        List<Map.Entry<String, List<RespostaAPregunta>>> resultat = new ArrayList<>();
        List<String> lines = Files.readAllLines(Paths.get(rutaFitxer), StandardCharsets.UTF_8);

        for (String line : lines) {
            line = line.trim();
            if (line.isEmpty() || line.startsWith("idResposta;contestadorId")
                    || line.startsWith("codiEnquesta;titol")) {
                continue;
            }

            List<String> camps = CsvUtils.parsejarLínia(line);
            try {
                // El DAO espera cert format, aprofitem-lo
                RespostaAEnquesta resposta = respostaDAO.parsejarLínia(camps);

                if (resposta != null && resposta.getContestador() != null) {
                    resultat.add(Map.entry(resposta.getContestador().getEmail(), resposta.getRespostes()));
                } else {
                    if (errors != null && errors.length > 0)
                        errors[0]++;
                }
            } catch (Exception e) {
                if (errors != null && errors.length > 0)
                    errors[0]++;
                // Ignore malformed lines
            }
        }
        return resultat;
    }

    /**
     * Guarda una enquesta importada completa (amb preguntes i respostes).
     * Gestiona la creació de categories i usuaris si cal.
     * 
     * @param imported       Enquesta amb dades temporals (codi 0, preguntes,
     *                       respostes)
     * @param requestorEmail Email de l'usuari que fa la importació (per defecte com
     *                       a creador si cal)
     * @return La nova Enquesta persistida amb ID real i dades actualitzades
     * @throws PersistenciaException si hi ha errors d'escriptura
     */
    public Enquesta guardarEnquestaImportada(Enquesta imported, String requestorEmail) throws PersistenciaException {
        // Gestionar Categoria
        String nomCat = imported.getCategoria().getNom();
        Categoria categoria = categoriaDAO.carregarPerNom(nomCat);
        if (categoria == null) {
            categoria = new Categoria(nomCat);
            categoriaDAO.guardar(categoria);
        }

        // Gestionar Creador
        String emailCreador = imported.getCreador();
        Usuari creador = usuariDAO.carregarPerEmail(emailCreador);
        // Si el creador no existeix o no és admin, assignem el requestor
        if (creador == null || !(creador instanceof gestio.enquestes.domini.models.Administrador)) {
            // Intentem carregar el requestor
            creador = usuariDAO.carregarPerEmail(requestorEmail);
            if (creador == null) {
                // Fallback d'emergència (no hauria de passar si el requestor està autenticat)
                throw new PersistenciaException("No s'ha pogut determinar un creador vàlid per l'enquesta");
            }
            emailCreador = requestorEmail;
        }

        // Creem la nova enquesta
        Enquesta novaEnquesta = new Enquesta(imported.getTitol(), imported.getDescripcio(), categoria, emailCreador);

        // Assegurar que el codi no trepitja cap existent (paranoia check)
        while (enquestaDAO.carregarPerCodi(novaEnquesta.getCodiEnquesta()) != null) {
            // Això forçarà incrementar l'estàtic intern d'Enquesta
            novaEnquesta = new Enquesta(imported.getTitol(), imported.getDescripcio(), categoria, emailCreador);
        }

        // Afegir preguntes
        String preguntesSerialitzades = serialitzarPreguntes(imported.getPreguntes());
        List<Pregunta> preguntesClonades = deserialitzarPreguntes(preguntesSerialitzades, novaEnquesta);

        for (Pregunta p : preguntesClonades) {
            novaEnquesta.afegirPregunta(p);
        }

        // Guardar Enquesta (Header + Preguntes)
        enquestaDAO.guardar(novaEnquesta);

        // Importar i Guardar Respostes
        guardarRespostesImportades(imported.getRespostes(), novaEnquesta.getCodiEnquesta(), novaEnquesta);

        return novaEnquesta;
    }

    /**
     * Guarda les respostes d'una enquesta importada, assegurant que els usuaris
     * existeixin.
     * 
     * @param respostes    Llista de respostes a importar
     * @param codiEnquesta Codi de la nova enquesta creada
     */
    public void guardarRespostesImportades(List<RespostaAEnquesta> respostes, int codiEnquesta, Enquesta enquesta) {
        for (RespostaAEnquesta resp : respostes) {
            String emailCont = resp.getContestador().getEmail();

            try {
                // Assegurar que el contestador existeix
                Usuari usuari = usuariDAO.carregarPerEmail(emailCont);
                Contestador contestador;

                if (usuari == null) {
                    // Crear usuari placeholder
                    contestador = new Contestador("id_" + emailCont.split("@")[0], emailCont.split("@")[0], emailCont,
                            "importedPassword123");
                    usuariDAO.guardar(contestador);
                } else if (usuari instanceof Contestador) {
                    contestador = (Contestador) usuari;
                } else {
                    // Si és admin, no pot ser contestador (segons lògica actual, encara que no és
                    // estricte en model)
                    continue;
                }

                // Comprovar si ja ha respost (per evitar duplicats d'execució
                List<RespostaAEnquesta> existents = respostaDAO.carregarPerEnquesta(codiEnquesta);
                boolean jaHaRespost = existents.stream().anyMatch(r -> r.getContestador().getEmail().equals(emailCont));

                if (!jaHaRespost) {
                    // Important: La resposta que ve de l'objecte importat té referències antigues o
                    // nulles
                    // Hem de crear una nova resposta amb les referències correctes
                    RespostaAEnquesta novaResposta = new RespostaAEnquesta(contestador, enquesta, resp.getRespostes());

                    // Actualitzar referències en memòria
                    enquesta.afegirResposta(novaResposta);
                    contestador.afegirResposta(novaResposta);
                    contestador.incrementarEnquestesContestades();

                    // Guardar resposta
                    respostaDAO.guardar(novaResposta, codiEnquesta);

                    // També és recomanable guardar l'estat actualitzat de l'usuari (per
                    // contestades++)
                    usuariDAO.guardar(contestador);
                }
            } catch (Exception e) {
                System.err.println("Error guardant resposta importada de " + emailCont + ": " + e.getMessage());
            }
        }
    }

    /**
     * Auxiliar per formatar una resposta a format CSV segons el seu tipus.
     * 
     * @param resposta Resposta a formatar.
     * @param pregunta Pregunta associada per obtenir opcions si cal.
     * @return String amb el valor formatat per al CSV.
     */
    private String formatRespostaCSV(RespostaAPregunta resposta, Pregunta pregunta) {
        if (resposta instanceof RespostaNumerica) {
            return String.valueOf(((RespostaNumerica) resposta).getValor());
        } else if (resposta instanceof RespostaUnicaOrdenada) {
            int idx = ((RespostaUnicaOrdenada) resposta).getIndex();
            if (pregunta instanceof PreguntaUnicaOrdenada) {
                List<String> opc = ((PreguntaUnicaOrdenada) pregunta).getOpcions();
                if (idx >= 1 && idx <= opc.size())
                    return opc.get(idx - 1);
            }
            return String.valueOf(idx);
        } else if (resposta instanceof RespostaUnicaNoOrdenada) {
            int idx = ((RespostaUnicaNoOrdenada) resposta).getIndex();
            if (pregunta instanceof PreguntaUnicaNoOrdenada) {
                List<String> opc = ((PreguntaUnicaNoOrdenada) pregunta).getOpcions();
                if (idx >= 1 && idx <= opc.size())
                    return opc.get(idx - 1);
            }
            return String.valueOf(idx);
        } else if (resposta instanceof RespostaConjuntsNoOrdenada) {
            List<Integer> indices = ((RespostaConjuntsNoOrdenada) resposta).getIndices();
            List<String> opc = (pregunta instanceof PreguntaConjuntsNoOrdenada)
                    ? ((PreguntaConjuntsNoOrdenada) pregunta).getOpcions()
                    : null;

            StringBuilder sb = new StringBuilder("\"");
            for (int k = 0; k < indices.size(); k++) {
                if (k > 0)
                    sb.append(", ");
                int val = indices.get(k);
                if (opc != null && val >= 1 && val <= opc.size())
                    sb.append(opc.get(val - 1));
                else
                    sb.append(val);
            }
            sb.append("\"");
            return sb.toString();
        } else if (resposta instanceof RespostaLliure) {
            return "\"" + ((RespostaLliure) resposta).getText().replace("\"", "\"\"") + "\"";
        }
        return "";
    }
}
