package gestio.enquestes.domini.models.clustering.algoritmes;

import gestio.enquestes.domini.models.Enquesta;
import gestio.enquestes.domini.models.clustering.Clustering;
import gestio.enquestes.domini.models.clustering.distancies.DistanciaHeterogenia;

/**
 * Interfície per als algoritmes de clustering.
 * 
 * @author Marcel Sanz Magnusson
 */
public interface IAlgorismeClustering {

    /**
     * Executa l'algoritme de clustering.
     *
     * @param enquesta Dades d'entrada (enquesta amb respostes)
     * @param k Nombre de clusters desitjat
     * @param funcioDistancia Funció de distància a utilitzar
     * @return Resultat del clustering
     */
    Clustering executar(Enquesta enquesta, int k, DistanciaHeterogenia funcioDistancia);

}