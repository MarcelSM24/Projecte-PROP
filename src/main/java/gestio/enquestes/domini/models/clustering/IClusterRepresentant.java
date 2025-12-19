package gestio.enquestes.domini.models.clustering;

import gestio.enquestes.domini.models.RespostaAPregunta;
import gestio.enquestes.domini.models.clustering.distancies.DistanciaHeterogenia;
import java.util.List;

/**
 * Interfície que abstrau el concepte de representant d'un clúster.
 * 
 * Permet tractar de manera uniforme tant els Centroides (punts sintètics
 * calculats)
 * com els Medoids (individus reals seleccionats), facilitant el polimorfisme
 * en els algoritmes i estructures de dades.
 * 
 * @author Marcel Sanz Magnusson
 */
public interface IClusterRepresentant {

    /**
     * Obté la dimensió (nombre de característiques) del representant.
     * 
     * @return Nombre enter representant la dimensió.
     */
    int getDimensio();

    /**
     * Obté l'índex de l'individu associat, en cas de ser un Medoid.
     * 
     * @return L'índex de l'individu si és un Medoid, o null si és un Centroide.
     */
    Integer getIndexIndividu();

    /**
     * Obté els valors concrets del representant en format de respostes.
     * Útil per a la visualització i càlculs amb Centroides.
     * 
     * @return Llista de respostes que defineixen el representant.
     */
    List<RespostaAPregunta> getValors();

    /**
     * Calcula la distància entre aquest representant i un individu qualsevol.
     * 
     * @param indexIndividu   Índex de l'individu amb qui comparar.
     * @param funcioDistancia Funció de distància a utilitzar.
     * @return Valor numèric de la distància.
     */
    double calcularDistancia(int indexIndividu, DistanciaHeterogenia funcioDistancia);
}
