package gestio.enquestes.domini.models.clustering.algoritmes;

import gestio.enquestes.domini.models.clustering.Clustering;
import gestio.enquestes.domini.models.clustering.distancies.IDistancia;

/**
 * Interfície per implementar algoritmes de clustering.
 * 
 * Permet implementar diferents algoritmes (k-means, k-means++, etc.)
 * sense modificar el codi existent (principi Open/Closed).
 */
public interface IAlgorismeClustering {
    
    /**
     * Executa l'algoritme de clustering sobre les dades proporcionades.
     * 
     * @param dades Matriu de dades (M x N) on M és el nombre d'individus i N el nombre de variables
     * @param k Nombre de clusters a generar
     * @param funcioDistancia Funció de distància a utilitzar
     * @return Resultat del clustering
     * @throws IllegalArgumentException si els paràmetres no són vàlids
     */
    Clustering executar(double[][] dades, int k, IDistancia funcioDistancia);
    
    /**
     * Retorna el nom de l'algoritme.
     * 
     * @return Nom de l'algoritme
     */
    String getNom();
}
