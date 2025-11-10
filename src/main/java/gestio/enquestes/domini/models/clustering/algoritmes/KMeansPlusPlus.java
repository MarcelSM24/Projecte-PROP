
package gestio.enquestes.domini.models.clustering.algoritmes;

import gestio.enquestes.domini.models.Enquesta;
import gestio.enquestes.domini.models.clustering.*;
import gestio.enquestes.domini.models.clustering.distancies.IDistancia;

import java.util.*;

/**
 * Implementació de l'algoritme K-means++ per clustering.
 *
 * K-means++ és una millora de K-means que utilitza una inicialització intel·ligent
 * dels centroides per obtenir millors resultats. Es pot utilitzar com:
 * 1. Algoritme de clustering complet (amb una sola passada d'assignació)
 * 2. Mètode d'inicialització per K-means estàndard
 */
public class KMeansPlusPlus implements IAlgorismeClustering {

    private Random random;
    private boolean executarKMeansComplet;

    public KMeansPlusPlus() {
        this(new Random(), false);
    }

    public KMeansPlusPlus(long seed) {
        this(new Random(seed), false);
    }

    public KMeansPlusPlus(boolean executarKMeansComplet) {
        this(new Random(), executarKMeansComplet);
    }

    public KMeansPlusPlus(Random random, boolean executarKMeansComplet) {
        this.random = random;
        this.executarKMeansComplet = executarKMeansComplet;
    }

    @Override
    public Clustering executar(Enquesta enquesta, int k, IDistancia funcioDistancia) {
        validarParametres(enquesta, k, funcioDistancia);

        if (executarKMeansComplet) {
            // Utilitzar K-means amb inicialització K-means++
            KMeans kmeans = new KMeans(KMeans.InicialitzacioKMeans.KMEANS_PLUS_PLUS);
            return kmeans.executar(enquesta, k, funcioDistancia);
        } else {
            // Només inicialització K-means++ i una assignació
            return executarKMeansPlusPlusSuboptim(enquesta, k, funcioDistancia);
        }
    }

    /**
     * Executa K-means++ com a algoritme "subòptim" (només inicialització + assignació final).
     */
    private Clustering executarKMeansPlusPlusSuboptim(Enquesta enquesta,
                                                      int k,
                                                      IDistancia funcioDistancia) {
        // Crear l'objecte Clustering
        Clustering clustering = new Clustering(k, enquesta, funcioDistancia);

        // Inicialitzar centroides amb K-means++
        List<Integer> medoids = inicialitzarKMeansPlusPlus(enquesta, k, funcioDistancia);

        // Crear clusters
        List<Cluster> clusters = new ArrayList<>();
        for (int i = 0; i < k; i++) {
            double[] placeholder = clustering.getVectorIndividu(medoids.get(i));
            Cluster c = new Cluster(i, new Centroide(placeholder));
            c.setRepresentantIndex(medoids.get(i));
            clusters.add(c);
        }

        // Assignar cada individu al cluster més proper (una sola vegada)
        int numIndividus = enquesta.getNumRespostes();
        for (int i = 0; i < numIndividus; i++) {
            int clusterMesProper = trobarClusterMesProper(i, clusters, clustering, funcioDistancia);
            clusters.get(clusterMesProper).afegirIndividu(i);
        }

        // Assignar clusters al resultat
        clustering.setClusters(clusters);

        return clustering;
    }

    /**
     * Inicialització K-means++: escull centroides de forma intel·ligent
     * per maximitzar la distància inicial entre ells.
     */
    private List<Integer> inicialitzarKMeansPlusPlus(Enquesta enquesta,
                                                       int k,
                                                       IDistancia funcioDistancia) {
        List<Integer> medoids = new ArrayList<>();
        int numIndividus = enquesta.getNumRespostes();
        int dimensio = enquesta.getPreguntes().size();
        double[] placeholder = new double[dimensio];

        // Pas 1: Escollir el primer centroide uniformement a l'atzar
        int primerIndex = random.nextInt(numIndividus);
        medoids.add(primerIndex);

        // Pas 2-4: Escollir la resta de centroides
        for (int i = 1; i < k; i++) {
            double[] distanciesMinimes = new double[numIndividus];
            double sumaDistanciesQuadrat = 0.0;

            // Per cada punt, calcular la distància mínima als centroides existents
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

                // Elevar al quadrat per donar més pes als punts llunyans
                distanciesMinimes[j] = distanciaMinima * distanciaMinima;
                sumaDistanciesQuadrat += distanciesMinimes[j];
            }

            // Escollir el següent centroide amb probabilitat proporcional a D(x)²
            double valorAleatori = random.nextDouble() * sumaDistanciesQuadrat;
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

    /**
     * Troba el cluster més proper a un individu.
     */
    private int trobarClusterMesProper(int indexIndividu,
                                       List<Cluster> clusters,
                                       Clustering clustering,
                                       IDistancia funcioDistancia) {
        int clusterMesProper = 0;
        double distanciaMinima = Double.MAX_VALUE;
        double[] placeholder = clustering.getVectorIndividu(indexIndividu);

        for (int i = 0; i < clusters.size(); i++) {
            double distancia = funcioDistancia.calcularDistancia(
                    placeholder,
                    placeholder,
                    indexIndividu,
                    clusters.get(i).getRepresentantIndex()
            );

            if (distancia < distanciaMinima) {
                distanciaMinima = distancia;
                clusterMesProper = i;
            }
        }

        return clusterMesProper;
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
        return executarKMeansComplet ? "K-Means++ (complet)" : "K-Means++ (subòptim)";
    }

    // Getters i setters

    public boolean isExecutarKMeansComplet() {
        return executarKMeansComplet;
    }

    public void setExecutarKMeansComplet(boolean executarKMeansComplet) {
        this.executarKMeansComplet = executarKMeansComplet;
    }
}