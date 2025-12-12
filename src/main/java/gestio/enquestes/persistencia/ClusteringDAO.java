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
 * DAO per gestionar la persistència de clusterings en fitxers CSV.
 */
public class ClusteringDAO {

    private static final String NOM_FITXER = "clusterings";
    private static final String[] CAPÇALERA = {
            "idClustering", "enquestaCodi", "k", "tipusDistancia",
            "coeficientSilhouette", "clusters"
    };

    // Cache en memòria
    private Map<String, Clustering> cache;
    private boolean cacheCarregat;
    private int nextId;

    public ClusteringDAO() {
        this.cache = new HashMap<>();
        this.cacheCarregat = false;
        this.nextId = 1;
    }

    /**
     * Carrega tots els clusterings d'una enquesta.
     *
     * @param codiEnquesta Codi de l'enquesta.
     * @return Llista de clusterings de l'enquesta.
     * @throws PersistenciaException si hi ha un error de lectura.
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
     * Carrega un clustering pel seu ID.
     *
     * @param idClustering ID del clustering.
     * @return Clustering trobat o null si no existeix.
     * @throws PersistenciaException si hi ha un error de lectura.
     */
    public Clustering carregarPerId(String idClustering) throws PersistenciaException {
        carregarCacheSiCal();
        return cache.get(idClustering);
    }

    /**
     * Obté tots els IDs de clusterings guardats.
     *
     * @return Llista d'IDs de clusterings.
     * @throws PersistenciaException si hi ha un error de lectura.
     */
    public List<String> obtenirTotsIds() throws PersistenciaException {
        carregarCacheSiCal();
        return new ArrayList<>(cache.keySet());
    }

    /**
     * Carrega tots els clusterings guardats.
     *
     * @return Map amb tots els clusterings (id -> clustering).
     * @throws PersistenciaException si hi ha un error de lectura.
     */
    public Map<String, Clustering> carregarTots() throws PersistenciaException {
        carregarCacheSiCal();
        return new HashMap<>(cache);
    }

