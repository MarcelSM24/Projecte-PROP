package gestio.enquestes.domini.models.clustering.distancies;

/**
 * Interfície per calcular distàncies entre vectors de respostes.
 * 
 * Les implementacions han de calcular la distància global entre dos vectors
 * agregant les distàncies locals de cada component segons el tipus de variable.
 */
public interface IDistancia {
    
    /**
     * Calcula la distància entre dos vectors de respostes.
     * 
     * @param vector1 Primer vector de respostes (array de doubles normalitzats)
     * @param vector2 Segon vector de respostes (array de doubles normalitzats)
     * @return Distància normalitzada en l'interval [0,1]
     * @throws IllegalArgumentException si els vectors no tenen la mateixa dimensió
     */
    double calcularDistancia(double[] vector1, double[] vector2);
    
    /**
     * Retorna el tipus de distància que implementa aquesta classe.
     * 
     * @return El tipus de distància
     */
    TipusDistancia getTipus();
}
