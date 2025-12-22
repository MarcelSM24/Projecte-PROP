package gestio.enquestes.persistencia;

import gestio.enquestes.domini.models.Categoria;
import gestio.enquestes.domini.models.Contestador;
import gestio.enquestes.domini.models.Enquesta;
import gestio.enquestes.domini.models.PreguntaLliure;
import gestio.enquestes.domini.models.RespostaAPregunta;
import gestio.enquestes.domini.models.RespostaAEnquesta;
import gestio.enquestes.domini.models.RespostaLliure;
import gestio.enquestes.domini.models.clustering.Cluster;
import gestio.enquestes.domini.models.clustering.Clustering;
import gestio.enquestes.domini.models.clustering.Centroide;
import gestio.enquestes.domini.models.clustering.Medoid;
import gestio.enquestes.domini.models.clustering.IClusterRepresentant;
import gestio.enquestes.domini.models.clustering.distancies.DistanciaHeterogenia;
import gestio.enquestes.domini.models.clustering.distancies.TipusDistancia;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Data Access Object (DAO) per a la gestió de la persistència d'objectes
 * Clustering.
 * 
 * Gestiona l'emmagatzematge i recuperació de resultats de clustering en fitxers
 * CSV.
 * Com que els objectes Clustering depenen fortament de les Enquestes i
 * Respostes originals,
 * aquesta classe implementa mecanismes per reconstruir (hidratar) els objectes
 * persistits
 * vinculant-los novament amb les dades vives del sistema.
 * 
 * @author Marcel Sanz Magnusson
 */
public class ClusteringDAO extends AbstractDAO<Clustering, String> {

    /** Nom del fitxer CSV on es guarden les dades. */
    private static final String NOM_FITXER = "clusterings";

    /** Capçalera del fitxer CSV. */
    private static final String[] CAPÇALERA = {
            "idClustering", "enquestaCodi", "k", "tipusDistancia",
            "coeficientSilhouette", "clusters"
    };

    /** Comptador per a la generació d'IDs seqüencials. */
    private int nextId;

    /**
     * Constructor del DAO. Inicialitza el comptador d'IDs.
     */
    public ClusteringDAO() {
        super();
        this.nextId = 1;
    }

    @Override
    protected String getNomFitxer() {
        return NOM_FITXER;
    }

    @Override
    protected String[] getCapçalera() {
        return CAPÇALERA;
    }

    @Override
    protected String obtenirId(Clustering clustering) {
        return clustering.getId();
    }

    /**
     * Converteix una línia del CSV en un objecte Clustering (versió
     * simplificada/placeholder).
     * Nota: L'objecte retornat no està completament funcional fins que no es
     * vincula amb una Enquesta real.
     * 
     * @param camps Llista de camps de la línia CSV.
     * @return Objecte Clustering parcialment reconstruït.
     */
    @Override
    protected Clustering parsejarLínia(List<String> camps) {
        if (camps.size() >= 4) {
            String idClustering = camps.get(0);
            String enquestaCodiStr = camps.get(1);
            String kStr = camps.get(2);
            String tipusDistanciaStr = camps.size() > 3 ? camps.get(3) : "";
            String coeficientSilhouetteStr = camps.size() > 4 ? camps.get(4) : "";
            String clustersStr = camps.size() > 5 ? camps.get(5) : "";

            actualitzarNextId(idClustering);

            Clustering clustering = crearPlaceholderClustering(
                    idClustering, enquestaCodiStr, kStr, tipusDistanciaStr, coeficientSilhouetteStr, clustersStr);

            if (clustering != null) {
                clustering.setId(idClustering);
            }
            return clustering;
        }
        return null;
    }

    /**
     * Converteix un objecte Clustering en una llista de strings per al CSV.
     * 
     * @param clustering Objecte a serialitzar.
     * @return Llista de camps serialitzats.
     */
    @Override
    protected List<String> serialitzarEntitat(Clustering clustering) {
        List<String> línia = new ArrayList<>();
        línia.add(clustering.getId());
        línia.add(clustering.getEnquesta() != null ? String.valueOf(clustering.getEnquesta().getCodiEnquesta()) : "");
        línia.add(String.valueOf(clustering.getK()));
        línia.add(clustering.getTipusDistancia() != null ? clustering.getTipusDistancia().name() : "");
        línia.add(clustering.getCoeficientSilhouette() != null ? String.valueOf(clustering.getCoeficientSilhouette())
                : "");
        línia.add(serialitzarClusters(clustering.getClusters()));
        return línia;
    }

