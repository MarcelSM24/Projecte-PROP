package gestio.enquestes.domini.controladors;

import gestio.enquestes.domini.models.clustering.Clustering;
import gestio.enquestes.domini.models.clustering.avaluacio.CoeficientSilhouette;
import gestio.enquestes.domini.models.clustering.avaluacio.IAvaluacioClustering;

/**
 * Classe auxiliar per avaluar la qualitat d'un clustering amb diferents mètriques.
 */
public class CtrlAvaluador {
    
    /**
     * Avalua un clustering amb el Coeficient de Silhouette i actualitza el clustering.
     * 
     * @param clustering Clustering a avaluar
     * @return Coeficient de Silhouette calculat
     */
    public static double avaluarAmbSilhouette(Clustering clustering) {
        CoeficientSilhouette silhouette = new CoeficientSilhouette();
        double coeficient = silhouette.avaluar(clustering);
        clustering.setCoeficientSilhouette(coeficient);
        return coeficient;
    }
    
    /**
     * Avalua un clustering amb una mètrica específica.
     * 
     * @param clustering Clustering a avaluar
     * @param metrica Mètrica a utilitzar
     * @return Valor de la mètrica
     */
    public static double avaluar(Clustering clustering, IAvaluacioClustering metrica) {
        return metrica.avaluar(clustering);
    }
    
    /**
     * Retorna una interpretació textual del coeficient de Silhouette.
     * 
     * @param coeficient Coeficient de Silhouette
     * @return Interpretació textual
     */
    public static String interpretarSilhouette(double coeficient) {
        if (coeficient >= 0.7) {
            return "Excel·lent: Estructura de clusters molt forta";
        } else if (coeficient >= 0.5) {
            return "Bona: Estructura de clusters raonablement bona";
        } else if (coeficient >= 0.25) {
            return "Acceptable: Estructura de clusters feble";
        } else if (coeficient >= 0.0) {
            return "Dolenta: No hi ha estructura de clusters clara";
        } else {
            return "Molt dolenta: Molts individus mal assignats";
        }
    }
}
