
package gestio.enquestes.domini.models.clustering.distancies;

/**
 * Implementació de la distància Manhattan (L1) normalitzada.
 * 
 * La distància es calcula com la mitjana de les diferències absolutes
 * entre cada component dels vectors:
 * 
 * D(Xi, Xj) = Σ(|Xi_k - Xj_k|) / N
 * 
 * On N és el nombre de components del vector.
 */
public class DistanciaManhattan implements IDistancia {
    
    @Override
    public double calcularDistancia(double[] vector1, double[] vector2) {
        if (vector1.length != vector2.length) {
            throw new IllegalArgumentException(
                "Els vectors han de tenir la mateixa dimensió. " +
                "Vector1: " + vector1.length + ", Vector2: " + vector2.length
            );
        }
        
        if (vector1.length == 0) {
            return 0.0;
        }
        
        double suma = 0.0;
        for (int i = 0; i < vector1.length; i++) {
            suma += Math.abs(vector1[i] - vector2[i]);
        }
        
        return suma / vector1.length;
    }
    
    @Override
    public TipusDistancia getTipus() {
        return TipusDistancia.MANHATTAN;
    }
}
