package gestio.enquestes.domini.models.clustering.algoritmes;

import gestio.enquestes.domini.models.Enquesta;
import gestio.enquestes.domini.models.clustering.Centroide;
import gestio.enquestes.domini.models.clustering.Cluster;
import gestio.enquestes.domini.models.clustering.Clustering;
import gestio.enquestes.domini.models.clustering.distancies.IDistancia;

import java.util.ArrayList;
import java.util.List;

/**
 * Implementació de l'algoritme K-means iteratiu per clustering.
 *
 * <p><strong>Com funciona K-means:</strong>
 * K-means és un algoritme iteratiu que busca dividir les dades en k clusters
 * minimitzant la suma de distàncies entre els punts i els seus medoids.
 * </p>
 *
 * <p><strong>Algoritme:</strong>
 * <ol>
 *   <li><strong>Inicialització:</strong> Escollir k medoids inicials (amb l'estratègia seleccionada)</li>
 *   <li><strong>Iteració (fins a convergència):</strong>
 *     <ul>
 *       <li>Assignar cada individu al cluster del medoid més proper</li>
 *       <li>Recalcular els medoids de cada cluster (trobar el millor representant)</li>
 *       <li>Comprovar si els medoids han canviat (convergència)</li>
 *     </ul>
 *   </li>
 *   <li><strong>Resultat:</strong> Clustering òptim amb medoids ajustats</li>
 * </ol>
 * </p>
 *
 * <p><strong>Per què recalcular medoids?</strong>
 * Els medoids inicials poden no ser els millors representants dels clusters.
 * Recalcular-los després de cada assignació millora la qualitat del clustering
 * i permet que l'algoritme convergeixi cap a una solució òptima.
 * </p>
 *
 * <p>En aquesta implementació utilitzem una variant basada en medoids (K-medoids),
 * de manera que l'algoritme és totalment agnòstic del tipus de dades i només
 * requereix una funció de distància.</p>
 *
 * <p><strong>Diferenciació amb Single Pass:</strong>
 * Aquest és el K-means estàndard (iteratiu). Per a una variant d'una sola passada
 * sense iteracions, vegeu {@link KMeansPassadaUnica}.
 * </p>
 */
public class KMeans extends KMeansBase {

    private static final int MAX_ITERACIONS_DEFAULT = 100;
    private static final double TOLERANCIA_DEFAULT = 1e-4;

    private int maxIteracions;
    private double tolerancia;

    /**
     * Constructor per defecte amb inicialització aleatòria.
     */
    public KMeans() {
        this(new InicialitzacioRandom(), MAX_ITERACIONS_DEFAULT, TOLERANCIA_DEFAULT);
    }

    /**
     * Constructor amb una llavor per a la inicialització aleatòria.
     *
     * @param seed Llavor per al generador aleatori
     */
    public KMeans(long seed) {
        this(new InicialitzacioRandom(seed), MAX_ITERACIONS_DEFAULT, TOLERANCIA_DEFAULT);
    }

    /**
     * Constructor amb una estratègia d'inicialització personalitzada.
     *
     * @param inicialitzacio Estratègia d'inicialització
     */
    public KMeans(IInicialitzacioKMeans inicialitzacio) {
        this(inicialitzacio, MAX_ITERACIONS_DEFAULT, TOLERANCIA_DEFAULT);
    }

    /**
     * Constructor complet amb tots els paràmetres.
     *
     * @param inicialitzacio Estratègia d'inicialització
     * @param maxIteracions Nombre màxim d'iteracions
     * @param tolerancia Tolerància per a la convergència
     */
    public KMeans(IInicialitzacioKMeans inicialitzacio, int maxIteracions, double tolerancia) {
        super(inicialitzacio);
        if (maxIteracions <= 0) {
            throw new IllegalArgumentException("El nombre màxim d'iteracions ha de ser positiu");
        }
        if (tolerancia < 0) {
            throw new IllegalArgumentException("La tolerància no pot ser negativa");
        }
        this.maxIteracions = maxIteracions;
        this.tolerancia = tolerancia;
    }

