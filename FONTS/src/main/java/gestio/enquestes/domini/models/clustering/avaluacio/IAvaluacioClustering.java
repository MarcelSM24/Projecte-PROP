
package gestio.enquestes.domini.models.clustering.avaluacio;

import gestio.enquestes.domini.models.clustering.Clustering;

/**
 * Interfície per implementar mètriques d'avaluació de la qualitat d'un clustering.
 * 
 * Les mètriques internes mesuren la qualitat dels clusters basant-se en
 * la cohesió (distàncies dins del cluster) i la separació (distàncies entre clusters).
 * 
 * @author Marcel Sanz Magnusson
 */
public interface IAvaluacioClustering {
    
    /**
     * Calcula la mètrica d'avaluació per al clustering donat.
     * 
     * @param clustering Clustering a avaluar
     * @return Valor de la mètrica (el rang depèn de cada mètrica específica)
     * @throws IllegalArgumentException si el clustering no és vàlid per aquesta mètrica
     */
    double avaluar(Clustering clustering);
    
}
