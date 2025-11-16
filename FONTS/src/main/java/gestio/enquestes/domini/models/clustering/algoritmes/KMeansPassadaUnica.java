package gestio.enquestes.domini.models.clustering.algoritmes;

import gestio.enquestes.domini.models.Enquesta;
import gestio.enquestes.domini.models.clustering.Cluster;
import gestio.enquestes.domini.models.clustering.Clustering;
import gestio.enquestes.domini.models.clustering.distancies.DistanciaHeterogenia;

import java.util.List;

/**
 * Implementació d'un algorisme de clustering amb una sola passada (sense iteracions).
 * Classe utilitzada per l'algorisme K-MeansPlusPlus.
 * 
 * @author Marcel Sanz Magnusson
 */
public class KMeansPassadaUnica extends KMeansBase {

    /**
     * Constructor amb una estratègia d'inicialització.
     *
     * @param inicialitzacio Estratègia d'inicialització dels representants inicials
     */
    public KMeansPassadaUnica(IInicialitzacioKMeans inicialitzacio) {
        super(inicialitzacio);
    }

    /**
     * Constructor amb inicialització K-means++ (per compatibilitat).
     */
    public KMeansPassadaUnica() {
        super(new InicialitzacioKMeansPlusPlus());
    }

    @Override
    public Clustering executar(Enquesta enquesta, int k, DistanciaHeterogenia funcioDistancia) {
        validarParametres(enquesta, k, funcioDistancia);

        // Crear l'objecte Clustering
        Clustering clustering = new Clustering(k, enquesta, funcioDistancia);

        // Inicialitzar índexs inicials amb l'estratègia seleccionada (K-means++)
        List<Integer> indicesInicials = inicialitzacio.inicialitzarIndexInicials(enquesta, k, funcioDistancia);

        // Crear clusters amb Centroides
        List<Cluster> clusters = crearClustersInicialsAmbCentroides(indicesInicials, clustering);

        // Assignar cada individu al cluster més proper (una sola vegada, sense iteracions)
        int numIndividus = enquesta.getNumRespostes();
        for (int i = 0; i < numIndividus; i++) {
            int clusterMesProper = trobarClusterMesProper(i, clusters, clustering, funcioDistancia);
            clusters.get(clusterMesProper).afegirIndividu(i);
        }

        // Assignar clusters al resultat
        clustering.setClusters(clusters);

        return clustering;
    }

}

