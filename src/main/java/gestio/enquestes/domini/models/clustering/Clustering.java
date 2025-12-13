package gestio.enquestes.domini.models.clustering;

import gestio.enquestes.domini.models.*;
import gestio.enquestes.domini.models.clustering.avaluacio.CoeficientSilhouette;
import gestio.enquestes.domini.models.clustering.avaluacio.IAvaluacioClustering;
import gestio.enquestes.domini.models.clustering.distancies.DistanciaHeterogenia;
import gestio.enquestes.domini.models.clustering.distancies.TipusDistancia;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Representa el resultat d'un procés de clustering.
 *
 * Conté:
 * - El conjunt de clusters obtinguts
 * - Les dades originals (enquestes resoltes)
 * - La funció de distància utilitzada
 * - Mètriques d'avaluació (coeficient de silhouette, etc.)
 * 
 * @author Marcel Sanz Magnusson
 */
public class Clustering {

    private List<Cluster> clusters;
    /** Llista de clusters */
    private Enquesta enquesta;
    /** Enquesta */
    private DistanciaHeterogenia funcioDistancia;
    /** Funció de distància */
    private int k;
    /** Nombre de clusters */
    private Double coeficientSilhouette;

    /** Coeficient de silhouette */

    private String id;

    /** Identificador de persistència */

    /**
     * Constructor que crea un clustering amb els paràmetres especificats.
     *
     * @param k               Nombre de clusters
     * @param enquesta        Enquestes resoltes originals
     * @param funcioDistancia Funció de distància a utilitzar
     */
    public Clustering(int k, Enquesta enquesta, DistanciaHeterogenia funcioDistancia) {
        if (k <= 0) {
            throw new IllegalArgumentException("El nombre de clusters (k) ha de ser positiu");
        }
        if (enquesta == null) {
            throw new IllegalArgumentException("Les dades originals no poden ser null");
        }
        int numIndividus = enquesta.getNumRespostes();
        if (numIndividus == 0) {
            throw new IllegalArgumentException("Les dades originals no poden estar buides");
        }
        if (k > numIndividus) {
            throw new IllegalArgumentException(
                    "El nombre de clusters (k=" + k + ") no pot ser superior al nombre d'individus (" +
                            numIndividus + ")");
        }
        if (funcioDistancia == null) {
            throw new IllegalArgumentException("La funció de distància no pot ser null");
        }

        this.k = k;
        this.enquesta = enquesta;
        this.funcioDistancia = funcioDistancia;
        this.clusters = new ArrayList<>();
        this.coeficientSilhouette = null;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    // Getters i setters

    public List<Cluster> getClusters() {
        return Collections.unmodifiableList(clusters);
    }

    public void setClusters(List<Cluster> clusters) {
        if (clusters == null) {
            throw new IllegalArgumentException("La llista de clusters no pot ser null");
        }
        if (clusters.size() != k) {
            throw new IllegalArgumentException(
                    "La llista ha de contenir exactament " + k + " clusters");
        }
        this.clusters = new ArrayList<>(clusters);
    }

    public int getK() {
        return k;
    }

    public Enquesta getEnquesta() {
        return enquesta;
    }

    public void afegirCluster(Cluster cluster) {
        if (cluster == null) {
            throw new IllegalArgumentException("El cluster no pot ser null");
        }
        clusters.add(cluster);
    }

    /**
     * Avalua aquest clustering amb el Coeficient de Silhouette i actualitza el
     * coeficient.
     * 
     * @return Coeficient de Silhouette calculat
     */
    public double avaluarAmbSilhouette() {
        CoeficientSilhouette silhouette = new CoeficientSilhouette();
        double coeficient = silhouette.avaluar(this);
        this.setCoeficientSilhouette(coeficient);
        return coeficient;
    }

    /**
     * Avalua aquest clustering amb una mètrica específica.
     * 
     * @param metrica Mètrica a utilitzar
     * @return Valor de la mètrica
     */
    public double avaluar(IAvaluacioClustering metrica) {
        return metrica.avaluar(this);
    }

    /**
     * Calcula el centroide d'un cluster de manera heterogènia.
     * Itera sobre cada pregunta i calcula el valor representatiu (mitjana/moda)
     * de les respostes dels individus del cluster.
     * 
     * @param cluster Cluster per al qual calcular el centroide
     * @return Llista de respostes que formen el nou centroide
     */
    public List<RespostaAPregunta> calcularCentroideHeterogeni(Cluster cluster) {
        if (cluster == null || cluster.esBuit()) {
            // Si el cluster és buit, no podem calcular res.
            // En una implementació robusta, potser hauríem de mantenir el centroide
            // anterior
            // o llançar excepció. Aquí retornem llista buida o null segons convingui.
            // Per K-means, normalment es reassignen centroides aleatoris si un cluster es
            // buida.
            // Però aquí assumim que es gestiona fora o retornem null.
            return new ArrayList<>();
        }

        List<Integer> indexsIndividus = cluster.getIndexsIndividus();
        List<Pregunta> preguntes = enquesta.getPreguntes();
        List<RespostaAPregunta> nouCentroide = new ArrayList<>();

        // Per a cada pregunta (dimensió)
        for (int i = 0; i < preguntes.size(); i++) {
            Pregunta pregunta = preguntes.get(i);
            List<RespostaAPregunta> respostesAPregunta = new ArrayList<>();

            // Recollir les respostes de tots els individus del cluster per a aquesta
            // pregunta
            for (Integer indexIndividu : indexsIndividus) {
                RespostaAEnquesta respostaIndividu = enquesta.getRespostes().get(indexIndividu);
                RespostaAPregunta resposta = respostaIndividu.getRespostes().get(i);
                respostesAPregunta.add(resposta);
            }

            // Calcular el valor representatiu per a aquesta pregunta
            RespostaAPregunta valorRepresentatiu = pregunta.calcularValorRepresentatiu(respostesAPregunta);
            nouCentroide.add(valorRepresentatiu);
        }

        return nouCentroide;
    }

    public int getNumIndividus() {
        return enquesta.getNumRespostes();
    }

    public DistanciaHeterogenia getFuncioDistancia() {
        return funcioDistancia;
    }

    public TipusDistancia getTipusDistancia() {
        return funcioDistancia.getTipus();
    }

    public Double getCoeficientSilhouette() {
        return coeficientSilhouette;
    }

    public void setCoeficientSilhouette(double coeficient) {
        if (coeficient < -1.0 || coeficient > 1.0) {
            throw new IllegalArgumentException(
                    "El coeficient de silhouette ha d'estar entre -1 i 1. Valor: " + coeficient);
        }
        this.coeficientSilhouette = coeficient;
    }

    public Cluster getClusterDeIndividu(int indexIndividu) {
        for (Cluster cluster : clusters) {
            if (cluster.conteIndividu(indexIndividu)) {
                return cluster;
            }
        }
        return null;
    }

}