    /**
     * Carrega tots els clusterings guardats i restaura les referències a les enquestes reals.
     *
     * @param enquestes Map d'enquestes reals (codiEnquesta -> Enquesta).
     * @return Map amb tots els clusterings amb referències restaurades (id -> clustering).
     * @throws PersistenciaException si hi ha un error de lectura.
     */
    public Map<String, Clustering> carregarTotsAmbReferencies(Map<Integer, Enquesta> enquestes) throws PersistenciaException {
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
                    // Crear un nou clustering amb l'enquesta real
                    TipusDistancia tipusDistancia = clusteringPlaceholder.getTipusDistancia();
                    DistanciaHeterogenia funcioDistancia = new DistanciaHeterogenia(tipusDistancia, enquestaReal);
                    Clustering clusteringReal = new Clustering(clusteringPlaceholder.getK(), enquestaReal, funcioDistancia);
                    
                    // Restaurar coeficient de silhouette si existeix
                    if (clusteringPlaceholder.getCoeficientSilhouette() != null) {
                        clusteringReal.setCoeficientSilhouette(clusteringPlaceholder.getCoeficientSilhouette());
                    }
                    
                    // Restaurar clusters des de la persistència
                    restaurarClusters(clusteringReal, clusteringPlaceholder, enquestaReal);
                    
                    resultat.put(id, clusteringReal);
                }
            }
        }
        
        return resultat;
    }

    /**
     * Restaura els clusters d'un clustering des de la persistència.
     */
    private void restaurarClusters(Clustering clusteringDesti, Clustering clusteringOrigen, Enquesta enquestaReal) {
        List<Cluster> clustersOrigen = clusteringOrigen.getClusters();
        if (clustersOrigen != null && !clustersOrigen.isEmpty()) {
            List<Cluster> clustersRestaurats = new ArrayList<>();
            
            for (Cluster clusterOrigen : clustersOrigen) {
                // Crear un nou cluster amb el mateix ID i representant
                IClusterRepresentant representant = clusterOrigen.getRepresentant();
                
                // Si és un Medoid, mantenir l'índex; si és un Centroide, crear un placeholder
                IClusterRepresentant representantRestaurat;
                if (representant instanceof Medoid) {
                    Medoid medoid = (Medoid) representant;
                    representantRestaurat = new Medoid(medoid.getIndexIndividu());
                } else {
                    // Per a un centroide, crear un placeholder amb valors buits
                    // Els valors reals es calcularan quan es necessiti
                    List<RespostaAPregunta> valorsPlaceholder = new ArrayList<>();
                    if (enquestaReal.getPreguntes() != null && !enquestaReal.getPreguntes().isEmpty()) {
                        for (int i = 0; i < enquestaReal.getPreguntes().size(); i++) {
                            valorsPlaceholder.add(new RespostaLliure(""));
                        }
                    }
                    if (!valorsPlaceholder.isEmpty()) {
                        representantRestaurat = new Centroide(valorsPlaceholder);
                    } else {
                        // Si no hi ha preguntes, crear un centroide buit amb una resposta placeholder
                        valorsPlaceholder.add(new RespostaLliure(""));
                        representantRestaurat = new Centroide(valorsPlaceholder);
                    }
                }
                
                Cluster clusterRestaurat = new Cluster(clusterOrigen.getId(), representantRestaurat);
                
                // Copiar els índexs d'individus
                for (int index : clusterOrigen.getIndexsIndividus()) {
                    clusterRestaurat.afegirIndividu(index);
                }
                
                clustersRestaurats.add(clusterRestaurat);
            }
            
            clusteringDesti.setClusters(clustersRestaurats);
        }
    }

    /**
     * Guarda un clustering al fitxer.
     *
     * @param clustering Clustering a guardar.
     * @return ID assignat al clustering.
     * @throws PersistenciaException si hi ha un error d'escriptura.
     */
    public String guardar(Clustering clustering) throws PersistenciaException {
        return guardar(null, clustering);
    }

    /**
     * Guarda un clustering al fitxer amb un ID específic.
     *
     * @param idClustering ID del clustering (null per generar-ne un de nou).
     * @param clustering Clustering a guardar.
     * @return ID assignat al clustering.
     * @throws PersistenciaException si hi ha un error d'escriptura.
     */
    public String guardar(String idClustering, Clustering clustering) throws PersistenciaException {
        carregarCacheSiCal();
        String id = (idClustering != null && !idClustering.isEmpty()) ? idClustering : generarId();
        cache.put(id, clustering);
        guardarCache();
        return id;
    }

    /**
     * Elimina un clustering del fitxer.
     *
     * @param idClustering ID del clustering a eliminar.
     * @throws PersistenciaException si hi ha un error d'escriptura.
     */
    public void eliminar(String idClustering) throws PersistenciaException {
        carregarCacheSiCal();
        cache.remove(idClustering);
        guardarCache();
    }

    /**
     * Genera un nou ID únic per a un clustering.
     */
    private String generarId() {
        return "CL" + (nextId++);
    }

    /**
     * Carrega el cache des del fitxer si encara no s'ha carregat.
     */
    private void carregarCacheSiCal() throws PersistenciaException {
        if (!cacheCarregat) {
            carregarCache();
            cacheCarregat = true;
        }
    }

    /**
     * Carrega tots els clusterings des del fitxer al cache.
     * NOTA: Els clusterings es carreguen sense la referència a l'enquesta,
     * que s'ha de restaurar després.
     */
    private void carregarCache() throws PersistenciaException {
        cache.clear();
        var pathFitxer = PathProvider.getPathFitxer(NOM_FITXER);
        var línies = CsvUtils.llegirFitxer(pathFitxer);

        if (línies.isEmpty()) {
            return; // Fitxer buit o no existeix
        }

        // Validar capçalera
        var capçalera = línies.get(0);
        CsvUtils.validarCapçalera(capçalera, CAPÇALERA.length);

        // Carregar dades (sense referències completes; es restauraran al domini)
        for (int i = 1; i < línies.size(); i++) {
            var camps = línies.get(i);
            if (camps.size() >= 4) {
                String idClustering = camps.get(0);
                String enquestaCodiStr = camps.get(1);
                String kStr = camps.get(2);
                String tipusDistanciaStr = camps.size() > 3 ? camps.get(3) : "";
                String coeficientSilhouetteStr = camps.size() > 4 ? camps.get(4) : "";
                String clustersStr = camps.size() > 5 ? camps.get(5) : "";

                // Actualitzar nextId
                if (idClustering.startsWith("CL")) {
                    try {
                        int numId = Integer.parseInt(idClustering.substring(2));
                        if (numId >= nextId) {
                            nextId = numId + 1;
                        }
                    } catch (NumberFormatException e) {
                        // Ignorar
                    }
                }

                // Desar un placeholder mínim a cache: el domini restaurarà les referències
                Clustering clusteringPlaceholder = crearPlaceholderClustering(
                        idClustering, enquestaCodiStr, kStr, tipusDistanciaStr, coeficientSilhouetteStr, clustersStr);
                if (clusteringPlaceholder != null) {
                    cache.put(idClustering, clusteringPlaceholder);
                }
            }
        }
    }

    /**
     * Crea un clustering placeholder amb referències mínimes; el domini restaurarà l'enquesta i els clusters reals.
     */
    private Clustering crearPlaceholderClustering(String id, String enquestaCodiStr, String kStr,
                                                  String tipusDistanciaStr, String coefSilStr, String clustersStr) {
        try {
            int k = Integer.parseInt(kStr);
            
            // Crear enquesta i respostes mínimes per satisfer el constructor
            // Utilitzem el codi real de l'enquesta per poder restaurar-la després
            int codiEnquesta = -1;
            try {
                codiEnquesta = Integer.parseInt(enquestaCodiStr);
            } catch (NumberFormatException e) {
                // Si no es pot parsejar, usar -1
            }
            
            Categoria cat = new Categoria("restaurada");
            Enquesta enq = new Enquesta(codiEnquesta, "restaurada", "", cat, "sistema", new java.util.Date());
            
            // Afegir una pregunta lliure per complir el requisit mínim
            PreguntaLliure p = new PreguntaLliure("placeholder", enq);
            enq.afegirPregunta(p);
            
            // Crear suficients respostes placeholder per satisfer k (necessitem almenys k respostes)
            // Utilitzem k respostes per assegurar que el constructor de Clustering accepti el valor de k
            for (int i = 0; i < k; i++) {
                Contestador cont = new Contestador("restaurat" + i, "restaurat" + i, "restaurat" + i + "@placeholder", "placeholder" + i);
                List<RespostaAPregunta> resps = new ArrayList<>();
                resps.add(new RespostaLliure(""));
                enq.afegirResposta(new RespostaAEnquesta(cont, enq, resps));
            }

            TipusDistancia tipus = tipusDistanciaStr != null && !tipusDistanciaStr.isBlank()
                    ? TipusDistancia.valueOf(tipusDistanciaStr)
                    : TipusDistancia.MANHATTAN;
            
            DistanciaHeterogenia dist = new DistanciaHeterogenia(tipus, enq);

            Clustering clustering = new Clustering(k, enq, dist);
            
            // Deserialitzar i restaurar clusters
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
                    // Ignorar errors de parsing
                }
            }
            
            return clustering;
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Deserialitza una llista de clusters des d'un string.
     *
     * @param clustersStr String serialitzat amb clusters separats per |.
     * @param enquesta Enquesta placeholder per crear els clusters.
     * @return Llista de clusters deserialitzats.
     */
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
                continue; // Format invàlid
            }

            try {
                int idCluster = Integer.parseInt(parts[0]);
                String tipusRepresentant = parts[1];
                String valorRepresentant = parts[2];
                String indicesStr = parts[3];

                // Crear representant
                gestio.enquestes.domini.models.clustering.IClusterRepresentant representant;
                if ("Centroide".equals(tipusRepresentant)) {
                    // Per a un centroide, creem un placeholder amb valors buits
                    // Els valors reals es calcularan quan es necessiti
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
                    // Tipus desconegut, crear un centroide per defecte
                    List<RespostaAPregunta> valorsPlaceholder = new ArrayList<>();
                    if (enquesta.getPreguntes() != null && !enquesta.getPreguntes().isEmpty()) {
                        for (int i = 0; i < enquesta.getPreguntes().size(); i++) {
                            valorsPlaceholder.add(new RespostaLliure(""));
                        }
                    }
                    representant = new gestio.enquestes.domini.models.clustering.Centroide(valorsPlaceholder);
                }

                // Crear cluster
                Cluster cluster = new Cluster(idCluster, representant);

                // Afegir índexs d'individus
                if (indicesStr != null && !indicesStr.isBlank()) {
                    List<String> indices = CsvUtils.deserialitzarLlista(indicesStr);
                    for (String idxStr : indices) {
                        if (idxStr != null && !idxStr.isBlank()) {
                            try {
                                int index = Integer.parseInt(idxStr);
                                cluster.afegirIndividu(index);
                            } catch (NumberFormatException e) {
                                // Ignorar índexs invàlids
                            }
                        }
                    }
                }

                clusters.add(cluster);
            } catch (Exception e) {
                // Ignorar clusters amb format invàlid
                System.err.println("Error deserialitzant cluster: " + e.getMessage());
            }
        }

        return clusters;
    }

    /**
     * Guarda el cache al fitxer.
     */
    private void guardarCache() throws PersistenciaException {
        var pathFitxer = PathProvider.getPathFitxer(NOM_FITXER);
        List<List<String>> dades = new ArrayList<>();

        for (Map.Entry<String, Clustering> entry : cache.entrySet()) {
            String idClustering = entry.getKey();
            Clustering clustering = entry.getValue();
            List<String> línia = new ArrayList<>();

            línia.add(idClustering);
            línia.add(clustering.getEnquesta() != null ?
                    String.valueOf(clustering.getEnquesta().getCodiEnquesta()) : "");
            línia.add(String.valueOf(clustering.getK()));
            línia.add(clustering.getTipusDistancia() != null ?
                    clustering.getTipusDistancia().name() : "");
            línia.add(clustering.getCoeficientSilhouette() != null ?
                    String.valueOf(clustering.getCoeficientSilhouette()) : "");
            línia.add(serialitzarClusters(clustering.getClusters()));

            dades.add(línia);
        }

        CsvUtils.escriureFitxer(pathFitxer, List.of(CAPÇALERA), dades);
    }

    /**
     * Serialitza una llista de clusters a un string.
     */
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

    /**
     * Serialitza un cluster a un string.
     */
    private String serialitzarCluster(Cluster cluster) {
        List<String> camps = new ArrayList<>();
        camps.add(String.valueOf(cluster.getId()));

        // Serialitzar representant
        IClusterRepresentant representant = cluster.getRepresentant();
        if (representant instanceof Centroide) {
            camps.add("Centroide");
            // Serialitzar valors del centroide (complex, es pot millorar)
            camps.add("");
        } else if (representant instanceof Medoid) {
            Medoid medoid = (Medoid) representant;
            camps.add("Medoid");
            camps.add(String.valueOf(medoid.getIndexIndividu()));
        } else {
            camps.add("Desconegut");
            camps.add("");
        }

        // Serialitzar índexs d'individus
        List<String> indicesStr = new ArrayList<>();
        for (Integer idx : cluster.getIndexsIndividus()) {
            indicesStr.add(String.valueOf(idx));
        }
        camps.add(CsvUtils.serialitzarLlista(indicesStr));

        return String.join(":", camps);
    }
}

