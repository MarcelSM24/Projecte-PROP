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
 * Aquesta classe encapsula:
 * - El conjunt de clústers generats.
 * - Les dades originals (enquestes resoltes) sobre les quals s'ha aplicat.
 * - La funció de distància utilitzada.
 * - Mètriques d'avaluació com el coeficient de Silhouette.
 * 
 * @author Marcel Sanz Magnusson
 */
public class Clustering {

    /** Llista de clústers que formen part del resultat. */
    private List<Cluster> clusters;

    /** Referència a l'enquesta associada amb les respostes. */
    private Enquesta enquesta;

    /** Funció de distància utilitzada per generar o avaluar el clustering. */
    private DistanciaHeterogenia funcioDistancia;

    /** Nombre de clústers desitjat (K). */
    private int k;

    /** Valor del coeficient de Silhouette (si s'ha avaluat). */
    private Double coeficientSilhouette;

    /** Identificador únic del clustering. */
    private String id;

    /**
     * Constructor que crea un objecte clustering.
     *
     * @param k               Nombre de clústers.
     * @param enquesta        Enquesta amb les dades originals.
     * @param funcioDistancia Funció de distància a utilitzar.
     * @throws IllegalArgumentException si els paràmetres no són vàlids.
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

    /**
     * Obté l'identificador únic del clustering.
     * 
     * @return Identificador (String).
     */
    public String getId() {
        return id;
    }

    /**
     * Estableix l'identificador únic del clustering.
     * 
     * @param id Nou identificador.
     */
    public void setId(String id) {
        this.id = id;
    }

    // Getters i setters

    /**
     * Obté la llista de clústers generats.
     * 
     * @return Llista inmutable de clústers.
     */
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

    /**
     * Obté el nombre de clústers.
     * 
     * @return Valor de K.
     */
    public int getK() {
        return k;
    }

    /**
     * Obté l'enquesta associada.
     * 
     * @return Objecte Enquesta.
     */
    public Enquesta getEnquesta() {
        return enquesta;
    }

    /**
     * Afegeix un nou clúster a la llista.
     * 
     * @param cluster Clúster a afegir.
     * @throws IllegalArgumentException si el clúster és null.
     */
    public void afegirCluster(Cluster cluster) {
        if (cluster == null) {
            throw new IllegalArgumentException("El cluster no pot ser null");
        }
        clusters.add(cluster);
    }

    /**
     * Avalua aquest clustering calculant el Coeficient de Silhouette.
     * Actualitza l'atribut intern amb el resultat.
     * 
     * @return El valor del Coeficient de Silhouette.
     */
    public double avaluarAmbSilhouette() {
        CoeficientSilhouette silhouette = new CoeficientSilhouette();
        double coeficient = silhouette.avaluar(this);
        this.setCoeficientSilhouette(coeficient);
        return coeficient;
    }

    /**
     * Avalua aquest clustering amb una mètrica específica proporcionada.
     * 
     * @param metrica Implementació de la interfície d'avaluació.
     * @return El resultat de l'avaluació.
     */
    public double avaluar(IAvaluacioClustering metrica) {
        return metrica.avaluar(this);
    }

    /**
     * Calcula el centroide d'un clúster utilitzant dades heterogènies.
     * Determina el valor representatiu (mitjana o moda) per a cada variable
     * (pregunta).
     * 
     * @param cluster El clúster del qual es vol calcular el centroide.
     * @return Llista de respostes que conformen el nou centroide.
     */
    public List<RespostaAPregunta> calcularCentroideHeterogeni(Cluster cluster) {
        if (cluster == null || cluster.esBuit()) {
            return new ArrayList<>();
        }

        List<Integer> indexsIndividus = cluster.getIndexsIndividus();
        List<Pregunta> preguntes = enquesta.getPreguntes();
        List<RespostaAPregunta> nouCentroide = new ArrayList<>();

        for (int i = 0; i < preguntes.size(); i++) {
            Pregunta pregunta = preguntes.get(i);
            List<RespostaAPregunta> respostesAPregunta = new ArrayList<>();

            for (Integer indexIndividu : indexsIndividus) {
                RespostaAEnquesta respostaIndividu = enquesta.getRespostes().get(indexIndividu);
                RespostaAPregunta resposta = respostaIndividu.getRespostes().get(i);
                respostesAPregunta.add(resposta);
            }

            RespostaAPregunta valorRepresentatiu = pregunta.calcularValorRepresentatiu(respostesAPregunta);
            nouCentroide.add(valorRepresentatiu);
        }

        return nouCentroide;
    }

    /**
     * Obté el nombre total d'individus a l'enquesta.
     * 
     * @return Nombre de respostes.
     */
    public int getNumIndividus() {
        return enquesta.getNumRespostes();
    }

    /**
     * Obté la funció de distància utilitzada.
     * 
     * @return Objecte DistanciaHeterogenia.
     */
    public DistanciaHeterogenia getFuncioDistancia() {
        return funcioDistancia;
    }

    /**
     * Obté el tipus de distància configurat.
     * 
     * @return Enum TipusDistancia.
     */
    public TipusDistancia getTipusDistancia() {
        return funcioDistancia.getTipus();
    }

    /**
     * Obté el coeficient de Silhouette, si s'ha calculat.
     * 
     * @return Valor del coeficient o null si no està disponible.
     */
    public Double getCoeficientSilhouette() {
        return coeficientSilhouette;
    }

    /**
     * Assigna manualment el coeficient de Silhouette.
     * 
     * @param coeficient Valor entre -1 i 1.
     * @throws IllegalArgumentException si el valor està fora de rang.
     */
    public void setCoeficientSilhouette(double coeficient) {
        if (coeficient < -1.0 || coeficient > 1.0) {
            throw new IllegalArgumentException(
                    "El coeficient de silhouette ha d'estar entre -1 i 1. Valor: " + coeficient);
        }
        this.coeficientSilhouette = coeficient;
    }

    /**
     * Obté el clúster al qual pertany un individu.
     *
     * @param indexIndividu Índex de l'individu a cercar.
     * @return El clúster que conté l'individu, o null si no es troba.
     */
    public Cluster getClusterDeIndividu(int indexIndividu) {
        for (Cluster cluster : clusters) {
            if (cluster.conteIndividu(indexIndividu)) {
                return cluster;
            }
        }
        return null;
    }

}