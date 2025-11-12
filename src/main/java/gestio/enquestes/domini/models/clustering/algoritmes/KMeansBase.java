package gestio.enquestes.domini.models.clustering.algoritmes;

import gestio.enquestes.domini.models.Enquesta;
import gestio.enquestes.domini.models.clustering.Centroide;
import gestio.enquestes.domini.models.clustering.Cluster;
import gestio.enquestes.domini.models.clustering.Clustering;
import gestio.enquestes.domini.models.clustering.distancies.IDistancia;

import java.util.ArrayList;
import java.util.List;

/**
 * Classe base abstracta per algoritmes de clustering basats en K-means.
 *
 * <p>Aquesta classe proporciona funcionalitat comuna compartida entre
 * diferents variants de K-means (iteratiu, single pass, etc.), incloent:
 * <ul>
 *   <li>Validació de paràmetres</li>
 *   <li>Càlcul de distàncies per trobar el cluster més proper</li>
 *   <li>Creació inicial de clusters</li>
 * </ul>
 * </p>
 *
 * <p>Les classes derivades implementen la lògica específica d'execució
 * del clustering (iteratiu, single pass, etc.).</p>
 */
public abstract class KMeansBase implements IAlgorismeClustering {

    protected final IInicialitzacioKMeans inicialitzacio;

    /**
     * Constructor amb una estratègia d'inicialització.
     *
     * @param inicialitzacio Estratègia d'inicialització dels medoids
     * @throws IllegalArgumentException si la inicialització és null
     */
    protected KMeansBase(IInicialitzacioKMeans inicialitzacio) {
        if (inicialitzacio == null) {
            throw new IllegalArgumentException("L'estratègia d'inicialització no pot ser null");
        }
        this.inicialitzacio = inicialitzacio;
    }

    /**
     * Valida els paràmetres d'entrada del clustering.
     *
     * @param enquesta Enquesta amb les dades
     * @param k Nombre de clusters
     * @param funcioDistancia Funció de distància
     * @throws IllegalArgumentException si els paràmetres no són vàlids
     */
    protected void validarParametres(Enquesta enquesta, int k, IDistancia funcioDistancia) {
        if (enquesta == null) {
            throw new IllegalArgumentException("Les dades no poden ser null");
        }
        int numIndividus = enquesta.getNumRespostes();
        if (numIndividus == 0) {
            throw new IllegalArgumentException("Les dades no poden estar buides");
        }
        if (k <= 0) {
            throw new IllegalArgumentException("k ha de ser positiu");
        }
        if (k > numIndividus) {
            throw new IllegalArgumentException(
                    "k (" + k + ") no pot ser superior al nombre d'individus (" + numIndividus + ")"
            );
        }
        if (funcioDistancia == null) {
            throw new IllegalArgumentException("La funció de distància no pot ser null");
        }
    }

    /**
     * Troba el cluster més proper a un individu donat.
     *
     * @param indexIndividu Índex de l'individu
     * @param clusters Llista de clusters
     * @param clustering Objecte Clustering que conté les dades
     * @param funcioDistancia Funció de distància
     * @return Índex del cluster més proper
     */
    protected int trobarClusterMesProper(int indexIndividu,
                                         List<Cluster> clusters,
                                         Clustering clustering,
                                         IDistancia funcioDistancia) {
        int clusterMesProper = 0;
        double distanciaMinima = Double.MAX_VALUE;
        double[] placeholder = clustering.getVectorIndividu(indexIndividu);

        for (int i = 0; i < clusters.size(); i++) {
            Integer medoid = clusters.get(i).getRepresentantIndex();
            double distancia = funcioDistancia.calcularDistancia(
                    placeholder,
                    placeholder,
                    indexIndividu,
                    medoid
            );

            if (distancia < distanciaMinima) {
                distanciaMinima = distancia;
                clusterMesProper = i;
            }
        }

        return clusterMesProper;
    }

    /**
     * Crea els clusters inicials a partir dels medoids seleccionats.
     *
     * @param medoids Llista d'índexs dels medoids inicials
     * @param clustering Objecte Clustering que conté les dades
     * @return Llista de clusters inicials
     */
    protected List<Cluster> crearClustersInicials(List<Integer> medoids, Clustering clustering) {
        List<Cluster> clusters = new ArrayList<>();
        for (int i = 0; i < medoids.size(); i++) {
            double[] placeholder = clustering.getVectorIndividu(medoids.get(i));
            Cluster c = new Cluster(i, new Centroide(placeholder));
            c.setRepresentantIndex(medoids.get(i));
            clusters.add(c);
        }
        return clusters;
    }

    /**
     * Obté l'estratègia d'inicialització utilitzada.
     *
     * @return Estratègia d'inicialització
     */
    public IInicialitzacioKMeans getInicialitzacio() {
        return inicialitzacio;
    }

    public abstract String getNom();
}

