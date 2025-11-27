package gestio.enquestes.domini.models.clustering;

import gestio.enquestes.domini.models.RespostaAPregunta;
import gestio.enquestes.domini.models.clustering.distancies.DistanciaHeterogenia;
import java.util.List;

/**
 * Interfície que representa un punt de referència per a un cluster.
 * 
 * Un representant pot ser:
 * - Un Centroide: punt calculat com a mitjana dels membres
 * - Un Medoid: individu real seleccionat com a representant
 * 
 * @author Marcel Sanz Magnusson
 */
public interface IClusterRepresentant {

    /**
     * Retorna la dimensió del representant (nombre de components).
     * 
     * @return Nombre de coordenades
     */
    int getDimensio();

    /**
     * Retorna l'índex de l'individu si el representant és un medoid.
     * Retorna null si el representant és un centroide (no correspon a cap individu
     * real).
     * 
     * @return Índex de l'individu o null si no aplica
     */
    Integer getIndexIndividu();

    /**
     * Retorna els valors del representant (per a centroides heterogenis).
     * 
     * @return Llista de respostes que formen el representant
     */
    List<RespostaAPregunta> getValors();

    /**
     * Calcula la distància entre aquest representant i un individu.
     * 
     * @param indexIndividu   Índex de l'individu
     * @param funcioDistancia Funció de distància a utilitzar
     * @return Distància calculada
     */
    double calcularDistancia(int indexIndividu, DistanciaHeterogenia funcioDistancia);
}
