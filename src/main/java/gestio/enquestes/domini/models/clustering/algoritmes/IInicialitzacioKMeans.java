package gestio.enquestes.domini.models.clustering.algoritmes;

import gestio.enquestes.domini.models.Enquesta;
import gestio.enquestes.domini.models.clustering.distancies.DistanciaHeterogenia;

import java.util.List;

/**
 * Interfície per als mètodes d'inicialització de medoids en K-means.
 *
 * <p>Aquesta interfície permet definir diferents estratègies d'inicialització
 * dels medoids inicials en l'algoritme K-means, fent el codi més modular i extensible.</p>
 */
public interface IInicialitzacioKMeans {

    /**
     * Inicialitza els medoids (índexs d'individus) per als k clusters.
     *
     * @param enquesta Enquesta amb les dades
     * @param k Nombre de clusters
     * @param funcioDistancia Funció de distància a utilitzar
     * @return Llista d'índexs dels medoids inicials (ha de contenir exactament k elements)
     */
    List<Integer> inicialitzarMedoids(Enquesta enquesta, int k, DistanciaHeterogenia funcioDistancia);

    /**
     * Retorna el nom de l'estratègia d'inicialització.
     *
     * @return Nom descriptiu de l'inicialització
     */
    String getNom();
}

