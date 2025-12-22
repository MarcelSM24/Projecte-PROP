package gestio.enquestes.domini.models.clustering.distancies;

/**
 * Enumeració dels tipus de distància global suportats.
 * 
 * Defineix quina estratègia d'agregació s'utilitzarà per combinar
 * les distàncies locals de cada atribut en una distància global.
 * 
 * @author Marcel Sanz Magnusson
 */
public enum TipusDistancia {
    /** Agregació tipus Manhattan (suma de diferències absolutes). */
    MANHATTAN,

    /** Agregació tipus Euclidiana (arrel quadrada de la suma de quadrats). */
    EUCLIDIANA
}
