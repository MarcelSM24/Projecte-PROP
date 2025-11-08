
package gestio.enquestes.domini.models.clustering.algoritmes;

import gestio.enquestes.domini.models.EnquestesResoltes;
import gestio.enquestes.domini.models.RespostaAEnquesta;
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
    public Clustering executar(EnquestesResoltes enquestesResoltes, int k, IDistancia funcioDistancia) {
        validarParametres(enquestesResoltes, k, funcioDistancia);

        if (executarKMeansComplet) {
            // Utilitzar K-means amb inicialització K-means++
            KMeans kmeans = new KMeans(KMeans.InicialitzacioKMeans.KMEANS_PLUS_PLUS);
            return kmeans.executar(enquestesResoltes, k, funcioDistancia);
        } else {
            // Només inicialització K-means++ i una assignació
            return executarKMeansPlusPlusSuboptim(enquestesResoltes, k, funcioDistancia);
        }
    }

    /**
     * Executa K-means++ com a algoritme "subòptim" (només inicialització + assignació final).
     */
    private Clustering executarKMeansPlusPlusSuboptim(EnquestesResoltes enquestesResoltes,
                                                      int k,
                                                      IDistancia funcioDistancia) {
        // Crear l'objecte Clustering
        Clustering clustering = new Clustering(k, enquestesResoltes, funcioDistancia);

        // Inicialitzar centroides amb K-means++
        List<Centroide> centroides = inicialitzarKMeansPlusPlus(enquestesResoltes, k, funcioDistancia);

        // Crear clusters
        List<Cluster> clusters = new ArrayList<>();
        for (int i = 0; i < k; i++) {
            clusters.add(new Cluster(i, centroides.get(i)));
        }

        // Assignar cada individu al cluster més proper (una sola vegada)
        int numIndividus = enquestesResoltes.getNumIndividus();
        for (int i = 0; i < numIndividus; i++) {
            int clusterMesProper = trobarClusterMesProper(i, clusters, enquestesResoltes, funcioDistancia);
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
    private List<Centroide> inicialitzarKMeansPlusPlus(EnquestesResoltes enquestesResoltes,
                                                       int k,
                                                       IDistancia funcioDistancia) {
        List<Centroide> centroides = new ArrayList<>();
        int numIndividus = enquestesResoltes.getNumIndividus();

        // Pas 1: Escollir el primer centroide uniformement a l'atzar
        int primerIndex = random.nextInt(numIndividus);
        centroides.add(new Centroide(getVectorIndividu(enquestesResoltes, primerIndex)));

        // Pas 2-4: Escollir la resta de centroides
        for (int i = 1; i < k; i++) {
            double[] distanciesMinimes = new double[numIndividus];
            double sumaDistanciesQuadrat = 0.0;

            // Per cada punt, calcular la distància mínima als centroides existents
            for (int j = 0; j < numIndividus; j++) {
                double[] vector = getVectorIndividu(enquestesResoltes, j);
                double distanciaMinima = Double.MAX_VALUE;

                for (Centroide centroide : centroides) {
                    double dist = funcioDistancia.calcularDistancia(
                            vector,
                            centroide.getCoordenades(),
                            j,
                            -1  // El centroide no té índex d'individu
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

            centroides.add(new Centroide(getVectorIndividu(enquestesResoltes, indexEscollit)));
        }

        return centroides;
    }

    /**
     * Troba el cluster més proper a un individu.
     */
    private int trobarClusterMesProper(int indexIndividu,
                                       List<Cluster> clusters,
                                       EnquestesResoltes enquestesResoltes,
                                       IDistancia funcioDistancia) {
        int clusterMesProper = 0;
        double distanciaMinima = Double.MAX_VALUE;
        double[] vectorIndividu = getVectorIndividu(enquestesResoltes, indexIndividu);

        for (int i = 0; i < clusters.size(); i++) {
            double distancia = funcioDistancia.calcularDistancia(
                    vectorIndividu,
                    clusters.get(i).getCentroide().getCoordenades(),
                    indexIndividu,
                    -1  // El centroide no té índex d'individu
            );

            if (distancia < distanciaMinima) {
                distanciaMinima = distancia;
                clusterMesProper = i;
            }
        }

        return clusterMesProper;
    }

    /**
     * Mètode auxiliar per obtenir el vector d'un individu.
     */
    private double[] getVectorIndividu(EnquestesResoltes enquestesResoltes, int index) {
        RespostaAEnquesta respostaEnquesta = enquestesResoltes.getEnquestesResoltes().get(index);
        List<gestio.enquestes.domini.models.RespostaAPregunta> respostes = respostaEnquesta.getRespostesAPreguntes();

        double[] vector = new double[respostes.size()];
        for (int j = 0; j < respostes.size(); j++) {
            vector[j] = convertirRespostaADouble(respostes.get(j));
        }

        return vector;
    }

    /**
     * Converteix una resposta a pregunta a un valor double.
     */
    private double convertirRespostaADouble(gestio.enquestes.domini.models.RespostaAPregunta resposta) {
        if (resposta instanceof gestio.enquestes.domini.models.RSeleccioValor) {
            return ((gestio.enquestes.domini.models.RSeleccioValor) resposta).getValorEscollit();
        } else if (resposta instanceof gestio.enquestes.domini.models.RSeleccioUnica) {
            return ((gestio.enquestes.domini.models.RSeleccioUnica) resposta).getOpcioEscollida();
        } else if (resposta instanceof gestio.enquestes.domini.models.RSeleccioMultiple) {
            List<Integer> opcions = ((gestio.enquestes.domini.models.RSeleccioMultiple) resposta).getOpcionsEscollides();
            int bitmask = 0;
            for (int opcio : opcions) {
                bitmask |= (1 << opcio);
            }
            return bitmask;
        } else if (resposta instanceof gestio.enquestes.domini.models.RRespostaLliure) {
            String contingut = ((gestio.enquestes.domini.models.RRespostaLliure) resposta).getContingut();
            return contingut != null ? contingut.hashCode() : 0;
        }
        return 0.0;
    }

    /**
     * Valida els paràmetres d'entrada de l'algoritme.
     */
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