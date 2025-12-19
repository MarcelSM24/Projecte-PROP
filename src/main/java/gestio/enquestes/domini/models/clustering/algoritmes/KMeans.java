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
 * Implementació de l'algoritme K-Means iteratiu.
 * 
 * L'algoritme divideix N individus en K clústers de manera que la suma de
 * quadrats
 * dins de cada clúster sigui mínima. Utilitza Centroides (mitjanes/modes) com a
 * representants.
 * El procés itera assignant individus al centroide més proper i recalculant els
 * centroides
 * fins a convergir o assolir un límit d'iteracions.
 * 
 * @author Marcel Sanz Magnusson
 */
public class KMeans extends KMeansBase {
    /** Nombre màxim d'iteracions per defecte */
    private static final int MAX_ITERACIONS_DEFAULT = 100;

    /** Tolerància per defecte */
    private static final double TOLERANCIA_DEFAULT = 1e-4;

    /** Nombre màxim d'iteracions permeses. */
    private int maxIteracions;

    /** Tolerància per determinar la convergència de l'algoritme. */
    private double tolerancia;

    /**
     * Constructor amb estratègia d'inicialització.
     * Utilitza valors per defecte per a iteracions i tolerància.
     *
     * @param inicialitzacio Estratègia d'inicialització.
     */
    public KMeans(IInicialitzacio inicialitzacio) {
        this(inicialitzacio, MAX_ITERACIONS_DEFAULT, TOLERANCIA_DEFAULT);
    }

    /**
     * Constructor complet.
     *
     * @param inicialitzacio Estratègia d'inicialització.
     * @param maxIteracions  Límit d'iteracions.
     * @param tolerancia     Llindar de canvi per considerar convergència.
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

        Clustering clustering = new Clustering(k, enquesta, funcioDistancia);
        int numIndividus = enquesta.getNumRespostes();

        List<Integer> indicesInicials = inicialitzacio.inicialitzarIndexInicials(enquesta, k, funcioDistancia);
        List<Cluster> clusters = crearClustersInicials(indicesInicials, clustering);

        boolean haConvergit = false;
        int iteracio = 0;

        List<List<RespostaAPregunta>> centroidesAnteriors = new ArrayList<>();
        for (Cluster cluster : clusters) {
            centroidesAnteriors.add(cluster.getRepresentant().getValors());
        }

        while (!haConvergit && iteracio < maxIteracions) {
            buidarClusters(clusters);
            assignarIndividusAClusters(clusters, clustering, funcioDistancia, numIndividus);

            List<List<RespostaAPregunta>> nousCentroides = recalcularCentroidesHeterogenis(clusters, clustering);

            haConvergit = centroidesHeterogenisHanConvergit(centroidesAnteriors, nousCentroides, tolerancia,
                    funcioDistancia);

            for (int i = 0; i < k; i++) {
                Centroide nouCentroide = new Centroide(nousCentroides.get(i));
                clusters.get(i).setRepresentant(nouCentroide);
            }

            centroidesAnteriors = nousCentroides;
            iteracio++;
        }

        clustering.setClusters(clusters);

        return clustering;
    }

    /**
     * Crea clústers inicials utilitzant Centroides creats a partir dels individus
     * seleccionats.
     *
     * @param indexsInicials Índexs dels individus escollits inicialment.
     * @param clustering     Objecte contextual.
     * @return Llista de clústers inicialitzats.
     */
    @Override
    protected List<Cluster> crearClustersInicials(List<Integer> indexsInicials, Clustering clustering) {
        List<Cluster> clusters = new ArrayList<>();
        for (int i = 0; i < indexsInicials.size(); i++) {
            int indexIndividu = indexsInicials.get(i);
            List<RespostaAPregunta> respostes = clustering.getEnquesta().getRespostes()
                    .get(indexIndividu).getRespostes();

            Centroide centroide = new Centroide(respostes);
            Cluster c = new Cluster(i, centroide);
            clusters.add(c);
        }
        return clusters;
    }

    /**
     * Calcula els nous centroides basant-se en els membres actuals de cada clúster.
     * Delegates a la lògica de Clustering per al càlcul heterogeni (mitjana/moda).
     * 
     * @param clusters   Llista de clústers.
     * @param clustering Objecte contextual.
     * @return Llista dels nous valors dels centroides.
     */
    private List<List<RespostaAPregunta>> recalcularCentroidesHeterogenis(List<Cluster> clusters,
            Clustering clustering) {
        List<List<RespostaAPregunta>> nousCentroides = new ArrayList<>();
        for (Cluster cluster : clusters) {
            List<RespostaAPregunta> nouCentroide = clustering.calcularCentroideHeterogeni(cluster);
            if (nouCentroide.isEmpty()) {
                // Si el clúster és buit, mantenim el centroide anterior per evitar errors de
                // dimensió
                nouCentroide = cluster.getRepresentant().getValors();
            }
            nousCentroides.add(nouCentroide);
        }
        return nousCentroides;
    }

    /**
     * Verifica la convergència comparant la distància entre els centroides antics i
     * els nous.
     * 
     * @param centroidesAnteriors Llista de centroides previs.
     * @param nousCentroides      Llista de nous centroides.
     * @param tolerancia          Llindar màxim de diferència permès.
     * @param funcioDistancia     Funció per calcular la diferència.
     * @return True si tots els centroides han variat menys que la tolerància.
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

    /**
     * Obté el nombre màxim d'iteracions configurat.
     * 
     * @return Nombre màxim d'iteracions.
     */
    public int getMaxIteracions() {
        return maxIteracions;
    }

    /**
     * Estableix el nombre màxim d'iteracions.
     * 
     * @param maxIteracions Nou límit d'iteracions (ha de ser > 0).
     * @throws IllegalArgumentException si el valor no és positiu.
     */
    public void setMaxIteracions(int maxIteracions) {
        if (maxIteracions <= 0) {
            throw new IllegalArgumentException("El nombre màxim d'iteracions ha de ser positiu");
        }
        this.maxIteracions = maxIteracions;
    }

    /**
     * Obté la tolerància configurada per a la convergència.
     * 
     * @return Valor de tolerància.
     */
    public double getTolerancia() {
        return tolerancia;
    }

    /**
     * Estableix la tolerància per a la convergència.
     * 
     * @param tolerancia Nova tolerància (ha de ser >= 0).
     * @throws IllegalArgumentException si el valor és negatiu.
     */
    public void setTolerancia(double tolerancia) {
        if (tolerancia < 0) {
            throw new IllegalArgumentException("La tolerància no pot ser negativa");
        }
        this.tolerancia = tolerancia;
    }
}