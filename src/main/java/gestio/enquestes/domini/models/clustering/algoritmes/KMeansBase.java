package gestio.enquestes.domini.models.clustering.algoritmes;

import gestio.enquestes.domini.models.Enquesta;
import gestio.enquestes.domini.models.clustering.Cluster;
import gestio.enquestes.domini.models.clustering.Clustering;
import gestio.enquestes.domini.models.clustering.distancies.DistanciaHeterogenia;

import java.util.ArrayList;
import java.util.List;

/**
 * Classe base abstracta per algorismes de clustering basats en K-means.
 * 
 * @author Marcel Sanz Magnusson
 */
public abstract class KMeansBase implements IAlgorismeClustering {

    protected final IInicialitzacioKMeans inicialitzacio; /** Estratègia d'inicialització */

    /**
     * Constructor amb una estratègia d'inicialització.
     *
     * @param inicialitzacio Estratègia d'inicialització dels representants inicials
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
                    "k (" + k + ") no pot ser superior al nombre d'individus (" + numIndividus + ")"
            );
        }
        if (funcioDistancia == null) {
            throw new IllegalArgumentException("La funció de distància no pot ser null");
        }
    }

    /**
     * Troba el cluster més proper a un individu utilitzant el representant del cluster.
     * Utilitza la distància a les coordenades del representant (Centroide o Medoid).
     *
     * @param indexIndividu Índex de l'individu
     * @param clusters Llista de clusters
     * @param clustering Objecte Clustering que conté les dades
     * @param funcioDistancia Funció de distància (utilitzada si el representant és un Medoid)
     * @return Índex del cluster més proper
     */
    protected int trobarClusterMesProper(int indexIndividu,
                                         List<Cluster> clusters,
                                         Clustering clustering,
                                         DistanciaHeterogenia funcioDistancia) {
        int clusterMesProper = 0;
        double distanciaMinima = Double.MAX_VALUE;

        for (int i = 0; i < clusters.size(); i++) {
            gestio.enquestes.domini.models.clustering.IClusterRepresentant representant = 
                clusters.get(i).getRepresentant();
            double distancia;
            
            // Si el representant és un Medoid, utilitzem la distància entre individus
            Integer indexMedoid = representant.getIndexIndividu();
            if (indexMedoid != null) {
                distancia = funcioDistancia.calcularDistanciaEntreIndividus(indexIndividu, indexMedoid);
            } else {
                // Si és un Centroide, utilitzem la distància euclidiana al centroide
                double[] coordenadesRepresentant = representant.getCoordenades();
                distancia = clustering.calcularDistanciaACentroide(indexIndividu, coordenadesRepresentant);
            }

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
     * @param clusters Llista de clusters
     * @param clustering Objecte Clustering que conté les dades
     * @param funcioDistancia Funció de distància
     * @param numIndividus Nombre d'individus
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
     * Crea els clusters inicials a partir dels medoids seleccionats.
     * Per defecte, crea clusters amb Medoids com a representants.
     *
     * @param medoids Llista d'índexs dels medoids inicials
     * @param clustering Objecte Clustering que conté les dades
     * @return Llista de clusters inicials
     */
    protected List<Cluster> crearClustersInicials(List<Integer> medoids, Clustering clustering) {
        List<Cluster> clusters = new ArrayList<>();
        for (int i = 0; i < medoids.size(); i++) {
            int medoidIndex = medoids.get(i);
            double[] coordenades = clustering.getVectorIndividu(medoidIndex);
            gestio.enquestes.domini.models.clustering.Medoid medoid = 
                new gestio.enquestes.domini.models.clustering.Medoid(medoidIndex, coordenades);
            Cluster c = new Cluster(i, medoid);
            clusters.add(c);
        }
        return clusters;
    }
    
    /**
     * Crea els clusters inicials utilitzant Centroides en lloc de Medoids.
     * Això és útil per K-means on el representant és sempre un centroide calculat.
     *
     * @param medoids Llista d'índexs inicials (utilitzats només per obtenir les coordenades inicials)
     * @param clustering Objecte Clustering que conté les dades
     * @return Llista de clusters inicials amb Centroides
     */
    protected List<Cluster> crearClustersInicialsAmbCentroides(List<Integer> medoids, Clustering clustering) {
        List<Cluster> clusters = new ArrayList<>();
        for (int i = 0; i < medoids.size(); i++) {
            double[] coordenades = clustering.getVectorIndividu(medoids.get(i));
            gestio.enquestes.domini.models.clustering.Centroide centroide = 
                new gestio.enquestes.domini.models.clustering.Centroide(coordenades);
            Cluster c = new Cluster(i, centroide);
            clusters.add(c);
        }
        return clusters;
    }

    //Getter
    public IInicialitzacioKMeans getInicialitzacio() {
        return inicialitzacio;
    }

}

