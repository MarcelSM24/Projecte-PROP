package gestio.enquestes.domini.models.clustering.algoritmes;

import gestio.enquestes.domini.models.Enquesta;
import gestio.enquestes.domini.models.clustering.distancies.DistanciaHeterogenia;

import java.util.List;

/**
 * Interfície per als mètodes d'inicialització d'algorismes de clustering basats en K-means.
 * 
 * Aquesta interfície proporciona mètodes per inicialitzar els representants inicials
 * (centroides o medoids) dels clusters. Retorna índexs d'individus que poden ser
 * utilitzats com a punt de partida per a diferents algorismes:
 * - K-means: els índexs es converteixen en centroides inicials
 * - K-medoids: els índexs es fan servir directament com a medoids inicials
 * 
 * @author Marcel Sanz Magnusson
 */
public interface IInicialitzacioKMeans {

    /**
     * Inicialitza els índexs d'individus que serviràn com a representants inicials
     * dels k clusters. Aquests índexs poden ser utilitzats per crear tant
     * centroides (per K-means) com medoids (per K-medoids).
     *
     * @param enquesta Enquesta amb les dades
     * @param k Nombre de clusters
     * @param funcioDistancia Funció de distància a utilitzar
     * @return Llista d'índexs d'individus inicials (ha de contenir exactament k elements)
     */
    List<Integer> inicialitzarIndexInicials(Enquesta enquesta, int k, DistanciaHeterogenia funcioDistancia);

}

