package gestio.enquestes.domini.models.clustering.algoritmes;

import gestio.enquestes.domini.models.clustering.Centroide;
import gestio.enquestes.domini.models.clustering.Cluster;
import gestio.enquestes.domini.models.clustering.Clustering;
import gestio.enquestes.domini.models.clustering.distancies.IDistancia;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Implementació de l'algoritme K-means++ per clustering.
 * 
 * K-means++ és una millora de K-means que utilitza una inicialització intel·ligent
 * dels centroides per obtenir millors resultats. Es pot utilitzar com:
 * 1. Algoritme de clustering complet (amb una sola passada d'assignació)
 * 2. Mètode d'inicialització per K-means estàndard
 * 
 * Aquesta classe implementa K-means++ com a algoritme "subòptim" independent,
 * però també pot ser utilitzat indirectament a través de KMeans amb
 * InicialitzacioKMeans.KMEANS_PLUS_PLUS.
 */
public class KMeansPlusPlus implements IAlgorismeClustering {
    
    private Random random;
    private boolean executarKMeansComplet;
    
    /**
     * Constructor per defecte.
     * Per defecte, només fa la inicialització K-means++ i una assignació final.
     */
    public KMeansPlusPlus() {
        this(new Random(), false);
    }
    
    /**
     * Constructor amb seed per reproducibilitat.
     * 
     * @param seed Seed per al generador de nombres aleatoris
     */
    public KMeansPlusPlus(long seed) {
        this(new Random(seed), false);
    }
    
    /**
     * Constructor que permet especificar si s'executa K-means complet després de la inicialització.
     * 
     * @param executarKMeansComplet Si true, executa K-means complet; si false, només inicialització + assignació
     */
    public KMeansPlusPlus(boolean executarKMeansComplet) {
        this(new Random(), executarKMeansComplet);
    }
    
    /**
     * Constructor complet.
     * 
     * @param random Generador de nombres aleatoris
     * @param executarKMeansComplet Si s'ha d'executar K-means complet després de la inicialització
     */
    public KMeansPlusPlus(Random random, boolean executarKMeansComplet) {
        this.random = random;
        this.executarKMeansComplet = executarKMeansComplet;
    }
    
    @Override
    public Clustering executar(double[][] dades, int k, IDistancia funcioDistancia) {
        validarParametres(dades, k, funcioDistancia);
        
        if (executarKMeansComplet) {
            // Utilitzar K-means amb inicialització K-means++
            KMeans kmeans = new KMeans(KMeans.InicialitzacioKMeans.KMEANS_PLUS_PLUS);
            return kmeans.executar(dades, k, funcioDistancia);
        } else {
            // Només inicialització K-means++ i una assignació
            return executarKMeansPlusPlusSuboptim(dades, k, funcioDistancia);
        }
    }
    
    /**
     * Executa K-means++ com a algoritme "subòptim" (només inicialització + assignació final).
     */
    private Clustering executarKMeansPlusPlusSuboptim(double[][] dades, int k, IDistancia funcioDistancia) {
        // Crear l'objecte Clustering
        Clustering clustering = new Clustering(k, dades, funcioDistancia);
        
        // Inicialitzar centroides amb K-means++
        List<Centroide> centroides = inicialitzarKMeansPlusPlus(dades, k, funcioDistancia);
        
        // Crear clusters
        List<Cluster> clusters = new ArrayList<>();
        for (int i = 0; i < k; i++) {
            clusters.add(new Cluster(i, centroides.get(i)));
        }
        
        // Assignar cada individu al cluster més proper (una sola vegada)
        for (int i = 0; i < dades.length; i++) {
            int clusterMesProper = trobarClusterMesProper(dades[i], clusters, funcioDistancia);
            clusters.get(clusterMesProper).afegirIndividu(i);
        }
        
        // Assignar clusters al resultat
        clustering.setClusters(clusters);
        
        return clustering;
    }
    
    /**
     * Inicialització K-means++: escull centroides de forma intel·ligent
     * per maximitzar la distància inicial entre ells.
     * 
     * Algoritme:
     * 1. Escollir el primer centroide uniformement a l'atzar
     * 2. Per cada punt x, calcular D(x) = distància al centroide més proper
     * 3. Escollir el següent centroide amb probabilitat proporcional a D(x)²
     * 4. Repetir fins tenir k centroides
     */
    private List<Centroide> inicialitzarKMeansPlusPlus(double[][] dades, int k, IDistancia funcioDistancia) {
        List<Centroide> centroides = new ArrayList<>();
        
        // Pas 1: Escollir el primer centroide uniformement a l'atzar
        int primerIndex = random.nextInt(dades.length);
        centroides.add(new Centroide(dades[primerIndex].clone()));
        
        // Pas 2-4: Escollir la resta de centroides
        for (int i = 1; i < k; i++) {
            double[] distanciesMinimes = new double[dades.length];
            double sumaDistanciesQuadrat = 0.0;
            
            // Per cada punt, calcular la distància mínima als centroides existents
            for (int j = 0; j < dades.length; j++) {
                double distanciaMinima = Double.MAX_VALUE;
                
                for (Centroide centroide : centroides) {
                    double dist = funcioDistancia.calcularDistancia(
                        dades[j], 
                        centroide.getCoordenades()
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
