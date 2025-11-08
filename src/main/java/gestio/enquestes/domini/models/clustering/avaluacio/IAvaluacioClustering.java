
package gestio.enquestes.domini.models.clustering.avaluacio;

import gestio.enquestes.domini.models.clustering.Clustering;

/**
 * Interfície per implementar mètriques d'avaluació de la qualitat d'un clustering.
 * 
 * Les mètriques internes mesuren la qualitat dels clusters basant-se en
 * la cohesió (distàncies dins del cluster) i la separació (distàncies entre clusters).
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
    
    /**
     * Retorna el nom de la mètrica.
     * 
     * @return Nom de la mètrica
     */
    String getNom();
    
    /**
     * Retorna una descripció de com interpretar els valors de la mètrica.
     * 
     * @return Descripció de la interpretació
     */
    String getInterpretacio();
}
