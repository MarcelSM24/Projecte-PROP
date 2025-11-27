package gestio.enquestes.domini.models.clustering.algoritmes;

import gestio.enquestes.domini.models.Enquesta;
import gestio.enquestes.domini.models.clustering.Cluster;
import gestio.enquestes.domini.models.clustering.Clustering;
import gestio.enquestes.domini.models.clustering.Medoid;
import gestio.enquestes.domini.models.clustering.distancies.DistanciaHeterogenia;

import java.util.ArrayList;
import java.util.List;

/**
 * Implementació de l'algoritme K-medoids per clustering.
 * 
 * Aquest algoritme utilitza medoids (individus reals) en lloc de centroides
 * calculats.
 * Els medoids es recalculen a cada iteració trobant l'individu que minimitza
 * la suma de distàncies a tots els altres membres del cluster.
 * 
 * @author Marcel Sanz Magnusson
 */
public class KMedoids extends KMeansBase {

    private static final int MAX_ITERACIONS_DEFAULT = 100;
    /** Nombre màxim d'iteracions per defecte */

    private int maxIteracions;

    /** Nombre màxim d'iteracions */

    /**
     * Constructor amb una estratègia d'inicialització personalitzada.
     *
     * @param inicialitzacio Estratègia d'inicialització
     */
    public KMedoids(IInicialitzacio inicialitzacio) {
        this(inicialitzacio, MAX_ITERACIONS_DEFAULT);
    }

    /**
     * Constructor complet amb tots els paràmetres.
     *
     * @param inicialitzacio Estratègia d'inicialització
     * @param maxIteracions  Nombre màxim d'iteracions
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

        // Crear Clustering
        Clustering clustering = new Clustering(k, enquesta, funcioDistancia);

        int numIndividus = enquesta.getNumRespostes();

        // Inicialitzar índexs inicials que es faran servir com a medoids
        List<Integer> medoids = inicialitzacio.inicialitzarIndexInicials(enquesta, k, funcioDistancia);

        // Crear clusters inicials
        List<Cluster> clusters = crearClustersInicials(medoids, clustering);

        // Iteració principal de K-medoids
        boolean haConvergit = false;
        int iteracio = 0;

        while (!haConvergit && iteracio < maxIteracions) {
            // Buidar i reassignar individus als clusters
            buidarClusters(clusters);
            assignarIndividusAClusters(clusters, clustering, funcioDistancia, numIndividus);

            // Recalcular medoids per cada cluster
            List<Integer> nousMedoids = recalcularMedoids(clusters, clustering, funcioDistancia);

            // Comprovar convergència (quan els medoids no canvien)
            haConvergit = medoids.equals(nousMedoids);

            // Actualitzar medoids dels clusters
            for (int i = 0; i < k; i++) {
                int medoidIndex = nousMedoids.get(i);
                Medoid nouMedoid = new Medoid(medoidIndex);
                clusters.get(i).setRepresentant(nouMedoid);
            }
            medoids = nousMedoids;
            iteracio++;
        }

        // Assignar clusters al resultat
        clustering.setClusters(clusters);

        return clustering;
    }

    /**
     * Crea els clusters inicials a partir dels medoids seleccionats.
     * Per defecte, crea clusters amb Medoids com a representants.
     *
     * @param medoids    Llista d'índexs dels medoids inicials
     * @param clustering Objecte Clustering que conté les dades
     * @return Llista de clusters inicials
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
     * Recalcula els medoids per cada cluster trobant l'individu que minimitza
     * la suma de distàncies a tots els altres membres del cluster.
     *
     * @param clusters        Llista de clusters
     * @param clustering      Objecte Clustering que conté les dades
     * @param funcioDistancia Funció de distància
     * @return Llista amb els nous medoids calculats
     */
    private List<Integer> recalcularMedoids(List<Cluster> clusters,
            Clustering clustering,
            DistanciaHeterogenia funcioDistancia) {
        List<Integer> nousMedoids = new ArrayList<>();

        for (Cluster cluster : clusters) {
            if (cluster.esBuit()) {
                // Si està buit, mantenim el representant anterior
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

    public int getMaxIteracions() {
        return maxIteracions;
    }

    public void setMaxIteracions(int maxIteracions) {
        if (maxIteracions <= 0) {
            throw new IllegalArgumentException("El nombre màxim d'iteracions ha de ser positiu");
        }
        this.maxIteracions = maxIteracions;
    }
}
