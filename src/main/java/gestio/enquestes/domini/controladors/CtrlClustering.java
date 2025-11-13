package gestio.enquestes.domini.controladors;

import gestio.enquestes.domini.models.Enquesta;
import gestio.enquestes.domini.models.clustering.Clustering;
import gestio.enquestes.domini.models.clustering.algoritmes.*;
import gestio.enquestes.domini.models.clustering.distancies.*;

import java.util.*;

/**
 * Controlador per gestionar operacions de clustering sobre enquestes resoltes.
 */
public class CtrlClustering {

    private Map<String, Clustering> clusterings;
    private Map<String, IAlgorismeClustering> algoritmes;
    private boolean avaluarAutomaticament;

    public CtrlClustering() {
        this.clusterings = new HashMap<>();
        this.algoritmes = new HashMap<>();
        this.avaluarAutomaticament = true; // Per defecte, avaluar automàticament
        inicialitzarAlgorismes();
    }

    private void inicialitzarAlgorismes() {
        // K-means iteratiu amb diferents inicialitzacions
        algoritmes.put("kmeans-random", new KMeans(new InicialitzacioRandom()));
        algoritmes.put("kmeans-plusplus", new KMeans(new InicialitzacioKMeansPlusPlus()));
        
        // K-means d'una sola passada (sense iteracions) amb diferents inicialitzacions
        algoritmes.put("kmeans-singlepass-random", new KMeansPassadaUnica(new InicialitzacioRandom()));
        algoritmes.put("kmeans-singlepass-plusplus", new KMeansPassadaUnica(new InicialitzacioKMeansPlusPlus()));
    }

    /**
     * Executa clustering sobre enquestes resoltes.
     */
    public String executarClustering(Enquesta enquesta,
                                     int k,
                                     String nomAlgoritme,
                                     TipusDistancia tipusDistanciaGlobal) {

        DistanciaHeterogenia funcioDistancia = new DistanciaHeterogenia(tipusDistanciaGlobal, enquesta.getRespostes());

        IAlgorismeClustering algoritme = algoritmes.get(nomAlgoritme);
        if (algoritme == null) {
            throw new IllegalArgumentException("Algoritme desconegut: " + nomAlgoritme);
        }

        Clustering clustering = algoritme.executar(enquesta, k, funcioDistancia);

        // Avaluar automàticament si està activat i k >= 2
        if (avaluarAutomaticament && k >= 2) {
            try {
                CtrlAvaluador.avaluarAmbSilhouette(clustering);
            } catch (Exception e) {
                // Si falla l'avaluació, continuar sense ella
                System.err.println("Advertència: No s'ha pogut calcular el coeficient de Silhouette: " + e.getMessage());
            }
        }

        // Guardar i retornar l'ID
        String id = generarIdClustering(nomAlgoritme, k);
        clusterings.put(id, clustering);

        return id; 
    }

    public String executarClustering(Enquesta enquesta,
                                     int k,
                                     String nomAlgoritme) {
        return executarClustering(enquesta, k, nomAlgoritme, TipusDistancia.MANHATTAN);
    }

    /**
     * Avalua un clustering existent amb el Coeficient de Silhouette.
     *
     * @param id ID del clustering
     * @return Coeficient de Silhouette
     */
    public double avaluarClustering(String id) {
        Clustering clustering = clusterings.get(id);
        if (clustering == null) {
            throw new IllegalArgumentException("Clustering no trobat: " + id);
        }

        return CtrlAvaluador.avaluarAmbSilhouette(clustering);
    }

    /**
     * Obté la interpretació textual del Silhouette d'un clustering.
     *
     * @param id ID del clustering
     * @return Interpretació textual
     */
    public String getInterpretacioSilhouette(String id) {
        Clustering clustering = clusterings.get(id);
        if (clustering == null) {
            throw new IllegalArgumentException("Clustering no trobat: " + id);
        }

        Double coeficient = clustering.getCoeficientSilhouette();
        if (coeficient == null) {
            return "No s'ha calculat el coeficient de Silhouette";
        }

        return CtrlAvaluador.interpretarSilhouette(coeficient);
    }

    public Clustering getClustering(String id) {
        return clusterings.get(id);
    }

    public boolean esborrarClustering(String id) {
        return clusterings.remove(id) != null;
    }

    public Map<String, Clustering> getAllClusterings() {
        return Collections.unmodifiableMap(clusterings);
    }

    public boolean isAvaluarAutomaticament() {
        return avaluarAutomaticament;
    }

    public void setAvaluarAutomaticament(boolean avaluarAutomaticament) {
        this.avaluarAutomaticament = avaluarAutomaticament;
    }

    private String generarIdClustering(String algoritme, int k) {
        return algoritme + "_k" + k + "_" + System.currentTimeMillis();
    }
}