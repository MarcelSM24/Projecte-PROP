package gestio.enquestes.domini.models.clustering;

import gestio.enquestes.domini.models.RespostaAEnquesta;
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
 * - Les dades originals (enquestes resoltes)
 * - La funció de distància utilitzada
 * - Mètriques d'avaluació (coeficient de silhouette, etc.)
 */
public class Clustering {

    private List<Cluster> clusters;
    private RespostaAEnquesta dadesOriginals;
    private IDistancia funcioDistancia;
    private int k; // Nombre de clusters
    private Double coeficientSilhouette;

    /**
     * Constructor que crea un clustering amb els paràmetres especificats.
     *
     * @param k Nombre de clusters
     * @param dadesOriginals Enquestes resoltes originals
     * @param funcioDistancia Funció de distància a utilitzar
     * @throws IllegalArgumentException si els paràmetres no són vàlids
     */
    public Clustering(int k, RespostaAEnquesta dadesOriginals, IDistancia funcioDistancia) {
        if (k <= 0) {
            throw new IllegalArgumentException("El nombre de clusters (k) ha de ser positiu");
        }
        if (dadesOriginals == null) {
            throw new IllegalArgumentException("Les dades originals no poden ser null");
        }
        int numIndividus = dadesOriginals.getNumIndividus();
        if (numIndividus == 0) {
            throw new IllegalArgumentException("Les dades originals no poden estar buides");
        }
        if (k > numIndividus) {
            throw new IllegalArgumentException(
                    "El nombre de clusters (k=" + k + ") no pot ser superior al nombre d'individus (" +
                            numIndividus + ")"
            );
        }
        if (funcioDistancia == null) {
            throw new IllegalArgumentException("La funció de distància no pot ser null");
        }

        this.k = k;
        this.dadesOriginals = dadesOriginals;
        this.funcioDistancia = funcioDistancia;
        this.clusters = new ArrayList<>();
        this.coeficientSilhouette = null;
    }

    public List<Cluster> getClusters() {
        return Collections.unmodifiableList(clusters);
    }

    public void afegirCluster(Cluster cluster) {
        if (cluster == null) {
            throw new IllegalArgumentException("El cluster no pot ser null");
        }
        clusters.add(cluster);
    }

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

    public int getK() {
        return k;
    }

    /**
     * Retorna les dades originals.
     *
     * @return Enquestes resoltes
     */
    public RespostaAEnquesta getDadesOriginals() {
        return dadesOriginals;
    }

    /**
     * Retorna el vector de respostes d'un individu específic.
     *
     * @param index Índex de l'individu
     * @return Vector de respostes
     * @throws IndexOutOfBoundsException si l'índex és invàlid
     */
    public double[] getVectorIndividu(int index) {
        int numIndividus = dadesOriginals.getNumIndividus();
        if (index < 0 || index >= numIndividus) {
            throw new IndexOutOfBoundsException(
                    "Índex invàlid: " + index + ". Rang vàlid: [0, " + (numIndividus - 1) + "]"
            );
        }

        // Construir vector a partir de l'enquesta resolta
        int numPreguntes = dadesOriginals.getRespostaAEnquesta().get(index).getPreguntesResoltes().size();
        double[] vector = new double[numPreguntes];

        for (int j = 0; j < numPreguntes; j++) {
            vector[j] = dadesOriginals.getRespostaAEnquesta()
                    .get(index)
                    .getPreguntesResoltes()
                    .get(j)
                    .getValor();
        }

        return vector;
    }

    /**
     * Retorna el nombre total d'individus.
     *
     * @return Nombre d'individus
     */
    public int getNumIndividus() {
        return dadesOriginals.getNumIndividus();
    }

    public IDistancia getFuncioDistancia() {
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
                    "El coeficient de silhouette ha d'estar entre -1 i 1. Valor: " + coeficient
            );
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

    @Override
    public String toString() {
        return "Clustering{" +
                "k=" + k +
                ", numIndividus=" + getNumIndividus() +
                ", tipusDistancia=" + getTipusDistancia() +
                ", coeficientSilhouette=" + coeficientSilhouette +
                ", clusters=" + clusters.size() +
                "}";
    }
}