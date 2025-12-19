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
 * Controlador encarregat de la gestió i execució dels algoritmes de clustering.
 * 
 * Aquesta classe permet:
 * 1. Executar diferents algoritmes de clustering (K-Means, K-Medoids) sobre
 * enquestes.
 * 2. Gestionar els resultats (clusterings) generats.
 * 3. Avaluar la qualitat dels clusterings amb mètriques com Silhouette.
 * 4. Proporcionar informació detallada dels clusters per a la capa de
 * presentació.
 * 
 * @author Marcel Sanz Magnusson
 */
public class CtrlClustering {

    /** Repositori en memòria dels clusterings generats, indexats per ID. */
    private Map<String, Clustering> clusterings;

    /** Map dels algoritmes de clustering disponibles. */
    private Map<String, IAlgorismeClustering> algoritmes;

    /**
     * Indica si s'ha d'avaluar automàticament el clustering després d'executar-lo.
     */
    private boolean avaluarAutomaticament;

    /** Referència al repositori global d'enquestes per a validacions. */
    private Map<Integer, Enquesta> enquestes;

    /**
     * Constructor del controlador.
     * Inicialitza els mapes i carrega els algoritmes disponibles.
     */
    public CtrlClustering() {
        this.clusterings = new HashMap<>();
        this.algoritmes = new HashMap<>();
        this.avaluarAutomaticament = true;
        inicialitzarAlgorismes();
    }

    /**
     * Estableix la referència al mapa global d'enquestes.
     * Necessari per validar l'existència d'enquestes abans de processar-les.
     *
     * @param enquestes Mapa d'enquestes del sistema.
     */
    public void setEnquestes(Map<Integer, Enquesta> enquestes) {
        this.enquestes = enquestes;
    }

    /**
     * Inicialitza i registra els algoritmes de clustering suportats pel sistema.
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
     * Executa un algoritme de clustering sobre una enquesta.
     *
     * @param codiEnquesta   Codi de l'enquesta a processar.
     * @param k              Nombre de clústers desitjat (null per selecció
     *                       automàtica).
     * @param nomAlgoritme   Identificador de l'algoritme a utilitzar.
     * @param tipusDistancia Tipus de distància a utilitzar (EUCLIDIANA, MANHATTAN).
     * @return L'identificador únic del clustering generat.
     * @throws IllegalStateException    si el mapa d'enquestes no està inicialitzat.
     * @throws IllegalArgumentException si l'enquesta no existeix o no té respostes.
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
     * Executa un algoritme de clustering especificant la distància com a text.
     * Mètode de conveniència per a interfícies que treballen amb Strings.
     *
     * @param codiEnquesta      Codi de l'enquesta.
     * @param k                 Nombre de clústers (null per automàtic).
     * @param nomAlgoritme      Nom de l'algoritme.
     * @param tipusDistanciaStr Distància ("EUCLIDIANA" o "MANHATTAN").
     * @return L'identificador del clustering generat.
     * @throws IllegalArgumentException si el tipus de distància no és vàlid.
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
     * Lògica interna per executar el clustering.
     * Gestiona la selecció automàtica de K i l'avaluació de resultats.
     *
     * @param enquesta             Objecte enquesta.
     * @param k                    Nombre de clústers.
     * @param nomAlgoritme         Algoritme.
     * @param tipusDistanciaGlobal Distància global.
     * @return ID del clustering.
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
            MetodeDelColze metode = new MetodeDelColze();
            int kMin = 1;
            int kMax = Math.min(10, enquesta.getNumRespostes());
            if (kMax < 1)
                kMax = 1;

            k = metode.executar(enquesta, kMin, kMax, funcioDistancia, algoritme);
        }

        Clustering clustering = algoritme.executar(enquesta, k, funcioDistancia);

        if (avaluarAutomaticament && k >= 2) {
            try {
                clustering.avaluarAmbSilhouette();
            } catch (Exception e) {
                System.err
                        .println("Advertència: No s'ha pogut calcular el coeficient de Silhouette: " + e.getMessage());
            }
        }

        String id = generarIdClustering(nomAlgoritme, k);
        clusterings.put(id, clustering);

        return id;
    }

    /**
     * Executa clustering utilitzant la distància Manhattan per defecte.
     *
     * @param codiEnquesta Codi de l'enquesta.
     * @param k            Nombre de clústers.
     * @param nomAlgoritme Algoritme.
     * @return ID del clustering generat.
     */
    public String executarClustering(int codiEnquesta, int k, String nomAlgoritme) {
        return executarClustering(codiEnquesta, Integer.valueOf(k), nomAlgoritme, TipusDistancia.MANHATTAN);
    }

    /**
     * Avalua un clustering existent calculant el coeficient de Silhouette.
     *
     * @param id Identificador del clustering.
     * @return El valor del coeficient de Silhouette.
     * @throws IllegalArgumentException si el clustering no existeix.
     */
    public double avaluarClustering(String id) {
        Clustering clustering = clusterings.get(id);
        if (clustering == null) {
            throw new IllegalArgumentException("Clustering no trobat: " + id);
        }

        return clustering.avaluarAmbSilhouette();
    }

    /**
     * Elimina un clustering del sistema.
     *
     * @param id Identificador del clustering.
     * @return True si s'ha eliminat, False si no existia.
     */
    public boolean esborrarClustering(String id) {
        return clusterings.remove(id) != null;
    }

    /**
     * Genera un identificador únic per al clustering basat en l'algoritme, K i
     * timestamp.
     *
     * @param algoritme Nom de l'algoritme.
     * @param k         Nombre de clústers.
     * @return String identificador.
     */
    private String generarIdClustering(String algoritme, int k) {
        return algoritme + "_k" + k + "_" + System.currentTimeMillis();
    }

    // Getters i Setters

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
     * Afegeix un clustering manualment al controlador.
     * Utilitzat principalment per la persistència per carregar dades.
     *
     * @param id         Identificador.
     * @param clustering Objecte clustering.
     */
    public void afegirClustering(String id, Clustering clustering) {
        if (id != null && clustering != null) {
            clusterings.put(id, clustering);
        }
    }

    /**
     * Obté tota la informació rellevant d'un clustering estructurada en un Map.
     * Aquesta informació està preparada per ser consumida per la capa de
     * presentació.
     *
     * @param idClustering Identificador del clustering.
     * @return Map amb dades detallades (clusters, membres, representants,
     *         mètriques).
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
                            // Ignorar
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