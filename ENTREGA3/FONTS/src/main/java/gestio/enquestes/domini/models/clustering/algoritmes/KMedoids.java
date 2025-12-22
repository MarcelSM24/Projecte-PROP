package gestio.enquestes.domini.models.clustering.algoritmes;

import gestio.enquestes.domini.models.Enquesta;
import gestio.enquestes.domini.models.clustering.Cluster;
import gestio.enquestes.domini.models.clustering.Clustering;
import gestio.enquestes.domini.models.clustering.Medoid;
import gestio.enquestes.domini.models.clustering.distancies.DistanciaHeterogenia;

import java.util.ArrayList;
import java.util.List;

/**
 * Implementació de l'algoritme K-Medoids (PAM - Partitioning Around Medoids).
 * 
 * Similar a K-Means, però utilitza individus reals (Medoids) com a centres dels
 * clústers
 * en lloc de mitjanes calculades. Això el fa més robust davant de valors
 * atípics (outliers)
 * i permet treballar millor amb tipus de dades on la mitjana no està ben
 * definida.
 * 
 * @author Marcel Sanz Magnusson
 */
public class KMedoids extends KMeansBase {

    private static final int MAX_ITERACIONS_DEFAULT = 100;

    /** Nombre màxim d'iteracions per defecte. */
    private int maxIteracions;

    /**
     * Constructor amb estratègia d'inicialització.
     *
     * @param inicialitzacio Estratègia d'inicialització.
     */
    public KMedoids(IInicialitzacio inicialitzacio) {
        this(inicialitzacio, MAX_ITERACIONS_DEFAULT);
    }

    /**
     * Constructor complet.
     *
     * @param inicialitzacio Estratègia d'inicialització.
     * @param maxIteracions  Límit d'iteracions.
     */
    public KMedoids(IInicialitzacio inicialitzacio, int maxIteracions) {
        super(inicialitzacio);
        if (maxIteracions <= 0) {
            throw new IllegalArgumentException("El nombre màxim d'iteracions ha de ser positiu");
        }
        this.maxIteracions = maxIteracions;
    }

    @Override
    public Clustering executar(Enquesta enquesta, int k, DistanciaHeterogenia funcioDistancia) {
        validarParametres(enquesta, k, funcioDistancia);

        Clustering clustering = new Clustering(k, enquesta, funcioDistancia);
        int numIndividus = enquesta.getNumRespostes();

        List<Integer> medoids = inicialitzacio.inicialitzarIndexInicials(enquesta, k, funcioDistancia);
        List<Cluster> clusters = crearClustersInicials(medoids, clustering);

        boolean haConvergit = false;
        int iteracio = 0;

        while (!haConvergit && iteracio < maxIteracions) {
            buidarClusters(clusters);
            assignarIndividusAClusters(clusters, clustering, funcioDistancia, numIndividus);

            List<Integer> nousMedoids = recalcularMedoids(clusters, clustering, funcioDistancia);

            haConvergit = medoids.equals(nousMedoids);

            for (int i = 0; i < k; i++) {
                int medoidIndex = nousMedoids.get(i);
                Medoid nouMedoid = new Medoid(medoidIndex);
                clusters.get(i).setRepresentant(nouMedoid);
            }
            medoids = nousMedoids;
            iteracio++;
        }

        clustering.setClusters(clusters);

        return clustering;
    }

    /**
     * Crea els clústers inicials utilitzant Medoids.
     *
     * @param medoids    Llista d'índexs dels medoids inicials.
     * @param clustering Objecte contextual.
     * @return Llista de clústers inicialitzats.
     */
    @Override
    protected List<Cluster> crearClustersInicials(List<Integer> medoids, Clustering clustering) {
        List<Cluster> clusters = new ArrayList<>();
        for (int i = 0; i < medoids.size(); i++) {
            int medoidIndex = medoids.get(i);
            Medoid medoid = new Medoid(medoidIndex);
            Cluster c = new Cluster(i, medoid);
            clusters.add(c);
        }
        return clusters;
    }

    /**
     * Recalcula el millor medoid per a cada clúster.
     * Per a cada clúster, busca l'individu membre que minimitza la suma de
     * distàncies
     * a la resta de membres (el punt més central).
     *
     * @param clusters        Llista de clústers.
     * @param clustering      Objecte contextual.
     * @param funcioDistancia Funció de distància.
     * @return Llista d'índexs dels nous medoids.
     */
    private List<Integer> recalcularMedoids(List<Cluster> clusters,
            Clustering clustering,
            DistanciaHeterogenia funcioDistancia) {
        List<Integer> nousMedoids = new ArrayList<>();

        for (Cluster cluster : clusters) {
            if (cluster.esBuit()) {
                Integer existent = cluster.getRepresentantIndex();
                if (existent == null) {
                    throw new IllegalStateException("El cluster està buit i no té representant anterior");
                }
                nousMedoids.add(existent);
                continue;
            }
            List<Integer> membres = cluster.getIndexsIndividus();
            double millorCost = Double.MAX_VALUE;
            int millorMedoid = membres.get(0);

            for (int candidat : membres) {
                double cost = 0.0;
                for (int altre : membres) {
                    if (candidat == altre)
                        continue;
                    cost += funcioDistancia.calcularDistanciaEntreIndividus(candidat, altre);
                }
                if (cost < millorCost) {
                    millorCost = cost;
                    millorMedoid = candidat;
                }
            }
            nousMedoids.add(millorMedoid);
        }
        return nousMedoids;
    }

    // Getters i setters

    /**
     * Obté el nombre màxim d'iteracions configurat.
     * 
     * @return Nombre màxim d'iteracions.
     */
    public int getMaxIteracions() {
        return maxIteracions;
    }

    /**
     * Estableix el nombre màxim d'iteracions.
     * 
     * @param maxIteracions Nou límit d'iteracions (ha de ser > 0).
     * @throws IllegalArgumentException si el valor no és positiu.
     */
    public void setMaxIteracions(int maxIteracions) {
        if (maxIteracions <= 0) {
            throw new IllegalArgumentException("El nombre màxim d'iteracions ha de ser positiu");
        }
        this.maxIteracions = maxIteracions;
    }
}
