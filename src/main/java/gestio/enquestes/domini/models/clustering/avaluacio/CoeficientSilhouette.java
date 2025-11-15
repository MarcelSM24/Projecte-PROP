package gestio.enquestes.domini.models.clustering.avaluacio;

import gestio.enquestes.domini.models.clustering.Cluster;
import gestio.enquestes.domini.models.clustering.Clustering;
import gestio.enquestes.domini.models.clustering.distancies.DistanciaHeterogenia;

import java.util.List;

/**
 * Implementació del Coeficient de Silhouette per avaluar la qualitat d'un clustering.
 * 
 * El coeficient de Silhouette mesura com de similar és cada individu als membres
 * del seu propi cluster en comparació amb els individus d'altres clusters.
 * 
 * Interpretació:
 * - S ≈ 1: Clusters ben separats i compactes (excel·lent)
 * - S ≈ 0: Individus propers a les fronteres entre clusters (acceptable)
 * - S ≈ -1: Molts individus incorrectament assignats (dolent)
 * 
 * @author Marcel Sanz Magnusson
 */
public class CoeficientSilhouette implements IAvaluacioClustering {
    
    @Override
    public double avaluar(Clustering clustering) {
        if (clustering == null) {
            throw new IllegalArgumentException("El clustering no pot ser null");
        }
        
        int numIndividus = clustering.getNumIndividus();
        List<Cluster> clusters = clustering.getClusters();
        
        if (clusters.size() <= 1) {
            throw new IllegalArgumentException(
                "El coeficient de Silhouette requereix almenys 2 clusters. Clusters: " + clusters.size()
            );
        }
        
        // Si tots els clusters tenen mida 1, retornar 0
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
        
        // Calcular silhouette per cada individu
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
        
        // Distància mitjana dins del cluster propi
        double cohesio = calcularCohesio(indexIndividu, clusterPropi, clustering);
        
        // Distància mitjana mínima a altres clusters
        double separacio = calcularSeparacio(indexIndividu, clusterPropi, clustering);
        
        // Si el cluster només té 1 element, silhouette = 0
        if (clusterPropi.getMida() == 1) {
            return 0.0;
        }
        
        // S(i) = (b(i) - a(i)) / max{a(i), b(i)}
        double maxim = Math.max(cohesio, separacio);
        
        if (maxim == 0.0) {
            return 0.0;
        }
        
        return (separacio - cohesio) / maxim;
    }
    
    /**
     * Distància mitjana entre l'individu i la resta d'elementsdel seu propi cluster.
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
        DistanciaHeterogenia funcioDistancia = clustering.getFuncioDistancia();
        double[] placeholder = clustering.getVectorIndividu(indexIndividu);
        
        // Distàncies a tots els altres membres del cluster
        for (int indexAltre : membresCluster) {
            if (indexAltre != indexIndividu) {
                double distancia = funcioDistancia.calcularDistancia(
                    placeholder,
                    placeholder,
                    indexIndividu,
                    indexAltre
                );
                sumaDistancies += distancia;
                count++;
            }
        }
        
        //Si hi ha almenys una distància calculada, retornem la mitjana.
        if (count > 0) {
            return sumaDistancies / count;
        } else {
            return 0.0;
        }
    }
    
    /**
     * Distància mitjana mínima entre l'individu i els elements de qualsevol altre cluster.
     * 
     * @param indexIndividu Índex de l'individu
     * @param clusterPropi Cluster al qual pertany l'individu
     * @param clustering Clustering
     * @return Distància mitjana mínima (separació)
     */
    private double calcularSeparacio(int indexIndividu, Cluster clusterPropi, Clustering clustering) {
        List<Cluster> clusters = clustering.getClusters();
        double distanciaMinima = Double.MAX_VALUE;
        DistanciaHeterogenia funcioDistancia = clustering.getFuncioDistancia();
        double[] placeholder = clustering.getVectorIndividu(indexIndividu);
        
        
        for (Cluster altreCluster : clusters) {
            if (altreCluster.getId() == clusterPropi.getId()) {
                continue; // Saltar el cluster propi
            }
            
            // Distàncies a tots els altres membres del cluster
            List<Integer> membresAltreCluster = altreCluster.getIndexsIndividus();
            
            if (membresAltreCluster.isEmpty()) {
                continue;
            }
            
            double sumaDistancies = 0.0;
            
            for (int indexAltre : membresAltreCluster) {
                double distancia = funcioDistancia.calcularDistancia(
                    placeholder,
                    placeholder,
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
        
        //Si no s'ha trobat cap distància mínima, retornem 0.0.
        if (distanciaMinima == Double.MAX_VALUE) {
            return 0.0;
        } else {
            return distanciaMinima;
        }
    }
    
}