    /**
     * Actualitza el comptador de següent ID basant-se en els IDs llegits.
     * 
     * @param idClustering ID llegit del fitxer.
     */
    private void actualitzarNextId(String idClustering) {
        if (idClustering != null && idClustering.startsWith("CL")) {
            try {
                int numId = Integer.parseInt(idClustering.substring(2));
                if (numId >= nextId) {
                    nextId = numId + 1;
                }
            } catch (NumberFormatException e) {
                // Ignorar IDs mal formats
            }
        }
    }

    /**
     * Carrega tots els clusterings associats a una enquesta específica.
     * 
     * @param codiEnquesta Codi de l'enquesta.
     * @return Llista de clusterings trobats.
     * @throws PersistenciaException si hi ha errors d'accés a dades.
     */
    public List<Clustering> carregarPerEnquesta(int codiEnquesta) throws PersistenciaException {
        carregarCacheSiCal();
        List<Clustering> resultat = new ArrayList<>();
        for (Clustering clustering : cache.values()) {
            if (clustering.getEnquesta() != null &&
                    clustering.getEnquesta().getCodiEnquesta() == codiEnquesta) {
                resultat.add(clustering);
            }
        }
        return resultat;
    }

    /**
     * Obté tots els identificadors de clustering existents.
     * 
     * @return Llista d'IDs.
     * @throws PersistenciaException si hi ha errors d'accés a dades.
     */
    public List<String> obtenirTotsIds() throws PersistenciaException {
        carregarCacheSiCal();
        return new ArrayList<>(cache.keySet());
    }

    /**
     * Carrega tots els clusterings i restaura les referències a les enquestes reals
     * en memòria.
     * Aquest és el mètode principal utilitzat en l'arrencada de l'aplicació.
     *
     * @param enquestes Map d'enquestes carregades en el sistema (codi -> Enquesta).
     * @return Map de clusterings completament funcionals (id -> Clustering).
     * @throws PersistenciaException si hi ha errors d'accés a dades.
     */
    public Map<String, Clustering> carregarTotsAmbReferencies(Map<Integer, Enquesta> enquestes)
            throws PersistenciaException {
        carregarCacheSiCal();
        Map<String, Clustering> resultat = new HashMap<>();

        for (Map.Entry<String, Clustering> entry : cache.entrySet()) {
            String id = entry.getKey();
            Clustering clusteringPlaceholder = entry.getValue();

            // Restaurar referències a l'enquesta real
            if (clusteringPlaceholder != null && clusteringPlaceholder.getEnquesta() != null) {
                int codiEnquesta = clusteringPlaceholder.getEnquesta().getCodiEnquesta();
                Enquesta enquestaReal = enquestes.get(codiEnquesta);
                if (enquestaReal != null) {
                    try {
                        // Crear un nou clustering amb l'enquesta real
                        TipusDistancia tipusDistancia = clusteringPlaceholder.getTipusDistancia();
                        DistanciaHeterogenia funcioDistancia = new DistanciaHeterogenia(tipusDistancia, enquestaReal);
                        Clustering clusteringReal = new Clustering(clusteringPlaceholder.getK(), enquestaReal,
                                funcioDistancia);
                        clusteringReal.setId(id);

                        // Restaurar coeficient de silhouette si existeix
                        if (clusteringPlaceholder.getCoeficientSilhouette() != null) {
                            clusteringReal.setCoeficientSilhouette(clusteringPlaceholder.getCoeficientSilhouette());
                        }

                        // Restaurar clusters des de la persistència
                        restaurarClusters(clusteringReal, clusteringPlaceholder, enquestaReal);

                        resultat.put(id, clusteringReal);
                    } catch (IllegalArgumentException e) {
                        System.err.println("Avís: S'ha ignorat el clustering " + id + " perquè ja no és vàlid: "
                                + e.getMessage());
                    }
                }
            }
        }

        return resultat;
    }

    /**
     * Guarda un clustering generant automàticament un ID si no en té.
     * 
     * @param clustering Objecte a guardar.
     * @throws PersistenciaException si hi ha errors d'escriptura.
     */
    @Override
    public void guardar(Clustering clustering) throws PersistenciaException {
        guardar(null, clustering);
    }

