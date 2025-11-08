package gestio.enquestes.domini.models.clustering.avaluacio;

import gestio.enquestes.domini.models.clustering.Cluster;
import gestio.enquestes.domini.models.clustering.Clustering;
import gestio.enquestes.domini.models.clustering.distancies.IDistancia;

import java.util.List;

/**
 * Implementació del Coeficient de Silhouette per avaluar la qualitat d'un clustering.
 * 
 * El coeficient de Silhouette mesura com de similar és cada individu als membres
 * del seu propi cluster en comparació amb els individus d'altres clusters.
 * 
 * Fórmules:
 * - s(i) = (b(i) - a(i)) / max{a(i), b(i)}
 * - a(i): distància mitjana entre i i la resta d'elements del seu cluster (cohesió)
 * - b(i): distància mitjana mínima entre i i els elements de qualsevol altre cluster (separació)
 * - S = (1/n) * Σ s(i)
 * 
 * Interpretació:
 * - S ≈ 1: Clusters ben separats i compactes (excel·lent)
 * - S ≈ 0: Individus propers a les fronteres entre clusters (acceptable)
 * - S < 0: Molts individus incorrectament assignats (dolent)
 */
public class CoeficientSilhouette implements IAvaluacioClustering {
    
    @Override
    public double avaluar(Clustering clustering) {
        if (clustering == null) {
            throw new IllegalArgumentException("El clustering no pot ser null");
        }
        
        int numIndividus = clustering.getNumIndividus();
        List<Cluster> clusters = clustering.getClusters();
        
        // Cas especial: si només hi ha 1 cluster, el coeficient no té sentit
        if (clusters.size() <= 1) {
            throw new IllegalArgumentException(
                "El coeficient de Silhouette requereix almenys 2 clusters. Clusters: " + clusters.size()
            );
        }
        
        // Cas especial: si tots els clusters tenen mida 1, retornar 0
        boolean totsSingulars = true;
        for (Cluster cluster : clusters) {
            if (cluster.getMida() > 1) {
                totsSingulars = false;
                break;
            }
        }
        if (totsSingulars) {
            return 0.0;
        }
        
        double sumaSilhouettes = 0.0;
        
        // Calcular s(i) per cada individu
        for (int i = 0; i < numIndividus; i++) {
            double silhouette = calcularSilhouetteIndividu(i, clustering);
            sumaSilhouettes += silhouette;
        }
        
        // Retornar la mitjana
        return sumaSilhouettes / numIndividus;
    }
    
    /**
     * Calcula el coeficient de Silhouette per un individu específic.
     * 
     * @param indexIndividu Índex de l'individu
     * @param clustering Clustering
     * @return Coeficient de Silhouette de l'individu
     */
    private double calcularSilhouetteIndividu(int indexIndividu, Clustering clustering) {
        Cluster clusterPropi = clustering.getClusterDeIndividu(indexIndividu);
        
        if (clusterPropi == null) {
            throw new IllegalStateException("L'individu " + indexIndividu + " no pertany a cap cluster");
        }
        
        // Calcular a(i): cohesió (distància mitjana dins del cluster propi)
        double cohesio = calcularCohesio(indexIndividu, clusterPropi, clustering);
        
        // Calcular b(i): separació (distància mitjana mínima a altres clusters)
        double separacio = calcularSeparacio(indexIndividu, clusterPropi, clustering);
        
        // Cas especial: si el cluster només té 1 element, s(i) = 0
        if (clusterPropi.getMida() == 1) {
            return 0.0;
        }
        
        // Calcular s(i) = (b(i) - a(i)) / max{a(i), b(i)}
        double maxim = Math.max(cohesio, separacio);
        
        if (maxim == 0.0) {
            return 0.0;
        }
        
        return (separacio - cohesio) / maxim;
    }
    
    /**
     * Calcula a(i): la distància mitjana entre l'individu i la resta d'elements
     * del seu propi cluster (cohesió).
     * 
     * @param indexIndividu Índex de l'individu
     * @param clusterPropi Cluster al qual pertany l'individu
     * @param clustering Clustering
     * @return Distància mitjana (cohesió)
     */
    private double calcularCohesio(int indexIndividu, Cluster clusterPropi, Clustering clustering) {
        List<Integer> membresCluster = clusterPropi.getIndexsIndividus();
        
        // Si el cluster només té 1 element, no hi ha cohesió
        if (membresCluster.size() <= 1) {
            return 0.0;
        }
        
        double sumaDistancies = 0.0;
        int count = 0;
        double[] vectorIndividu = clustering.getVectorIndividu(indexIndividu);
        IDistancia funcioDistancia = clustering.getFuncioDistancia();
        
        // Calcular distància a tots els altres membres del cluster
        for (int indexAltre : membresCluster) {
            if (indexAltre != indexIndividu) {
                double[] vectorAltre = clustering.getVectorIndividu(indexAltre);
                double distancia = funcioDistancia.calcularDistancia(
                    vectorIndividu,
                    vectorAltre,
                    indexIndividu,
                    indexAltre
                );
                sumaDistancies += distancia;
                count++;
            }
        }
        
        // Retornar la mitjana
        return count > 0 ? sumaDistancies / count : 0.0;
    }
    
    /**
     * Calcula b(i): la distància mitjana mínima entre l'individu i els elements
     * de qualsevol altre cluster (separació).
     * 
     * @param indexIndividu Índex de l'individu
     * @param clusterPropi Cluster al qual pertany l'individu
     * @param clustering Clustering
     * @return Distància mitjana mínima (separació)
     */
    private double calcularSeparacio(int indexIndividu, Cluster clusterPropi, Clustering clustering) {
        List<Cluster> clusters = clustering.getClusters();
        double distanciaMinima = Double.MAX_VALUE;
        double[] vectorIndividu = clustering.getVectorIndividu(indexIndividu);
        IDistancia funcioDistancia = clustering.getFuncioDistancia();
        
        // Per cada cluster diferent del propi
        for (Cluster altreCluster : clusters) {
            if (altreCluster.getId() == clusterPropi.getId()) {
                continue; // Saltar el cluster propi
            }
            
            // Calcular distància mitjana a aquest cluster
            List<Integer> membresAltreCluster = altreCluster.getIndexsIndividus();
            
            if (membresAltreCluster.isEmpty()) {
                continue; // Saltar clusters buits
            }
            
            double sumaDistancies = 0.0;
            
            for (int indexAltre : membresAltreCluster) {
                double[] vectorAltre = clustering.getVectorIndividu(indexAltre);
                double distancia = funcioDistancia.calcularDistancia(
                    vectorIndividu,
                    vectorAltre,
                    indexIndividu,
                    indexAltre
                );
                sumaDistancies += distancia;
            }
            
            double distanciaMitjana = sumaDistancies / membresAltreCluster.size();
            
            // Actualitzar la distància mínima
            if (distanciaMitjana < distanciaMinima) {
                distanciaMinima = distanciaMitjana;
            }
        }
        
        return distanciaMinima == Double.MAX_VALUE ? 0.0 : distanciaMinima;
    }
    
    @Override
    public String getNom() {
        return "Coeficient de Silhouette";
    }
    
    @Override
    public String getInterpretacio() {
        return "Valors entre -1 i 1:\n" +
               "  S ≈ 1:  Clusters ben separats i compactes (excel·lent)\n" +
               "  S ≈ 0:  Individus propers a fronteres entre clusters (acceptable)\n" +
               "  S < 0:  Molts individus incorrectament assignats (dolent)";
    }
}
