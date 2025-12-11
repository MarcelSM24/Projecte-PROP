package gestio.enquestes.persistencia.clustering;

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
import gestio.enquestes.persistencia.CsvUtils;
import gestio.enquestes.persistencia.PathProvider;
import gestio.enquestes.persistencia.PersistenciaException;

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
     * Guarda un clustering al fitxer.
     *
     * @param clustering Clustering a guardar.
     * @return ID assignat al clustering.
     * @throws PersistenciaException si hi ha un error d'escriptura.
     */
    public String guardar(Clustering clustering) throws PersistenciaException {
        carregarCacheSiCal();
        String id = generarId();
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
            // Crear enquesta i respostes mínimes per satisfer el constructor (necessita almenys 1 resposta)
            Categoria cat = new Categoria("restaurada");
            Enquesta enq = new Enquesta("restaurada", "", cat, "sistema");
            // Afegir una pregunta lliure i una resposta buida per complir getNumRespostes()>0
            PreguntaLliure p = new PreguntaLliure("placeholder", enq);
            enq.afegirPregunta(p);
            Contestador cont = new Contestador("restaurat", "restaurat", "restaurat@placeholder", "placeholder1");
            List<RespostaAPregunta> resps = new ArrayList<>();
            resps.add(new RespostaLliure(""));
            enq.afegirResposta(new RespostaAEnquesta(cont, enq, resps));

            TipusDistancia tipus = tipusDistanciaStr != null && !tipusDistanciaStr.isBlank()
                    ? TipusDistancia.valueOf(tipusDistanciaStr)
                    : TipusDistancia.MANHATTAN;
            DistanciaHeterogenia dist = new DistanciaHeterogenia(tipus, enq);

            Clustering clustering = new Clustering(k, enq, dist);
            // No deserialitzem clusters detallats aquí; el domini els podrà regenerar si cal
            if (coefSilStr != null && !coefSilStr.isBlank()) {
                try {
                    clustering.setCoeficientSilhouette(Double.parseDouble(coefSilStr));
                } catch (Exception ignored) {
                }
            }
            return clustering;
        } catch (Exception e) {
            return null;
        }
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

