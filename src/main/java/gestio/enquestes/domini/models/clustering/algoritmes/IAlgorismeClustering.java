package gestio.enquestes.domini.models.clustering.algoritmes;

import gestio.enquestes.domini.models.RespostaAEnquesta;
import gestio.enquestes.domini.models.clustering.Clustering;
import gestio.enquestes.domini.models.clustering.distancies.IDistancia;

/**
 * Interfície per als algoritmes de clustering.
 */
public interface IAlgorismeClustering {

    /**
     * Executa l'algoritme de clustering.
     *
     * @param RespostaAEnquesta Dades d'entrada (enquestes resoltes)
     * @param k Nombre de clusters desitjat
     * @param funcioDistancia Funció de distància a utilitzar
     * @return Resultat del clustering
     */
    Clustering executar(RespostaAEnquesta RespostaAEnquesta, int k, IDistancia funcioDistancia);

    /**
     * Retorna el nom de l'algoritme.
     */
    String getNom();
}