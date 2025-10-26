package gestio.enquestes.domini.models.clustering.algoritmes;

import gestio.enquestes.domini.models.EnquestesResoltes;
import gestio.enquestes.domini.models.EnquestaResolta;
import gestio.enquestes.domini.models.PreguntaResolta;
import gestio.enquestes.domini.models.clustering.*;
import gestio.enquestes.domini.models.clustering.distancies.IDistancia;

import java.util.*;

/**
 * Implementació de l'algoritme K-means per clustering.
 */
public class KMeans implements IAlgorismeClustering {

    private static final int MAX_ITERACIONS_DEFAULT = 100;
    private static final double TOLERANCIA_DEFAULT = 1e-4;

    private int maxIteracions;
    private double tolerancia;
    private Random random;
    private InicialitzacioKMeans inicialitzacio;

    public enum InicialitzacioKMeans {
        RANDOM,
        KMEANS_PLUS_PLUS
    }

    public KMeans() {
        this(InicialitzacioKMeans.RANDOM, MAX_ITERACIONS_DEFAULT, TOLERANCIA_DEFAULT, new Random());
    }

    public KMeans(long seed) {
        this(InicialitzacioKMeans.RANDOM, MAX_ITERACIONS_DEFAULT, TOLERANCIA_DEFAULT, new Random(seed));
    }

    public KMeans(InicialitzacioKMeans inicialitzacio) {
        this(inicialitzacio, MAX_ITERACIONS_DEFAULT, TOLERANCIA_DEFAULT, new Random());
    }

    public KMeans(InicialitzacioKMeans inicialitzacio, int maxIteracions, double tolerancia, Random random) {
        if (maxIteracions <= 0) {
            throw new IllegalArgumentException("El nombre màxim d'iteracions ha de ser positiu");
        }
        if (tolerancia < 0) {
            throw new IllegalArgumentException("La tolerància no pot ser negativa");
        }
        this.inicialitzacio = inicialitzacio;
        this.maxIteracions = maxIteracions;
        this.tolerancia = tolerancia;
        this.random = random;
    }

    @Override
    public Clustering executar(EnquestesResoltes enquestesResoltes, int k, IDistancia funcioDistancia) {
        validarParametres(enquestesResoltes, k, funcioDistancia);

        // Crear l'objecte Clustering
        Clustering clustering = new Clustering(k, enquestesResoltes, funcioDistancia);

        // Inicialitzar centroides
        List<Centroide> centroides = inicialitzarCentroides(enquestesResoltes, k, funcioDistancia);

        // Crear clusters inicials
        List<Cluster> clusters = new ArrayList<>();
        for (int i = 0; i < k; i++) {
            clusters.add(new Cluster(i, centroides.get(i)));
        }

        // Iteració principal de K-means
        boolean haConvergit = false;
        int iteracio = 0;

        while (!haConvergit && iteracio < maxIteracions) {
            // Pas 1: Buidar clusters
            for (Cluster cluster : clusters) {
                cluster.buidar();
            }

            // Pas 2: Assignar cada individu al cluster més proper
            int numIndividus = enquestesResoltes.getNumIndividus();
            for (int i = 0; i < numIndividus; i++) {
                double[] vector = getVectorIndividu(enquestesResoltes, i);
                int clusterMesProper = trobarClusterMesProper(vector, clusters, funcioDistancia);
                clusters.get(clusterMesProper).afegirIndividu(i);
            }

            // Pas 3: Recalcular centroides
            List<Centroide> nousCentroides = recalcularCentroides(clusters, enquestesResoltes);

            // Comprovar convergència
            haConvergit = haConvergit(centroides, nousCentroides, funcioDistancia);

            // Actualitzar centroides
            for (int i = 0; i < k; i++) {
                clusters.get(i).setCentroide(nousCentroides.get(i));
            }
            centroides = nousCentroides;

            iteracio++;
        }

        // Assignar clusters al resultat
        clustering.setClusters(clusters);

        return clustering;
    }

    private List<Centroide> inicialitzarCentroides(EnquestesResoltes enquestesResoltes,
                                                   int k,
                                                   IDistancia funcioDistancia) {
        if (inicialitzacio == InicialitzacioKMeans.KMEANS_PLUS_PLUS) {
            return inicialitzarKMeansPlusPlus(enquestesResoltes, k, funcioDistancia);
        } else {
            return inicialitzarRandom(enquestesResoltes, k);
        }
    }

    private List<Centroide> inicialitzarRandom(EnquestesResoltes enquestesResoltes, int k) {
        List<Centroide> centroides = new ArrayList<>();
        List<Integer> indexsEscollits = new ArrayList<>();
        int numIndividus = enquestesResoltes.getNumIndividus();

        while (centroides.size() < k) {
            int index = random.nextInt(numIndividus);
            if (!indexsEscollits.contains(index)) {
                double[] vector = getVectorIndividu(enquestesResoltes, index);
                centroides.add(new Centroide(vector));
                indexsEscollits.add(index);
            }
        }

        return centroides;
    }

