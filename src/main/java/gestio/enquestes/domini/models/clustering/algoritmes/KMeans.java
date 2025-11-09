package gestio.enquestes.domini.models.clustering.algoritmes;

import gestio.enquestes.domini.models.RespostaAEnquesta;
import gestio.enquestes.domini.models.RespostaAEnquesta;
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
 * L'algoritme segueix aquests passos:
 * 1. Inicialització dels centroides (random o amb K-means++)
 * 2. Assignació de cada individu al cluster més proper
 * 3. Recàlcul dels centroides com la mitjana dels punts del cluster
 * 4. Repetició dels passos 2-3 fins a convergència o màxim d'iteracions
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
    public Clustering executar(RespostaAEnquesta RespostaAEnquesta, int k, IDistancia funcioDistancia) {
        validarParametres(RespostaAEnquesta, k, funcioDistancia);

        // Crear l'objecte Clustering
        Clustering clustering = new Clustering(k, RespostaAEnquesta, funcioDistancia);

        int numIndividus = RespostaAEnquesta.getNumIndividus();

        // Inicialitzar centroides
        List<Centroide> centroides = inicialitzarCentroides(RespostaAEnquesta, k, funcioDistancia);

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
            for (int i = 0; i < numIndividus; i++) {
                int clusterMesProper = trobarClusterMesProper(i, clusters, RespostaAEnquesta, funcioDistancia);
                clusters.get(clusterMesProper).afegirIndividu(i);
            }

            // Pas 3: Recalcular centroides
            List<Centroide> nousCentroides = recalcularCentroides(clusters, RespostaAEnquesta);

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

    /**
     * Inicialitza els centroides segons el mètode especificat.
     */
    private List<Centroide> inicialitzarCentroides(RespostaAEnquesta RespostaAEnquesta,
                                                   int k,
                                                   IDistancia funcioDistancia) {
        if (inicialitzacio == InicialitzacioKMeans.KMEANS_PLUS_PLUS) {
            return inicialitzarKMeansPlusPlus(RespostaAEnquesta, k, funcioDistancia);
        } else {
            return inicialitzarRandom(RespostaAEnquesta, k);
        }
    }

    /**
     * Inicialització aleatòria: escull k individus a l'atzar com a centroides inicials.
     */
    private List<Centroide> inicialitzarRandom(RespostaAEnquesta RespostaAEnquesta, int k) {
        List<Centroide> centroides = new ArrayList<>();
        List<Integer> indexsEscollits = new ArrayList<>();
        int numIndividus = RespostaAEnquesta.getNumIndividus();

        while (centroides.size() < k) {
            int index = random.nextInt(numIndividus);
            if (!indexsEscollits.contains(index)) {
                double[] vector = getVectorIndividu(RespostaAEnquesta, index);
                centroides.add(new Centroide(vector));
                indexsEscollits.add(index);
            }
        }

        return centroides;
    }

    /**
     * Inicialització K-means++: escull centroides de forma intel·ligent
     * per maximitzar la distància inicial entre ells.
     */
    private List<Centroide> inicialitzarKMeansPlusPlus(RespostaAEnquesta RespostaAEnquesta,
                                                       int k,
                                                       IDistancia funcioDistancia) {
        List<Centroide> centroides = new ArrayList<>();
        int numIndividus = RespostaAEnquesta.getNumIndividus();

        // Escollir el primer centroide a l'atzar
        int primerIndex = random.nextInt(numIndividus);
        centroides.add(new Centroide(getVectorIndividu(RespostaAEnquesta, primerIndex)));

        // Escollir la resta de centroides
        for (int i = 1; i < k; i++) {
            double[] distanciesMinimes = new double[numIndividus];
            double sumaDistancies = 0.0;

            // Calcular la distància mínima de cada punt als centroides existents
            for (int j = 0; j < numIndividus; j++) {
                double distanciaMinima = Double.MAX_VALUE;
                double[] vectorJ = getVectorIndividu(RespostaAEnquesta, j);

                for (Centroide centroide : centroides) {
                    double dist = funcioDistancia.calcularDistancia(
                            vectorJ,
                            centroide.getCoordenades(),
                            j,
                            -1  // El centroide no té índex d'individu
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

            centroides.add(new Centroide(getVectorIndividu(RespostaAEnquesta, indexEscollit)));
        }

        return centroides;
    }

    /**
     * Troba el cluster més proper a un individu.
     */
    private int trobarClusterMesProper(int indexIndividu,
                                       List<Cluster> clusters,
                                       RespostaAEnquesta RespostaAEnquesta,
                                       IDistancia funcioDistancia) {
        int clusterMesProper = 0;
        double distanciaMinima = Double.MAX_VALUE;
        double[] vectorIndividu = getVectorIndividu(RespostaAEnquesta, indexIndividu);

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
     * Recalcula els centroides de cada cluster com la mitjana dels seus punts.
     */
    private List<Centroide> recalcularCentroides(List<Cluster> clusters,
                                                 RespostaAEnquesta RespostaAEnquesta) {
        List<Centroide> nousCentroides = new ArrayList<>();
        int dimensio = getVectorIndividu(RespostaAEnquesta, 0).length;

        for (Cluster cluster : clusters) {
            if (cluster.esBuit()) {
                // Si el cluster està buit, mantenir el centroide actual
                nousCentroides.add(cluster.getCentroide());
            } else {
                double[] sumatori = new double[dimensio];

                // Sumar tots els vectors del cluster
                for (int indexIndividu : cluster.getIndexsIndividus()) {
                    double[] vector = getVectorIndividu(RespostaAEnquesta, indexIndividu);
                    for (int j = 0; j < dimensio; j++) {
                        sumatori[j] += vector[j];
                    }
                }

                // Calcular la mitjana
                int mida = cluster.getMida();
                for (int j = 0; j < dimensio; j++) {
                    sumatori[j] /= mida;
                }

                nousCentroides.add(new Centroide(sumatori));
            }
        }

        return nousCentroides;
    }

    /**
     * Comprova si l'algoritme ha convergit comparant els centroides antics i nous.
     */
    private boolean haConvergit(List<Centroide> centroidesAntics,
                                List<Centroide> centroidesNous,
                                IDistancia funcioDistancia) {
        for (int i = 0; i < centroidesAntics.size(); i++) {
            double distancia = funcioDistancia.calcularDistancia(
                    centroidesAntics.get(i).getCoordenades(),
                    centroidesNous.get(i).getCoordenades(),
                    -1,  // Els centroides no tenen índex d'individu
                    -1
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
    private double[] getVectorIndividu(RespostaAEnquesta RespostaAEnquesta, int index) {
        RespostaAEnquesta respostaEnquesta = RespostaAEnquesta.getRespostaAEnquesta().get(index);
        List<gestio.enquestes.domini.models.RespostaAPregunta> respostes = respostaEnquesta.getRespostesAPreguntes();

        double[] vector = new double[respostes.size()];
        for (int j = 0; j < respostes.size(); j++) {
            // Aquí has de tenir un mètode per convertir RespostaAPregunta a double
            // Per ara deixo un placeholder
            vector[j] = convertirRespostaADouble(respostes.get(j));
        }

        return vector;
    }

    /**
     * Converteix una resposta a pregunta a un valor double.
     * Aquest mètode s'ha d'implementar segons com es vulguin codificar les respostes.
     */
    private double convertirRespostaADouble(gestio.enquestes.domini.models.RespostaAPregunta resposta) {
        // TODO: Implementar conversió segons el tipus de resposta
        if (resposta instanceof gestio.enquestes.domini.models.RSeleccioValor) {
            return ((gestio.enquestes.domini.models.RSeleccioValor) resposta).getValorEscollit();
        } else if (resposta instanceof gestio.enquestes.domini.models.RSeleccioUnica) {
            return ((gestio.enquestes.domini.models.RSeleccioUnica) resposta).getOpcioEscollida();
        } else if (resposta instanceof gestio.enquestes.domini.models.RSeleccioMultiple) {
            // Per conjunts, codificar com a bitmask o similar
            List<Integer> opcions = ((gestio.enquestes.domini.models.RSeleccioMultiple) resposta).getOpcionsEscollides();
            int bitmask = 0;
            for (int opcio : opcions) {
                bitmask |= (1 << opcio);
            }
            return bitmask;
        } else if (resposta instanceof gestio.enquestes.domini.models.RRespostaLliure) {
            // Per strings, utilitzar hashCode o similar
            String contingut = ((gestio.enquestes.domini.models.RRespostaLliure) resposta).getContingut();
            return contingut != null ? contingut.hashCode() : 0;
        }
        return 0.0;
    }

    /**
     * Valida els paràmetres d'entrada de l'algoritme.
     */
    private void validarParametres(RespostaAEnquesta RespostaAEnquesta, int k, IDistancia funcioDistancia) {
        if (RespostaAEnquesta == null) {
            throw new IllegalArgumentException("Les dades no poden ser null");
        }
        int numIndividus = RespostaAEnquesta.getNumIndividus();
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