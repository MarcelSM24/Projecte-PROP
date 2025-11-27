package gestio.enquestes.domini.controladors;

import gestio.enquestes.domini.models.Enquesta;
import gestio.enquestes.domini.models.clustering.Clustering;
import gestio.enquestes.domini.models.clustering.algoritmes.*;
import gestio.enquestes.domini.models.clustering.algoritmes.seleccio.MetodeDelColze;
import gestio.enquestes.domini.models.clustering.distancies.*;

import java.util.Map;
import java.util.HashMap;
import java.util.Collections;

/**
 * Controlador per gestionar operacions de clustering.
 * 
 * @author Marcel Sanz Magnusson
 */
public class CtrlClustering {

    private Map<String, Clustering> clusterings;
    /** Map de clusterings */
    private Map<String, IAlgorismeClustering> algoritmes;
    /** Map d'algoritmes de clustering */
    private boolean avaluarAutomaticament;

    /** Boolean per avaluar automàticament */

    /**
     * Constructor de CtrlClustering.
     */
    public CtrlClustering() {
        this.clusterings = new HashMap<>();
        this.algoritmes = new HashMap<>();
        this.avaluarAutomaticament = true; // Per defecte, avaluar automàticament
        inicialitzarAlgorismes();
    }

    /**
     * Inicialitza els algorismes de clustering disponibles.
     */
    private void inicialitzarAlgorismes() {
        // K-means clàssic (amb centroides calculats com a mitjana) amb diferents
        // inicialitzacions
        algoritmes.put("kmeans-random", new KMeans(new InicialitzacioRandom()));
        algoritmes.put("kmeans-plusplus", new KMeans(new InicialitzacioKMeansPlusPlus()));

        // K-medoids (amb medoids reals) amb diferents inicialitzacions
        algoritmes.put("kmedoids-random", new KMedoids(new InicialitzacioRandom()));
        algoritmes.put("kmedoids-plusplus", new KMedoids(new InicialitzacioKMeansPlusPlus()));

        // K-means++ d'una sola passada
        algoritmes.put("kmeansplusplus-suboptim", new KMeansPassadaUnica(new InicialitzacioKMeansPlusPlus()));
    }

    /**
     * Executa clustering sobre enquestes resoltes.
     *
     * @param enquesta             Enquesta a clusteritzar
     * @param k                    Nombre de clusters
     * @param nomAlgoritme         Nom de l'algoritme de clustering
     * @param tipusDistanciaGlobal Tipus de distància global
     * @return ID del clustering
     */
    public String executarClustering(Enquesta enquesta,
            Integer k,
            String nomAlgoritme,
            TipusDistancia tipusDistanciaGlobal) {

        DistanciaHeterogenia funcioDistancia = new DistanciaHeterogenia(tipusDistanciaGlobal, enquesta);

        IAlgorismeClustering algoritme = algoritmes.get(nomAlgoritme);
        if (algoritme == null) {
            throw new IllegalArgumentException("Algoritme desconegut: " + nomAlgoritme);
        }

        if (k == null || k < 1) {
            // Selecció automàtica amb el mètode del colze
            MetodeDelColze metode = new MetodeDelColze();
            // Definim un rang raonable per defecte, per exemple de 1 a min(10,
            // numIndividus)
            int kMin = 1;
            int kMax = Math.min(10, enquesta.getNumRespostes());
            if (kMax < 1)
                kMax = 1;

            k = metode.executar(enquesta, kMin, kMax, funcioDistancia, algoritme);
        }

        Clustering clustering = algoritme.executar(enquesta, k, funcioDistancia);

        // Avaluar automàticament si està activat i k >= 2
        if (avaluarAutomaticament && k >= 2) {
            try {
                clustering.avaluarAmbSilhouette();
            } catch (Exception e) {
                // Si falla l'avaluació, continuar sense ella
                System.err
                        .println("Advertència: No s'ha pogut calcular el coeficient de Silhouette: " + e.getMessage());
            }
        }

        // Guardar i retornar l'ID
        String id = generarIdClustering(nomAlgoritme, k);
        clusterings.put(id, clustering);

        return id;
    }

    /**
     * Executa clustering sobre enquestes resoltes utilitzant la distància
     * Manhattan.
     */
    public String executarClustering(Enquesta enquesta,
            Integer k,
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

        return clustering.avaluarAmbSilhouette();
    }

    /**
     * Esborra un clustering existent.
     */
    public boolean esborrarClustering(String id) {
        return clusterings.remove(id) != null;
    }

    /**
     * Genera un ID únic per un clustering.
     */
    private String generarIdClustering(String algoritme, int k) {
        return algoritme + "_k" + k + "_" + System.currentTimeMillis();
    }

    // Getters i setters

    public Clustering getClustering(String id) {
        return clusterings.get(id);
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

}