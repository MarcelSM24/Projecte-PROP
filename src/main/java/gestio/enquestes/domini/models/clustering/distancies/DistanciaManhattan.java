package gestio.enquestes.domini.models.clustering.distancies;

/**
 * Implementació simple de la distància Manhattan (L1) normalitzada.
 *
 * Aquesta classe és una versió simplificada que només treballa amb vectors
 * de doubles ja normalitzats. Per clustering real d'enquestes, utilitzeu
 * DistanciaHeterogenia amb TipusDistancia.MANHATTAN.
 */
public class DistanciaManhattan implements IDistancia {

    @Override
    public double calcularDistancia(double[] vector1, double[] vector2,
                                    int indexIndividu1, int indexIndividu2) {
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