    @Override
    public Clustering executar(Enquesta enquesta, int k, IDistancia funcioDistancia) {
        validarParametres(enquesta, k, funcioDistancia);

        // Crear l'objecte Clustering
        Clustering clustering = new Clustering(k, enquesta, funcioDistancia);

        int numIndividus = enquesta.getNumRespostes();

        // Inicialitzar medoids (índexs d'individus)
        List<Integer> medoids = inicialitzacio.inicialitzarMedoids(enquesta, k, funcioDistancia);

        // Crear clusters inicials
        List<Cluster> clusters = crearClustersInicials(medoids, clustering);

        // Iteració principal de K-means
        boolean haConvergit = false;
        int iteracio = 0;

        while (!haConvergit && iteracio < maxIteracions) {
            // Pas 1: Buidar clusters
            for (Cluster cluster : clusters) {
                cluster.buidar();
            }

            // Pas 2: Assignar cada individu al cluster del medoid més proper
            assignarIndividusAClusters(clusters, clustering, funcioDistancia, numIndividus);

            // Pas 3: Recalcular medoids per cada cluster
            List<Integer> nousMedoids = recalcularMedoids(clusters, clustering, funcioDistancia);

            // Comprovar convergència
            haConvergit = medoids.equals(nousMedoids);

            // Actualitzar medoids i centroides placeholders
            for (int i = 0; i < k; i++) {
                clusters.get(i).setRepresentantIndex(nousMedoids.get(i));
                double[] placeholder = clustering.getVectorIndividu(nousMedoids.get(i));
                clusters.get(i).setCentroide(new Centroide(placeholder));
            }
            medoids = nousMedoids;

            iteracio++;
        }

        // Assignar clusters al resultat
        clustering.setClusters(clusters);

        return clustering;
    }


    /**
     * Assigna cada individu al cluster més proper.
     *
     * @param clusters Llista de clusters
     * @param clustering Objecte Clustering que conté les dades
     * @param funcioDistancia Funció de distància
     * @param numIndividus Nombre d'individus
     */
    private void assignarIndividusAClusters(List<Cluster> clusters,
                                            Clustering clustering,
                                            IDistancia funcioDistancia,
                                            int numIndividus) {
        for (int i = 0; i < numIndividus; i++) {
            int clusterMesProper = trobarClusterMesProper(i, clusters, clustering, funcioDistancia);
            clusters.get(clusterMesProper).afegirIndividu(i);
        }
    }

    private List<Integer> recalcularMedoids(List<Cluster> clusters,
                                            Clustering clustering,
                                            IDistancia funcioDistancia) {
        List<Integer> nousMedoids = new ArrayList<>();
        double[] placeholder = new double[clustering.getEnquesta().getPreguntes().size()];

        for (Cluster cluster : clusters) {
            if (cluster.esBuit()) {
                // Si està buit, mantenim el representant anterior (si n'hi ha)
                Integer existent = cluster.getRepresentantIndex();
                nousMedoids.add(existent != null ? existent : 0);
                continue;
            }
            List<Integer> membres = cluster.getIndexsIndividus();
            double millorCost = Double.MAX_VALUE;
            int millorMedoid = membres.get(0);

            for (int candidat : membres) {
                double cost = 0.0;
                for (int altre : membres) {
                    if (candidat == altre) continue;
                    cost += funcioDistancia.calcularDistancia(
                            placeholder, placeholder, candidat, altre
                    );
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


    @Override
    public String getNom() {
        return "K-Means (" + inicialitzacio.getNom() + ")";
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

    public double getTolerancia() {
        return tolerancia;
    }

    public void setTolerancia(double tolerancia) {
        if (tolerancia < 0) {
            throw new IllegalArgumentException("La tolerància no pot ser negativa");
        }
        this.tolerancia = tolerancia;
    }
}