    /**
     * Guarda un clustering amb un ID específic o generat.
     * 
     * @param idClustering ID desitjat (opcional).
     * @param clustering   Objecte a guardar.
     * @return L'ID assignat finalment.
     * @throws PersistenciaException si hi ha errors d'escriptura.
     */
    public String guardar(String idClustering, Clustering clustering) throws PersistenciaException {
        carregarCacheSiCal();
        String id = (idClustering != null && !idClustering.isEmpty()) ? idClustering : generarId();
        clustering.setId(id);
        super.guardar(clustering);
        return id;
    }

    /**
     * Genera un nou ID seqüencial per a un clustering.
     * 
     * @return Nou ID (format "CL" + número).
     */
    private String generarId() {
        return "CL" + (nextId++);
    }

    // Mètodes auxiliars privats per a la reconstrucció d'objectes

    private void restaurarClusters(Clustering clusteringDesti, Clustering clusteringOrigen, Enquesta enquestaReal) {
        List<Cluster> clustersOrigen = clusteringOrigen.getClusters();
        if (clustersOrigen != null && !clustersOrigen.isEmpty()) {
            List<Cluster> clustersRestaurats = new ArrayList<>();

            for (Cluster clusterOrigen : clustersOrigen) {
                IClusterRepresentant representant = clusterOrigen.getRepresentant();
                IClusterRepresentant representantRestaurat;

                if (representant instanceof Medoid) {
                    Medoid medoid = (Medoid) representant;
                    representantRestaurat = new Medoid(medoid.getIndexIndividu());
                } else {
                    List<RespostaAPregunta> valorsPlaceholder = new ArrayList<>();
                    if (enquestaReal.getPreguntes() != null && !enquestaReal.getPreguntes().isEmpty()) {
                        for (int i = 0; i < enquestaReal.getPreguntes().size(); i++) {
                            valorsPlaceholder.add(new RespostaLliure(""));
                        }
                    }
                    if (valorsPlaceholder.isEmpty()) {
                        valorsPlaceholder.add(new RespostaLliure(""));
                    }
                    representantRestaurat = new Centroide(valorsPlaceholder);
                }

                Cluster clusterRestaurat = new Cluster(clusterOrigen.getId(), representantRestaurat);
                for (int index : clusterOrigen.getIndexsIndividus()) {
                    clusterRestaurat.afegirIndividu(index);
                }

                clustersRestaurats.add(clusterRestaurat);
            }

            clusteringDesti.setClusters(clustersRestaurats);
        }
    }

    private Clustering crearPlaceholderClustering(String id, String enquestaCodiStr, String kStr,
            String tipusDistanciaStr, String coefSilStr, String clustersStr) {
        try {
            int k = Integer.parseInt(kStr);

            int codiEnquesta = -1;
            try {
                codiEnquesta = Integer.parseInt(enquestaCodiStr);
            } catch (NumberFormatException e) {
            }

            // Crear enquesta dummy per mantenir l'estructura mínima
            Categoria cat = new Categoria("restaurada");
            Enquesta enq = new Enquesta(codiEnquesta, "restaurada", "", cat, "sistema", new java.util.Date());
            PreguntaLliure p = new PreguntaLliure("placeholder", enq);
            enq.afegirPregunta(p);

            for (int i = 0; i < k; i++) {
                Contestador cont = new Contestador("restaurat" + i, "restaurat" + i, "restaurat" + i + "@placeholder",
                        "placeholder" + i);
                List<RespostaAPregunta> resps = new ArrayList<>();
                resps.add(new RespostaLliure(""));
                enq.afegirResposta(new RespostaAEnquesta(cont, enq, resps));
            }

            TipusDistancia tipus = tipusDistanciaStr != null && !tipusDistanciaStr.isBlank()
                    ? TipusDistancia.valueOf(tipusDistanciaStr)
                    : TipusDistancia.MANHATTAN;

            DistanciaHeterogenia dist = new DistanciaHeterogenia(tipus, enq);
            Clustering clustering = new Clustering(k, enq, dist);

            if (clustersStr != null && !clustersStr.isBlank()) {
                List<Cluster> clusters = deserialitzarClusters(clustersStr, enq);
                if (!clusters.isEmpty()) {
                    clustering.setClusters(clusters);
                }
            }

            if (coefSilStr != null && !coefSilStr.isBlank()) {
                try {
                    clustering.setCoeficientSilhouette(Double.parseDouble(coefSilStr));
                } catch (Exception e) {
                }
            }

            return clustering;
        } catch (Exception e) {
            return null;
        }
    }

