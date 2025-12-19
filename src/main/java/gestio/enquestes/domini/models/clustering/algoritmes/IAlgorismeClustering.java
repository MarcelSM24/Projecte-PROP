package gestio.enquestes.domini.models.clustering.algoritmes;

import gestio.enquestes.domini.models.Enquesta;
import gestio.enquestes.domini.models.clustering.Clustering;
import gestio.enquestes.domini.models.clustering.distancies.DistanciaHeterogenia;

/**
 * Interfície comuna per a tots els algoritmes de clustering.
 * 
 * Defineix el contracte que han de seguir les implementacions d'algoritmes
 * per poder ser executats de manera uniforme des del controlador.
 * 
 * @author Marcel Sanz Magnusson
 */
public interface IAlgorismeClustering {

    /**
     * Executa l'algoritme de clustering sobre un conjunt de dades.
     *
     * @param enquesta        Enquesta que conté les respostes a processar.
     * @param k               Nombre de clústers desitjat.
     * @param funcioDistancia Funció per calcular la similitud entre individus.
     * @return Un objecte Clustering amb els resultats de l'execució.
     */
    Clustering executar(Enquesta enquesta, int k, DistanciaHeterogenia funcioDistancia);

}