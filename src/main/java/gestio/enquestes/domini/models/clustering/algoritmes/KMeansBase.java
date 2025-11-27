package gestio.enquestes.domini.models.clustering.algoritmes;

import gestio.enquestes.domini.models.Enquesta;
import gestio.enquestes.domini.models.clustering.Cluster;
import gestio.enquestes.domini.models.clustering.Clustering;
import gestio.enquestes.domini.models.clustering.IClusterRepresentant;
import gestio.enquestes.domini.models.clustering.distancies.DistanciaHeterogenia;

import java.util.List;

/**
 * Classe base abstracta per algorismes de clustering basats en K-means.
 * 
 * @author Marcel Sanz Magnusson
 */
public abstract class KMeansBase implements IAlgorismeClustering {

    protected final IInicialitzacio inicialitzacio;

    /** Estratègia d'inicialització */

    /**
     * Constructor amb una estratègia d'inicialització.
     *
     * @param inicialitzacio Estratègia d'inicialització dels representants inicials
     */
    protected KMeansBase(IInicialitzacio inicialitzacio) {
        if (inicialitzacio == null) {
            throw new IllegalArgumentException("L'estratègia d'inicialització no pot ser null");
        }
        this.inicialitzacio = inicialitzacio;
    }

    /**
     * Valida els paràmetres d'entrada del clustering.
     *
     * @param enquesta        Enquesta amb les dades
     * @param k               Nombre de clusters
     * @param funcioDistancia Funció de distància
     */
    protected void validarParametres(Enquesta enquesta, int k, DistanciaHeterogenia funcioDistancia) {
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
                    "k (" + k + ") no pot ser superior al nombre d'individus (" + numIndividus + ")");
        }
        if (funcioDistancia == null) {
            throw new IllegalArgumentException("La funció de distància no pot ser null");
        }
    }

    /**
     * Troba el cluster més proper a un individu utilitzant el representant del
     * cluster.
     * Utilitza la distància a les coordenades del representant (Centroide o
     * Medoid).
     *
     * @param indexIndividu   Índex de l'individu
     * @param clusters        Llista de clusters
     * @param clustering      Objecte Clustering que conté les dades
     * @param funcioDistancia Funció de distància (utilitzada si el representant és
     *                        un Medoid)
     * @return Índex del cluster més proper
     */
    protected int trobarClusterMesProper(int indexIndividu,
            List<Cluster> clusters,
            Clustering clustering,
            DistanciaHeterogenia funcioDistancia) {
        int clusterMesProper = 0;
        double distanciaMinima = Double.MAX_VALUE;

        for (int i = 0; i < clusters.size(); i++) {
            IClusterRepresentant representant = clusters.get(i)
                    .getRepresentant();
            double distancia;

            // Deleguem el càlcul de la distància al representant (polimorfisme)
            distancia = representant.calcularDistancia(indexIndividu, funcioDistancia);

            if (distancia < distanciaMinima) {
                distanciaMinima = distancia;
                clusterMesProper = i;
            }
        }

        return clusterMesProper;
    }

    /**
     * Assigna cada individu al cluster més proper.
     * Aquest mètode és comú per a tots els algoritmes K-means.
     *
     * @param clusters        Llista de clusters
     * @param clustering      Objecte Clustering que conté les dades
     * @param funcioDistancia Funció de distància
     * @param numIndividus    Nombre d'individus
     */
    protected void assignarIndividusAClusters(List<Cluster> clusters,
            Clustering clustering,
            DistanciaHeterogenia funcioDistancia,
            int numIndividus) {
        for (int i = 0; i < numIndividus; i++) {
            int clusterMesProper = trobarClusterMesProper(i, clusters, clustering, funcioDistancia);
            clusters.get(clusterMesProper).afegirIndividu(i);
        }
    }

    /**
     * Buida tots els clusters eliminant tots els seus membres.
     * 
     * @param clusters Llista de clusters a buidar
     */
    protected void buidarClusters(List<Cluster> clusters) {
        for (Cluster cluster : clusters) {
            cluster.buidar();
        }
    }

    /**
     * Crea els clusters inicials a partir dels índexs seleccionats.
     * Mètode abstracte que implementa cada algoritme segons el seu tipus de
     * representant.
     *
     * @param indexsInicials Llista d'índexs inicials
     * @param clustering     Objecte Clustering que conté les dades
     * @return Llista de clusters inicials
     */
    protected abstract List<Cluster> crearClustersInicials(List<Integer> indexsInicials, Clustering clustering);

    // Getter
    public IInicialitzacio getInicialitzacio() {
        return inicialitzacio;
    }

}
