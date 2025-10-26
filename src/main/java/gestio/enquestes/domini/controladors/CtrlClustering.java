
package gestio.enquestes.domini.controladors;

import gestio.enquestes.domini.models.EnquestesResoltes;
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

    public CtrlClustering() {
        this.clusterings = new HashMap<>();
        this.algoritmes = new HashMap<>();
        inicialitzarAlgorismes();
    }

    private void inicialitzarAlgorismes() {
        algoritmes.put("kmeans-random", new KMeans(KMeans.InicialitzacioKMeans.RANDOM));
        algoritmes.put("kmeans-plusplus", new KMeans(KMeans.InicialitzacioKMeans.KMEANS_PLUS_PLUS));
        algoritmes.put("kmeanspp-suboptim", new KMeansPlusPlus(false));
        algoritmes.put("kmeanspp-complet", new KMeansPlusPlus(true));
    }

    /**
     * Executa clustering sobre enquestes resoltes.
     */
    public String executarClustering(EnquestesResoltes enquestesResoltes,
                                     int k,
                                     String nomAlgoritme,
                                     TipusDistancia tipusDistanciaGlobal) {

        // Pas 2+3: Crear la funció de distància heterogènia
        IDistancia funcioDistancia = new DistanciaHeterogenia(tipusDistanciaGlobal, enquestesResoltes);

        // Pas 4: Executar l'algoritme de clustering
        IAlgorismeClustering algoritme = algoritmes.get(nomAlgoritme);
        if (algoritme == null) {
            throw new IllegalArgumentException("Algoritme desconegut: " + nomAlgoritme);
        }

        Clustering clustering = algoritme.executar(enquestesResoltes, k, funcioDistancia);

        // Pas 5: Guardar i retornar l'ID
        String id = generarIdClustering(nomAlgoritme, k);
        clusterings.put(id, clustering);

        return id;
    }

    public String executarClustering(EnquestesResoltes enquestesResoltes,
                                     int k,
                                     String nomAlgoritme) {
        return executarClustering(enquestesResoltes, k, nomAlgoritme, TipusDistancia.MANHATTAN);
    }

    public Clustering getClustering(String id) {
        return clusterings.get(id);
    }

    public boolean esborrarClustering(String id) {
        return clusterings.remove(id) != null;
    }

    private String generarIdClustering(String algoritme, int k) {
        return algoritme + "_k" + k + "_" + System.currentTimeMillis();
    }
}