package gestio.enquestes.domini.models.clustering.algoritmes;

import gestio.enquestes.domini.models.Enquesta;
import gestio.enquestes.domini.models.clustering.Centroide;
import gestio.enquestes.domini.models.clustering.Cluster;
import gestio.enquestes.domini.models.clustering.Clustering;
import gestio.enquestes.domini.models.clustering.distancies.DistanciaHeterogenia;

import java.util.ArrayList;
import java.util.List;

/**
 * Implementació de l'algoritme K-means iteratiu per clustering.
 * L'algoritme agrupa individus en k clusters mitjançant un procés iteratiu
 * que assigna cada individu al cluster amb el centroide més proper i recalcula
 * els centroides fins a la convergència.
 * 
 * @author Marcel Sanz Magnusson
 */
public class KMeans extends KMeansBase {

    private static final int MAX_ITERACIONS_DEFAULT = 100; /** Nombre màxim d'iteracions per defecte */
    private static final double TOLERANCIA_DEFAULT = 1e-4; /** Tolerància per defecte */

    private int maxIteracions; /** Nombre màxim d'iteracions */
    private double tolerancia; /** Tolerància */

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
    public Clustering executar(Enquesta enquesta, int k, DistanciaHeterogenia funcioDistancia) {
        validarParametres(enquesta, k, funcioDistancia);

        // Crear Clustering
        Clustering clustering = new Clustering(k, enquesta, funcioDistancia);

        int numIndividus = enquesta.getNumRespostes();

        // Inicialitzar índexs inicials (utilitzats per obtenir coordenades inicials dels centroides)
        List<Integer> indicesInicials = inicialitzacio.inicialitzarIndexInicials(enquesta, k, funcioDistancia);

        // Crear clusters inicials amb Centroides (els centroides inicials seran els vectors dels individus seleccionats)
        List<Cluster> clusters = crearClustersInicialsAmbCentroides(indicesInicials, clustering);

        // Iteració principal de K-means
        boolean haConvergit = false;
        int iteracio = 0;

        // Guardar centroides anteriors per comprovar convergència
        List<double[]> centroidesAnteriors = new ArrayList<>();
        for (Cluster cluster : clusters) {
            centroidesAnteriors.add(cluster.getRepresentant().getCoordenades());
        }

        while (!haConvergit && iteracio < maxIteracions) {
            // Buidar i reassignar individus als clusters
            buidarClusters(clusters);
            assignarIndividusAClusters(clusters, clustering, funcioDistancia, numIndividus);

            // Recalcular centroides com a mitjana dels membres de cada cluster
            List<double[]> nousCentroides = recalcularCentroides(clusters, clustering);

            // Comprovar convergència comparant centroides (amb tolerància)
            haConvergit = centroidesHanConvergit(centroidesAnteriors, nousCentroides, tolerancia);

            // Actualitzar centroides dels clusters
            for (int i = 0; i < k; i++) {
                Centroide nouCentroide = new Centroide(nousCentroides.get(i));
                clusters.get(i).setRepresentant(nouCentroide);
            }
            
            centroidesAnteriors = nousCentroides;
            iteracio++;
        }

        //Assignar clusters al resultat
        clustering.setClusters(clusters);

        return clustering;
    }



    /**
     * Recalcula els centroides de cada cluster com a mitjana aritmètica dels
     * vectors dels individus que pertanyen al cluster.
     * 
     * @param clusters Llista de clusters
     * @param clustering Objecte Clustering que conté les dades
     * @return Llista amb els nous centroides calculats
     */
    private List<double[]> recalcularCentroides(List<Cluster> clusters,
                                                 Clustering clustering) {
        List<double[]> nousCentroides = new ArrayList<>();

        for (Cluster cluster : clusters) {
            double[] nouCentroide = clustering.calcularCentroideCluster(cluster);
            nousCentroides.add(nouCentroide);
        }
        
        return nousCentroides;
    }
    
    /**
     * Comprova si els centroides han convergit comparant-los amb els anteriors.
     * 
     * @param centroidesAnteriors Centroides de la iteració anterior
     * @param nousCentroides Nous centroides calculats
     * @param tolerancia Tolerància per a la convergència
     * @return true si tots els centroides han canviat menys que la tolerància
     */
    private boolean centroidesHanConvergit(List<double[]> centroidesAnteriors,
                                           List<double[]> nousCentroides,
                                           double tolerancia) {
        if (centroidesAnteriors.size() != nousCentroides.size()) {
            return false;
        }
        
        for (int i = 0; i < centroidesAnteriors.size(); i++) {
            double[] anterior = centroidesAnteriors.get(i);
            double[] nou = nousCentroides.get(i);
            
            if (anterior.length != nou.length) {
                return false;
            }
            
            // Calcular la distància euclidiana entre centroides
            double sumaQuadrats = 0.0;
            for (int j = 0; j < anterior.length; j++) {
                double diferencia = anterior[j] - nou[j];
                sumaQuadrats += diferencia * diferencia;
            }
            double distancia = Math.sqrt(sumaQuadrats);
            
            // Si algun centroide ha canviat més que la tolerància, no ha convergit
            if (distancia > tolerancia) {
                return false;
            }
        }
        
        return true;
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