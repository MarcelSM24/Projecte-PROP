package gestio.enquestes.domini.models.clustering.distancies;

/**
 * Implementació de la distància Euclidiana (L2) normalitzada.
 * 
 * La distància es calcula com l'arrel quadrada de la mitjana
 * dels quadrats de les diferències entre components:
 * 
 * D(Xi, Xj) = sqrt(Σ(Xi_k - Xj_k)² / N)
 * 
 * On N és el nombre de components del vector.
 */
public class DistanciaEuclidiana implements IDistancia {
    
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
        
        double sumQuadrats = 0.0;
        for (int i = 0; i < vector1.length; i++) {
            double diferencia = vector1[i] - vector2[i];
            sumQuadrats += diferencia * diferencia;
        }
        
        return Math.sqrt(sumQuadrats / vector1.length);
    }
    
    @Override
    public TipusDistancia getTipus() {
        return TipusDistancia.EUCLIDIANA;
    }
}