    private List<Cluster> deserialitzarClusters(String clustersStr, Enquesta enquesta) {
        List<Cluster> clusters = new ArrayList<>();
        if (clustersStr == null || clustersStr.isBlank()) {
            return clusters;
        }

        List<String> clustersSerialitzats = CsvUtils.deserialitzarLlista(clustersStr);
        for (String clusterStr : clustersSerialitzats) {
            if (clusterStr == null || clusterStr.isBlank()) {
                continue;
            }

            String[] parts = clusterStr.split(":", -1);
            if (parts.length < 4) {
                continue;
            }

            try {
                int idCluster = Integer.parseInt(parts[0]);
                String tipusRepresentant = parts[1];
                String valorRepresentant = parts[2];
                String indicesStr = parts[3];

                gestio.enquestes.domini.models.clustering.IClusterRepresentant representant;
                if ("Centroide".equals(tipusRepresentant)) {
                    List<RespostaAPregunta> valorsPlaceholder = new ArrayList<>();
                    if (enquesta.getPreguntes() != null && !enquesta.getPreguntes().isEmpty()) {
                        for (int i = 0; i < enquesta.getPreguntes().size(); i++) {
                            valorsPlaceholder.add(new RespostaLliure(""));
                        }
                    }
                    representant = new gestio.enquestes.domini.models.clustering.Centroide(valorsPlaceholder);
                } else if ("Medoid".equals(tipusRepresentant)) {
                    int indexMedoid = valorRepresentant != null && !valorRepresentant.isBlank()
                            ? Integer.parseInt(valorRepresentant)
                            : 0;
                    representant = new gestio.enquestes.domini.models.clustering.Medoid(indexMedoid);
                } else {
                    List<RespostaAPregunta> valorsPlaceholder = new ArrayList<>();
                    if (enquesta.getPreguntes() != null && !enquesta.getPreguntes().isEmpty()) {
                        for (int i = 0; i < enquesta.getPreguntes().size(); i++) {
                            valorsPlaceholder.add(new RespostaLliure(""));
                        }
                    }
                    representant = new gestio.enquestes.domini.models.clustering.Centroide(valorsPlaceholder);
                }

                Cluster cluster = new Cluster(idCluster, representant);

                if (indicesStr != null && !indicesStr.isBlank()) {
                    List<String> indices = CsvUtils.deserialitzarLlista(indicesStr);
                    for (String idxStr : indices) {
                        try {
                            int index = Integer.parseInt(idxStr);
                            cluster.afegirIndividu(index);
                        } catch (NumberFormatException e) {
                        }
                    }
                }

                clusters.add(cluster);
            } catch (Exception e) {
                System.err.println("Error deserialitzant cluster: " + e.getMessage());
            }
        }

        return clusters;
    }

    private String serialitzarClusters(List<Cluster> clusters) {
        if (clusters == null || clusters.isEmpty()) {
            return "";
        }
        List<String> clustersSerialitzats = new ArrayList<>();
        for (Cluster cluster : clusters) {
            clustersSerialitzats.add(serialitzarCluster(cluster));
        }
        return CsvUtils.serialitzarLlista(clustersSerialitzats);
    }

    private String serialitzarCluster(Cluster cluster) {
        List<String> camps = new ArrayList<>();
        camps.add(String.valueOf(cluster.getId()));

        IClusterRepresentant representant = cluster.getRepresentant();
        if (representant instanceof Centroide) {
            camps.add("Centroide");
            camps.add("");
        } else if (representant instanceof Medoid) {
            Medoid medoid = (Medoid) representant;
            camps.add("Medoid");
            camps.add(String.valueOf(medoid.getIndexIndividu()));
        } else {
            camps.add("Desconegut");
            camps.add("");
        }

        List<String> indicesStr = new ArrayList<>();
        for (Integer idx : cluster.getIndexsIndividus()) {
            indicesStr.add(String.valueOf(idx));
        }
        camps.add(CsvUtils.serialitzarLlista(indicesStr));

        return String.join(":", camps);
    }
}
