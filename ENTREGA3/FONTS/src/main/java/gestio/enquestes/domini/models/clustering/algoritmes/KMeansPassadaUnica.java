package gestio.enquestes.domini.models.clustering.algoritmes;

import gestio.enquestes.domini.models.Enquesta;
import gestio.enquestes.domini.models.clustering.Cluster;
import gestio.enquestes.domini.models.clustering.Clustering;
import gestio.enquestes.domini.models.clustering.distancies.DistanciaHeterogenia;

import java.util.List;

/**
 * Variant de K-Means que executa una única passada d'assignació.
 * 
 * Aquesta classe s'utilitza principalment per a l'algoritme K-Means++, on la
 * inicialització
 * intel·ligent és sovint suficient per obtenir un resultat acceptable sense un
 * procés iteratiu
 * complet, o com a punt de partida per a altres processos.
 * 
 * @author Marcel Sanz Magnusson
 */
public class KMeansPassadaUnica extends KMeans {

    /**
     * Constructor amb una estratègia d'inicialització específica.
     *
     * @param inicialitzacio Estratègia d'inicialització.
     */
    public KMeansPassadaUnica(IInicialitzacio inicialitzacio) {
        super(inicialitzacio);
    }

    /**
     * Constructor per defecte que utilitza K-Means++.
     */
    public KMeansPassadaUnica() {
        super(new InicialitzacioKMeansPlusPlus());
    }

    /**
     * Executa l'algoritme en una sola passada.
     * 1. Selecciona els representants inicials.
     * 2. Assigna cada individu al centre més proper.
     * 3. Finalitza sense recalcular centroides ni iterar.
     * 
     * @param enquesta        Enquesta amb les dades.
     * @param k               Nombre de clústers.
     * @param funcioDistancia Funció de distància.
     * @return El resultat del clustering.
     */
    @Override
    public Clustering executar(Enquesta enquesta, int k, DistanciaHeterogenia funcioDistancia) {
        validarParametres(enquesta, k, funcioDistancia);

        Clustering clustering = new Clustering(k, enquesta, funcioDistancia);

        List<Integer> indicesInicials = inicialitzacio.inicialitzarIndexInicials(enquesta, k, funcioDistancia);

        List<Cluster> clusters = crearClustersInicials(indicesInicials, clustering);

        int numIndividus = enquesta.getNumRespostes();
        for (int i = 0; i < numIndividus; i++) {
            int clusterMesProper = trobarClusterMesProper(i, clusters, clustering, funcioDistancia);
            clusters.get(clusterMesProper).afegirIndividu(i);
        }

        clustering.setClusters(clusters);

        return clustering;
    }

}
