
package gestio.enquestes.domini.models.clustering;

import gestio.enquestes.domini.models.clustering.distancies.IDistancia;
import gestio.enquestes.domini.models.clustering.distancies.TipusDistancia;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Representa el resultat d'un procés de clustering.
 * 
 * Conté:
 * - El conjunt de clusters obtinguts
 * - Les dades originals (vectors de respostes)
 * - La funció de distància utilitzada
 * - Mètriques d'avaluació (coeficient de silhouette, etc.)
 */
public class Clustering {
    
    private List<Cluster> clusters;
    private double[][] dadesOriginals;
    private IDistancia funcioDistancia;
    private int k; // Nombre de clusters
    private Double coeficientSilhouette;
    
    /**
     * Constructor que crea un clustering amb els paràmetres especificats.
     * 
     * @param k Nombre de clusters
     * @param dadesOriginals Matriu de dades (M x N) on M és el nombre d'individus i N el nombre de variables
     * @param funcioDistancia Funció de distància a utilitzar
     * @throws IllegalArgumentException si els paràmetres no són vàlids
     */
    public Clustering(int k, double[][] dadesOriginals, IDistancia funcioDistancia) {
        if (k <= 0) {
            throw new IllegalArgumentException("El nombre de clusters (k) ha de ser positiu");
        }
        if (dadesOriginals == null || dadesOriginals.length == 0) {
            throw new IllegalArgumentException("Les dades originals no poden ser null o buides");
        }
        if (k > dadesOriginals.length) {
            throw new IllegalArgumentException(
                "El nombre de clusters (k=" + k + ") no pot ser superior al nombre d'individus (" + 
                dadesOriginals.length + ")"
            );
        }
        if (funcioDistancia == null) {
            throw new IllegalArgumentException("La funció de distància no pot ser null");
        }
        
        this.k = k;
        this.dadesOriginals = copiarMatriu(dadesOriginals);
        this.funcioDistancia = funcioDistancia;
        this.clusters = new ArrayList<>();
        this.coeficientSilhouette = null;
    }
    
    /**
     * Retorna la llista de clusters.
     * 
     * @return Llista immutable de clusters
     */
    public List<Cluster> getClusters() {
        return Collections.unmodifiableList(clusters);
    }
    
    /**
     * Afegeix un cluster al clustering.
     * 
     * @param cluster Cluster a afegir
     * @throws IllegalArgumentException si el cluster és null
     */
    public void afegirCluster(Cluster cluster) {
        if (cluster == null) {
            throw new IllegalArgumentException("El cluster no pot ser null");
        }
        clusters.add(cluster);
    }
    
    /**
     * Estableix la llista completa de clusters.
     * 
     * @param clusters Llista de clusters
     * @throws IllegalArgumentException si la llista és null o no conté k clusters
     */
    public void setClusters(List<Cluster> clusters) {
        if (clusters == null) {
            throw new IllegalArgumentException("La llista de clusters no pot ser null");
        }
        if (clusters.size() != k) {
            throw new IllegalArgumentException(
                "La llista ha de contenir exactament " + k + " clusters"
            );
        }
        this.clusters = new ArrayList<>(clusters);
    }
    
    /**
     * Retorna el nombre de clusters (k).
     * 
     * @return Nombre de clusters
     */
    public int getK() {
        return k;
    }
    
    /**
     * Retorna les dades originals.
     * 
     * @return Matriu de dades (còpia)
     */
    public double[][] getDadesOriginals() {
        return copiarMatriu(dadesOriginals);
    }
    
    /**
     * Retorna el vector de respostes d'un individu específic.
     * 
     * @param index Índex de l'individu
     * @return Vector de respostes
     * @throws IndexOutOfBoundsException si l'índex és invàlid
     */
    public double[] getVectorIndividu(int index) {
        if (index < 0 || index >= dadesOriginals.length) {
            throw new IndexOutOfBoundsException(
                "Índex invàlid: " + index + ". Rang vàlid: [0, " + (dadesOriginals.length - 1) + "]"
            );
        }
        return dadesOriginals[index].clone();
    }
    
    /**
     * Retorna el nombre total d'individus.
     * 
     * @return Nombre d'individus
     */
    public int getNumIndividus() {
        return dadesOriginals.length;
    }
    
    /**
     * Retorna la funció de distància utilitzada.
     * 
     * @return Funció de distància
     */
    public IDistancia getFuncioDistancia() {
        return funcioDistancia;
    }
    
    /**
     * Retorna el tipus de distància utilitzada.
     * 
     * @return Tipus de distància
     */
    public TipusDistancia getTipusDistancia() {
        return funcioDistancia.getTipus();
    }
    
    /**
     * Retorna el coeficient de silhouette del clustering.
     * 
     * @return Coeficient de silhouette, o null si no s'ha calculat
     */
    public Double getCoeficientSilhouette() {
        return coeficientSilhouette;
    }
    
    /**
     * Estableix el coeficient de silhouette del clustering.
     * 
     * @param coeficient Coeficient de silhouette (ha d'estar entre -1 i 1)
     * @throws IllegalArgumentException si el coeficient està fora del rang [-1, 1]
     */
    public void setCoeficientSilhouette(double coeficient) {
        if (coeficient < -1.0 || coeficient > 1.0) {
            throw new IllegalArgumentException(
                "El coeficient de silhouette ha d'estar entre -1 i 1. Valor: " + coeficient
            );
        }
        this.coeficientSilhouette = coeficient;
    }
    
    /**
     * Troba el cluster al qual pertany un individu.
     * 
     * @param indexIndividu Índex de l'individu
     * @return Cluster al qual pertany, o null si no pertany a cap cluster
     */
    public Cluster getClusterDeIndividu(int indexIndividu) {
        for (Cluster cluster : clusters) {
            if (cluster.conteIndividu(indexIndividu)) {
                return cluster;
            }
        }
        return null;
    }
    
    /**
     * Crea una còpia profunda d'una matriu.
     * 
     * @param matriu Matriu a copiar
     * @return Còpia de la matriu
     */
    private double[][] copiarMatriu(double[][] matriu) {
        double[][] copia = new double[matriu.length][];
        for (int i = 0; i < matriu.length; i++) {
            copia[i] = matriu[i].clone();
        }
        return copia;
    }
    
    @Override
    public String toString() {
        return "Clustering{" +
               "k=" + k +
               ", numIndividus=" + dadesOriginals.length +
               ", tipusDistancia=" + getTipusDistancia() +
               ", coeficientSilhouette=" + coeficientSilhouette +
               ", clusters=" + clusters.size() +
               "}";
    }
}
