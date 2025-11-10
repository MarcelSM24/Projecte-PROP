package gestio.enquestes.domini.models.clustering.algoritmes;

import gestio.enquestes.domini.models.Enquesta;
import gestio.enquestes.domini.models.clustering.Centroide;
import gestio.enquestes.domini.models.clustering.Cluster;
import gestio.enquestes.domini.models.clustering.Clustering;
import gestio.enquestes.domini.models.clustering.distancies.IDistancia;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Implementació de l'algoritme K-means per clustering.
 *
 * En aquesta implementació utilitzem una variant basada en medoids (K-medoids),
 * de manera que l'algoritme és totalment agnòstic del tipus de dades i només
 * requereix una funció de distància.
 */
public class KMeans implements IAlgorismeClustering {

    private static final int MAX_ITERACIONS_DEFAULT = 100;
    private static final double TOLERANCIA_DEFAULT = 1e-4;

    private int maxIteracions;
    private double tolerancia;
    private Random random;
    private InicialitzacioKMeans inicialitzacio;

    /**
     * Enum per especificar el tipus d'inicialització dels centroides.
     */
    public enum InicialitzacioKMeans {
        RANDOM,      // Inicialització aleatòria
        KMEANS_PLUS_PLUS  // Inicialització amb K-means++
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
    public Clustering executar(Enquesta enquesta, int k, IDistancia funcioDistancia) {
        validarParametres(enquesta, k, funcioDistancia);

        // Crear l'objecte Clustering
        Clustering clustering = new Clustering(k, enquesta, funcioDistancia);

        int numIndividus = enquesta.getNumRespostes();

        // Inicialitzar medoids (índexs d'individus)
        List<Integer> medoids = inicialitzarMedoids(enquesta, k, funcioDistancia);

        // Crear clusters inicials
        List<Cluster> clusters = new ArrayList<>();
        for (int i = 0; i < k; i++) {
            // Definim un centroide "place-holder" (vector buit amb dimensió correcta) per compatibilitat
            double[] placeholder = clustering.getVectorIndividu(medoids.get(i));
            Cluster c = new Cluster(i, new Centroide(placeholder));
            c.setRepresentantIndex(medoids.get(i));
            clusters.add(c);
        }

        // Iteració principal de K-means
        boolean haConvergit = false;
        int iteracio = 0;

        while (!haConvergit && iteracio < maxIteracions) {
            // Pas 1: Buidar clusters
            for (Cluster cluster : clusters) {
                cluster.buidar();
            }

            // Pas 2: Assignar cada individu al cluster del medoid més proper
            for (int i = 0; i < numIndividus; i++) {
                int clusterMesProper = trobarClusterMesProper(i, clusters, clustering, funcioDistancia);
                clusters.get(clusterMesProper).afegirIndividu(i);
            }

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

    private List<Integer> inicialitzarMedoids(Enquesta enquesta,
                                              int k,
                                              IDistancia funcioDistancia) {
        if (inicialitzacio == InicialitzacioKMeans.KMEANS_PLUS_PLUS) {
            return inicialitzarKMeansPlusPlus(enquesta, k, funcioDistancia);
        } else {
            return inicialitzarRandom(enquesta, k);
        }
    }

    private List<Integer> inicialitzarRandom(Enquesta enquesta, int k) {
        List<Integer> medoids = new ArrayList<>();
        List<Integer> indexsEscollits = new ArrayList<>();
        int numIndividus = enquesta.getNumRespostes();

        while (medoids.size() < k) {
            int index = random.nextInt(numIndividus);
            if (!indexsEscollits.contains(index)) {
                medoids.add(index);
                indexsEscollits.add(index);
            }
        }

        return medoids;
    }

    private List<Integer> inicialitzarKMeansPlusPlus(Enquesta enquesta,
                                                     int k,
                                                     IDistancia funcioDistancia) {
        List<Integer> medoids = new ArrayList<>();
        int numIndividus = enquesta.getNumRespostes();
        // vector placeholder per crides de distància
        int dimensio = enquesta.getPreguntes().size();
        double[] placeholder = new double[dimensio];

        // Escollir el primer centroide a l'atzar
        int primerIndex = random.nextInt(numIndividus);
        medoids.add(primerIndex);

        // Escollir la resta de centroides
        for (int i = 1; i < k; i++) {
            double[] distanciesMinimes = new double[numIndividus];
            double sumaDistancies = 0.0;

            // Calcular la distància mínima de cada punt als centroides existents
            for (int j = 0; j < numIndividus; j++) {
                double distanciaMinima = Double.MAX_VALUE;

                for (Integer medoid : medoids) {
                    double dist = funcioDistancia.calcularDistancia(
                            placeholder,
                            placeholder,
                            j,
                            medoid
                    );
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

            medoids.add(indexEscollit);
        }

        return medoids;
    }

    private int trobarClusterMesProper(int indexIndividu,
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

    /**
     * Valida els paràmetres d'entrada de l'algoritme.
     */
    private void validarParametres(Enquesta enquesta, int k, IDistancia funcioDistancia) {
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