    private List<Centroide> inicialitzarKMeansPlusPlus(EnquestesResoltes enquestesResoltes,
                                                       int k,
                                                       IDistancia funcioDistancia) {
        List<Centroide> centroides = new ArrayList<>();
        int numIndividus = enquestesResoltes.getNumIndividus();

        // Escollir el primer centroide a l'atzar
        int primerIndex = random.nextInt(numIndividus);
        centroides.add(new Centroide(getVectorIndividu(enquestesResoltes, primerIndex)));

        // Escollir la resta de centroides
        for (int i = 1; i < k; i++) {
            double[] distanciesMinimes = new double[numIndividus];
            double sumaDistancies = 0.0;

            for (int j = 0; j < numIndividus; j++) {
                double[] vector = getVectorIndividu(enquestesResoltes, j);
                double distanciaMinima = Double.MAX_VALUE;

                for (Centroide centroide : centroides) {
                    double dist = funcioDistancia.calcularDistancia(vector, centroide.getCoordenades());
                    if (dist < distanciaMinima) {
                        distanciaMinima = dist;
                    }
                }

                distanciesMinimes[j] = distanciaMinima * distanciaMinima; // D²
                sumaDistancies += distanciesMinimes[j];
            }

            // Escollir el següent centroide proporcionalment a D²
            double valorAleatori = random.nextDouble() * sumaDistancies;
            double acumulat = 0.0;
            int indexEscollit = 0;

            for (int j = 0; j < numIndividus; j++) {
                acumulat += distanciesMinimes[j];
                if (acumulat >= valorAleatori) {
                    indexEscollit = j;
                    break;
                }
            }

            centroides.add(new Centroide(getVectorIndividu(enquestesResoltes, indexEscollit)));
        }

        return centroides;
    }

    private int trobarClusterMesProper(double[] vector, List<Cluster> clusters, IDistancia funcioDistancia) {
        int clusterMesProper = 0;
        double distanciaMinima = Double.MAX_VALUE;

        for (int i = 0; i < clusters.size(); i++) {
            double distancia = funcioDistancia.calcularDistancia(
                    vector,
                    clusters.get(i).getCentroide().getCoordenades()
            );

            if (distancia < distanciaMinima) {
                distanciaMinima = distancia;
                clusterMesProper = i;
            }
        }

        return clusterMesProper;
    }

    private List<Centroide> recalcularCentroides(List<Cluster> clusters,
                                                 EnquestesResoltes enquestesResoltes) {
        List<Centroide> nousCentroides = new ArrayList<>();
        int numPreguntes = enquestesResoltes.getEnquestesResoltes().get(0).getPreguntesResoltes().size();

        for (Cluster cluster : clusters) {
            if (cluster.esBuit()) {
                // Si el cluster està buit, mantenir el centroide actual
                nousCentroides.add(cluster.getCentroide());
            } else {
                double[] sumatori = new double[numPreguntes];

                // Sumar tots els vectors del cluster
                for (int indexIndividu : cluster.getIndexsIndividus()) {
                    double[] vector = getVectorIndividu(enquestesResoltes, indexIndividu);
                    for (int j = 0; j < numPreguntes; j++) {
                        sumatori[j] += vector[j];
                    }
                }

                // Calcular la mitjana
                int mida = cluster.getMida();
                for (int j = 0; j < numPreguntes; j++) {
                    sumatori[j] /= mida;
                }

                nousCentroides.add(new Centroide(sumatori));
            }
        }

        return nousCentroides;
    }

    private boolean haConvergit(List<Centroide> centroidesAntics,
                                List<Centroide> centroidesNous,
                                IDistancia funcioDistancia) {
        for (int i = 0; i < centroidesAntics.size(); i++) {
            double distancia = funcioDistancia.calcularDistancia(
                    centroidesAntics.get(i).getCoordenades(),
                    centroidesNous.get(i).getCoordenades()
            );

            if (distancia > tolerancia) {
                return false;
            }
        }
        return true;
    }

    /**
     * Mètode auxiliar per obtenir el vector d'un individu.
     */
    private double[] getVectorIndividu(EnquestesResoltes enquestesResoltes, int index) {
        List<PreguntaResolta> preguntes = enquestesResoltes.getEnquestesResoltes()
                .get(index)
                .getPreguntesResoltes();

        double[] vector = new double[preguntes.size()];
        for (int j = 0; j < preguntes.size(); j++) {
            vector[j] = preguntes.get(j).getValor();
        }

        return vector;
    }

    private void validarParametres(EnquestesResoltes enquestesResoltes, int k, IDistancia funcioDistancia) {
        if (enquestesResoltes == null) {
            throw new IllegalArgumentException("Les dades no poden ser null");
        }
        int numIndividus = enquestesResoltes.getNumIndividus();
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

    @Override
    public String getNom() {
        return "K-Means (" + inicialitzacio + ")";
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

    public InicialitzacioKMeans getInicialitzacio() {
        return inicialitzacio;
    }

    public void setInicialitzacio(InicialitzacioKMeans inicialitzacio) {
        this.inicialitzacio = inicialitzacio;
    }
}