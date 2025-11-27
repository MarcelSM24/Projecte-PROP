package gestio.enquestes.domini.models.clustering.algoritmes;

import gestio.enquestes.domini.models.Enquesta;
import gestio.enquestes.domini.models.clustering.Centroide;
import gestio.enquestes.domini.models.clustering.Cluster;
import gestio.enquestes.domini.models.clustering.Clustering;
import gestio.enquestes.domini.models.clustering.distancies.DistanciaHeterogenia;
import gestio.enquestes.domini.models.RespostaAPregunta;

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

    private static final int MAX_ITERACIONS_DEFAULT = 100;
    /** Nombre màxim d'iteracions per defecte */
    private static final double TOLERANCIA_DEFAULT = 1e-4;
    /** Tolerància per defecte */

    private int maxIteracions;
    /** Nombre màxim d'iteracions */
    private double tolerancia;

    /** Tolerància */

    /**
     * Constructor amb una estratègia d'inicialització personalitzada.
     *
     * @param inicialitzacio Estratègia d'inicialització
     */
    public KMeans(IInicialitzacio inicialitzacio) {
        this(inicialitzacio, MAX_ITERACIONS_DEFAULT, TOLERANCIA_DEFAULT);
    }

    /**
     * Constructor complet amb tots els paràmetres.
     *
     * @param inicialitzacio Estratègia d'inicialització
     * @param maxIteracions  Nombre màxim d'iteracions
     * @param tolerancia     Tolerància per a la convergència
     */
    public KMeans(IInicialitzacio inicialitzacio, int maxIteracions, double tolerancia) {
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

        // Inicialitzar índexs inicials (utilitzats per obtenir coordenades inicials
        // dels centroides)
        List<Integer> indicesInicials = inicialitzacio.inicialitzarIndexInicials(enquesta, k, funcioDistancia);

        // Crear clusters inicials amb Centroides (els centroides inicials seran els
        // vectors dels individus seleccionats)
        // Crear clusters inicials amb Centroides (els centroides inicials seran els
        // vectors dels individus seleccionats)
        List<Cluster> clusters = crearClustersInicials(indicesInicials, clustering);

        // Iteració principal de K-means
        boolean haConvergit = false;
        int iteracio = 0;

        // Guardar centroides anteriors per comprovar convergència (ara són llistes de
        // valors)
        List<List<RespostaAPregunta>> centroidesAnteriors = new ArrayList<>();
        for (Cluster cluster : clusters) {
            centroidesAnteriors.add(cluster.getRepresentant().getValors());
        }

        while (!haConvergit && iteracio < maxIteracions) {
            // Buidar i reassignar individus als clusters
            buidarClusters(clusters);
            assignarIndividusAClusters(clusters, clustering, funcioDistancia, numIndividus);

            // Recalcular centroides com a mitjana/moda dels membres de cada cluster
            List<List<RespostaAPregunta>> nousCentroides = recalcularCentroidesHeterogenis(clusters, clustering);

            // Comprovar convergència comparant centroides (amb tolerància o igualtat)
            haConvergit = centroidesHeterogenisHanConvergit(centroidesAnteriors, nousCentroides, tolerancia,
                    funcioDistancia);

            // Actualitzar centroides dels clusters
            for (int i = 0; i < k; i++) {
                Centroide nouCentroide = new Centroide(nousCentroides.get(i));
                clusters.get(i).setRepresentant(nouCentroide);
            }

            centroidesAnteriors = nousCentroides;
            iteracio++;
        }

        // Assignar clusters al resultat
        clustering.setClusters(clusters);

        return clustering;
    }

    /**
     * Crea els clusters inicials utilitzant Centroides en lloc de Medoids.
     * Això és útil per K-means on el representant és sempre un centroide calculat.
     *
     * @param indexsInicials Llista d'índexs inicials (utilitzats només per obtenir
     *                       les
     *                       coordenades inicials)
     * @param clustering     Objecte Clustering que conté les dades
     * @return Llista de clusters inicials amb Centroides
     */
    @Override
    protected List<Cluster> crearClustersInicials(List<Integer> indexsInicials, Clustering clustering) {
        List<Cluster> clusters = new ArrayList<>();
        for (int i = 0; i < indexsInicials.size(); i++) {
            int indexIndividu = indexsInicials.get(i);
            // Obtenim les respostes directament
            List<RespostaAPregunta> respostes = clustering.getEnquesta().getRespostes()
                    .get(indexIndividu).getRespostes();

            Centroide centroide = new Centroide(respostes);
            Cluster c = new Cluster(i, centroide);
            clusters.add(c);
        }
        return clusters;
    }

    /**
     * Recalcula els centroides de cada cluster de manera heterogènia.
     * 
     * @param clusters   Llista de clusters
     * @param clustering Objecte Clustering que conté les dades
     * @return Llista amb els nous centroides calculats (llistes de respostes)
     */
    private List<List<RespostaAPregunta>> recalcularCentroidesHeterogenis(List<Cluster> clusters,
            Clustering clustering) {
        List<List<RespostaAPregunta>> nousCentroides = new ArrayList<>();

        for (Cluster cluster : clusters) {
            List<RespostaAPregunta> nouCentroide = clustering.calcularCentroideHeterogeni(cluster);
            nousCentroides.add(nouCentroide);
        }

        return nousCentroides;
    }

    /**
     * Comprova si els centroides heterogenis han convergit.
     * 
     * @param centroidesAnteriors Centroides de la iteració anterior
     * @param nousCentroides      Nous centroides calculats
     * @param tolerancia          Tolerància (encara que per a moda sol ser 0, per a
     *                            numèrics pot ser >0)
     * @param funcioDistancia     Per calcular distàncies entre respostes si cal
     * @return true si han convergit
     */
    private boolean centroidesHeterogenisHanConvergit(List<List<RespostaAPregunta>> centroidesAnteriors,
            List<List<RespostaAPregunta>> nousCentroides,
            double tolerancia,
            DistanciaHeterogenia funcioDistancia) {
        if (centroidesAnteriors.size() != nousCentroides.size()) {
            return false;
        }

        for (int i = 0; i < centroidesAnteriors.size(); i++) {
            List<RespostaAPregunta> anterior = centroidesAnteriors.get(i);
            List<RespostaAPregunta> nou = nousCentroides.get(i);

            double distancia = funcioDistancia.calcularDistanciaEntreCentroides(anterior, nou);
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