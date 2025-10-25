package gestio.enquestes.domini.models.clustering.algoritmes;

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
 * 1. Inicialització dels centroides (random o amb un altre mètode)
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
    
    /**
     * Constructor per defecte amb inicialització random.
     */
    public KMeans() {
        this(InicialitzacioKMeans.RANDOM, MAX_ITERACIONS_DEFAULT, TOLERANCIA_DEFAULT, new Random());
    }
    
    /**
     * Constructor amb seed per reproducibilitat.
     * 
     * @param seed Seed per al generador de nombres aleatoris
     */
    public KMeans(long seed) {
        this(InicialitzacioKMeans.RANDOM, MAX_ITERACIONS_DEFAULT, TOLERANCIA_DEFAULT, new Random(seed));
    }
    
    /**
     * Constructor amb tipus d'inicialització.
     * 
     * @param inicialitzacio Tipus d'inicialització a utilitzar
     */
    public KMeans(InicialitzacioKMeans inicialitzacio) {
        this(inicialitzacio, MAX_ITERACIONS_DEFAULT, TOLERANCIA_DEFAULT, new Random());
    }
    
    /**
     * Constructor complet.
     * 
     * @param inicialitzacio Tipus d'inicialització
     * @param maxIteracions Nombre màxim d'iteracions
     * @param tolerancia Tolerància per considerar convergència
     * @param random Generador de nombres aleatoris
     */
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
    public Clustering executar(double[][] dades, int k, IDistancia funcioDistancia) {
        validarParametres(dades, k, funcioDistancia);
        
        // Crear l'objecte Clustering
        Clustering clustering = new Clustering(k, dades, funcioDistancia);
        
        // Inicialitzar centroides
        List<Centroide> centroides = inicialitzarCentroides(dades, k, funcioDistancia);
        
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
            for (int i = 0; i < dades.length; i++) {
                int clusterMesProper = trobarClusterMesProper(dades[i], clusters, funcioDistancia);
                clusters.get(clusterMesProper).afegirIndividu(i);
            }
            
            // Pas 3: Recalcular centroides
            List<Centroide> nousCentroides = recalcularCentroides(clusters, dades);
            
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
    private List<Centroide> inicialitzarCentroides(double[][] dades, int k, IDistancia funcioDistancia) {
        if (inicialitzacio == InicialitzacioKMeans.KMEANS_PLUS_PLUS) {
            return inicialitzarKMeansPlusPlus(dades, k, funcioDistancia);
        } else {
            return inicialitzarRandom(dades, k);
        }
    }
    
    /**
     * Inicialització aleatòria: escull k individus a l'atzar com a centroides inicials.
     */
    private List<Centroide> inicialitzarRandom(double[][] dades, int k) {
        List<Centroide> centroides = new ArrayList<>();
        List<Integer> indexsEsollits = new ArrayList<>();
        
        while (centroides.size() < k) {
            int index = random.nextInt(dades.length);
            if (!indexsEsollits.contains(index)) {
                centroides.add(new Centroide(dades[index].clone()));
                indexsEsollits.add(index);
            }
        }
        
        return centroides;
    }
    
    /**
     * Inicialització K-means++: escull centroides de forma intel·ligent
     * per maximitzar la distància inicial entre ells.
     */
    private List<Centroide> inicialitzarKMeansPlusPlus(double[][] dades, int k, IDistancia funcioDistancia) {
        List<Centroide> centroides = new ArrayList<>();
        
        // Escollir el primer centroide a l'atzar
        int primerIndex = random.nextInt(dades.length);
        centroides.add(new Centroide(dades[primerIndex].clone()));
        
        // Escollir la resta de centroides
        for (int i = 1; i < k; i++) {
            double[] distanciesMinimes = new double[dades.length];
            double sumaDistancies = 0.0;
            
            // Calcular la distància mínima de cada punt als centroides existents
            for (int j = 0; j < dades.length; j++) {
                double distanciaMinima = Double.MAX_VALUE;
                for (Centroide centroide : centroides) {
                    double dist = funcioDistancia.calcularDistancia(dades[j], centroide.getCoordenades());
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
            
            for (int j = 0; j < dades.length; j++) {
                acumulat += distanciesMinimes[j];
                if (acumulat >= valorAleatori) {
                    indexEscollit = j;
                    break;
                }
            }
            
            centroides.add(new Centroide(dades[indexEscollit].clone()));
        }
        
        return centroides;
    }
    
    /**
     * Troba el cluster més proper a un vector donat.
     */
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
    
    /**
     * Recalcula els centroides de cada cluster com la mitjana dels seus punts.
     */
    private List<Centroide> recalcularCentroides(List<Cluster> clusters, double[][] dades) {
        List<Centroide> nousCentroides = new ArrayList<>();
        int dimensio = dades[0].length;
        
        for (Cluster cluster : clusters) {
            if (cluster.esBuit()) {
                // Si el cluster està buit, mantenir el centroide actual
                nousCentroides.add(cluster.getCentroide());
            } else {
                double[] sumatori = new double[dimensio];
                
                // Sumar tots els vectors del cluster
                for (int indexIndividu : cluster.getIndexsIndividus()) {
                    double[] vector = dades[indexIndividu];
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
    private boolean haConvergit(List<Centroide> centroidesAntics, List<Centroide> centroidesNous, 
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
     * Valida els paràmetres d'entrada de l'algoritme.
     */
    private void validarParametres(double[][] dades, int k, IDistancia funcioDistancia) {
        if (dades == null || dades.length == 0) {
            throw new IllegalArgumentException("Les dades no poden ser null o buides");
        }
        if (k <= 0) {
            throw new IllegalArgumentException("k ha de ser positiu");
        }
        if (k > dades.length) {
            throw new IllegalArgumentException(
                "k (" + k + ") no pot ser superior al nombre d'individus (" + dades.length + ")"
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
