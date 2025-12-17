package gestio.enquestes.domini.controladors;

import gestio.enquestes.domini.models.Enquesta;
import gestio.enquestes.domini.models.RespostaAEnquesta;
import gestio.enquestes.domini.models.clustering.Clustering;
import gestio.enquestes.domini.models.clustering.Cluster;
import gestio.enquestes.domini.models.clustering.algoritmes.*;
import gestio.enquestes.domini.models.clustering.algoritmes.seleccio.MetodeDelColze;
import gestio.enquestes.domini.models.clustering.distancies.*;

import java.util.Map;
import java.util.HashMap;
import java.util.Collections;
import java.util.List;
import java.util.ArrayList;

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
    private Map<Integer, Enquesta> enquestes;

    /** Referència al map d'enquestes per validacions */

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
     * Estableix la referència al map d'enquestes (utilitzat per CtrlDomini per
     * inicialitzar).
     */
    public void setEnquestes(Map<Integer, Enquesta> enquestes) {
        this.enquestes = enquestes;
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
     * Executa clustering sobre una enquesta pel seu codi.
     *
     * @param codiEnquesta   Codi de l'enquesta a clusteritzar
     * @param k              Nombre de clusters (null per selecció automàtica)
     * @param nomAlgoritme   Nom de l'algoritme de clustering
     * @param tipusDistancia Tipus de distància global
     * @return ID del clustering creat
     * @throws IllegalArgumentException si l'enquesta no existeix o no té respostes
     */
    public String executarClustering(int codiEnquesta, Integer k, String nomAlgoritme, TipusDistancia tipusDistancia) {
        if (enquestes == null) {
            throw new IllegalStateException("El map d'enquestes no ha estat inicialitzat");
        }

        Enquesta enquesta = enquestes.get(codiEnquesta);
        if (enquesta == null) {
            throw new IllegalArgumentException("L'enquesta amb codi " + codiEnquesta + " no existeix");
        }

        if (enquesta.getNumRespostes() == 0) {
            throw new IllegalArgumentException("L'enquesta no té respostes. No es pot executar clustering.");
        }

        return executarClusteringIntern(enquesta, k, nomAlgoritme, tipusDistancia);
    }

    /**
     * Executa clustering sobre una enquesta utilitzant un String per especificar el
     * tipus de distància.
     *
     * @param codiEnquesta      Codi de l'enquesta a clusteritzar
     * @param k                 Nombre de clusters (null per selecció automàtica)
     * @param nomAlgoritme      Nom de l'algoritme de clustering
     * @param tipusDistanciaStr Tipus de distància com a String ("MANHATTAN" o
     *                          "EUCLIDIANA")
     * @return ID del clustering creat
     * @throws IllegalArgumentException si l'enquesta no existeix, no té respostes,
     *                                  o el tipus de distància és invàlid
     */
    public String executarClustering(int codiEnquesta, Integer k, String nomAlgoritme, String tipusDistanciaStr) {
        TipusDistancia tipusDistancia;
        if ("EUCLIDIANA".equalsIgnoreCase(tipusDistanciaStr)) {
            tipusDistancia = TipusDistancia.EUCLIDIANA;
        } else if ("MANHATTAN".equalsIgnoreCase(tipusDistanciaStr)) {
            tipusDistancia = TipusDistancia.MANHATTAN;
        } else {
            throw new IllegalArgumentException(
                    "Tipus de distància invàlid: " + tipusDistanciaStr + ". Valors vàlids: MANHATTAN, EUCLIDIANA");
        }
        return executarClustering(codiEnquesta, k, nomAlgoritme, tipusDistancia);
    }

    /**
     * Executa clustering sobre enquestes resoltes (mètode intern).
     *
     * @param enquesta             Enquesta a clusteritzar
     * @param k                    Nombre de clusters
     * @param nomAlgoritme         Nom de l'algoritme de clustering
     * @param tipusDistanciaGlobal Tipus de distància global
     * @return ID del clustering
     */
    private String executarClusteringIntern(Enquesta enquesta,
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
     * Executa clustering utilitzant la distància Manhattan per defecte.
     *
     * @param codiEnquesta Codi de l'enquesta a clusteritzar
     * @param k            Nombre de clusters
     * @param nomAlgoritme Nom de l'algoritme de clustering
     * @return ID del clustering creat
     */
    public String executarClustering(int codiEnquesta, int k, String nomAlgoritme) {
        return executarClustering(codiEnquesta, Integer.valueOf(k), nomAlgoritme, TipusDistancia.MANHATTAN);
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

    /**
     * Afegeix un clustering al controlador amb un ID específic.
     * Utilitzat per carregar clusterings des de la persistència.
     *
     * @param id         ID del clustering
     * @param clustering Clustering a afegir
     */
    public void afegirClustering(String id, Clustering clustering) {
        if (id != null && clustering != null) {
            clusterings.put(id, clustering);
        }
    }

    /**
     * Obté informació sobre un clustering.
     *
     * @param idClustering ID del clustering
     * @return Map amb informació del clustering o null si no existeix
     */
    public Map<String, Object> obtenirInfoClustering(String idClustering) {
        Clustering clustering = clusterings.get(idClustering);
        if (clustering == null) {
            return null;
        }

        Map<String, Object> info = new HashMap<>();
        info.put("id", idClustering);
        info.put("idEnquesta", clustering.getEnquesta().getCodiEnquesta());
        info.put("k", clustering.getK());
        info.put("numIndividus", clustering.getNumIndividus());
        info.put("tipusDistancia", clustering.getTipusDistancia().toString());
        info.put("coeficientSilhouette", clustering.getCoeficientSilhouette());

        // Extreure l'algoritme de l'ID (format: algoritme_k{k}_{timestamp})
        String algoritme = idClustering;
        if (idClustering.contains("_k")) {
            algoritme = idClustering.substring(0, idClustering.indexOf("_k"));
        }
        info.put("algoritme", algoritme);

        // Informació dels clusters
        List<Map<String, Object>> infoClusters = new ArrayList<>();
        List<RespostaAEnquesta> respostes = clustering.getEnquesta().getRespostes();
        for (Cluster cluster : clustering.getClusters()) {
            Map<String, Object> infoCluster = new HashMap<>();
            infoCluster.put("id", cluster.getId());
            infoCluster.put("mida", cluster.getMida());
            infoCluster.put("esBuit", cluster.esBuit());
            infoCluster.put("representantIndex", cluster.getRepresentantIndex());

            if (cluster.getRepresentantIndex() != null) {
                // Es un Medoid, busquem el nom del contestador
                Integer idx = cluster.getRepresentantIndex();
                if (idx < respostes.size()) {
                    infoCluster.put("nomRepresentant", respostes.get(idx).getContestador().getNom());
                }
            } else {
                // Es un Centroide (K-Means), busquem el representant mes proper
                List<gestio.enquestes.domini.models.RespostaAPregunta> valorsCentroide = cluster.getRepresentant()
                        .getValors();
                if (valorsCentroide != null) {
                    double minDist = Double.MAX_VALUE;
                    Integer millorIndex = null;
                    List<Integer> membresIndex = cluster.getIndexsIndividus();

                    DistanciaHeterogenia funcioDistancia = new DistanciaHeterogenia(clustering.getTipusDistancia(),
                            clustering.getEnquesta());

                    for (Integer index : membresIndex) {
                        try {
                            double dist = funcioDistancia.calcularDistanciaACentroide(valorsCentroide, index);
                            if (dist < minDist) {
                                minDist = dist;
                                millorIndex = index;
                            }
                        } catch (Exception e) {
                            // Ignorar errors de càlcul individual
                        }
                    }

                    if (millorIndex != null && millorIndex < respostes.size()) {
                        infoCluster.put("representantMesProperIndex", millorIndex);
                        infoCluster.put("representantMesProperNom",
                                respostes.get(millorIndex).getContestador().getNom());
                    }
                }
            }

            // Informació dels membres
            List<Map<String, Object>> membres = new ArrayList<>();
            for (int index : cluster.getIndexsIndividus()) {
                Map<String, Object> membre = new HashMap<>();
                membre.put("index", index);
                if (index < respostes.size()) {
                    membre.put("nomContestador", respostes.get(index).getContestador().getNom());
                }
                membres.add(membre);
            }
            infoCluster.put("membres", membres);

            // Informació del representant (Centroide o Medoid)
            List<String> representantDades = new ArrayList<>();
            List<gestio.enquestes.domini.models.Pregunta> preguntes = clustering.getEnquesta().getPreguntes();
            List<gestio.enquestes.domini.models.RespostaAPregunta> valorsRepresentant = cluster.getRepresentant()
                    .getValors();

            // Si es un Medoid i no té valors en caché, obtenir-los de la resposta original
            if (valorsRepresentant == null && cluster.getRepresentantIndex() != null) {
                Integer idx = cluster.getRepresentantIndex();
                if (idx < respostes.size()) {
                    valorsRepresentant = respostes.get(idx).getRespostes();
                }
            }

            if (valorsRepresentant != null && preguntes != null && valorsRepresentant.size() == preguntes.size()) {
                for (int i = 0; i < preguntes.size(); i++) {
                    String textPregunta = preguntes.get(i).getEnunciatPregunta();
                    Object valorResposta = valorsRepresentant.get(i).getValorDeResposta();
                    representantDades.add(textPregunta + ": " + valorResposta);
                }
            }
            infoCluster.put("representantDades", representantDades);

            infoClusters.add(infoCluster);
        }
        info.put("clusters", infoClusters);

        // Informació de les respostes per als índexs
        List<Map<String, Object>> infoRespostes = new ArrayList<>();
        for (int i = 0; i < respostes.size(); i++) {
            Map<String, Object> infoResposta = new HashMap<>();
            infoResposta.put("index", i);
            infoResposta.put("nomContestador", respostes.get(i).getContestador().getNom());
            infoRespostes.add(infoResposta);
        }
        info.put("respostes", infoRespostes);

        return info;
    }

}