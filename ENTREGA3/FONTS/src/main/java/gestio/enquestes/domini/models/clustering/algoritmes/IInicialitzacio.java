package gestio.enquestes.domini.models.clustering.algoritmes;

import gestio.enquestes.domini.models.Enquesta;
import gestio.enquestes.domini.models.clustering.distancies.DistanciaHeterogenia;

import java.util.List;

/**
 * Interfície per a les estratègies d'inicialització del clustering.
 * 
 * Defineix com es seleccionen els punts inicials (centroides o medoids) abans
 * de començar les iteracions de l'algoritme principal (com K-Means o
 * K-Medoids).
 * La qualitat de la inicialització pot afectar significativament el resultat
 * final.
 * 
 * @author Marcel Sanz Magnusson
 */
public interface IInicialitzacio {

    /**
     * Selecciona un conjunt d'índexs d'individus per utilitzar-los com a punt de
     * partida.
     *
     * @param enquesta        Enquesta amb les dades originals.
     * @param k               Nombre de punts inicials a seleccionar.
     * @param funcioDistancia Funció de distància (necessària per a estratègies com
     *                        K-Means++).
     * @return Llista amb exactament k índexs d'individus seleccionats.
     */
    List<Integer> inicialitzarIndexInicials(Enquesta enquesta, int k, DistanciaHeterogenia funcioDistancia);

}
