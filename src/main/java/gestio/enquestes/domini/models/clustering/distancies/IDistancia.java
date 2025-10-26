package gestio.enquestes.domini.models.clustering.distancies;

import gestio.enquestes.domini.models.clustering.distancies.TipusDistancia;

public interface IDistancia {

    /**
     * Calcula la distància entre dos vectors de respostes.
     *
     * @param vector1 Primer vector
     * @param vector2 Segon vector
     * @param indexIndividu1 Índex del primer individu a enquestesResoltes
     * @param indexIndividu2 Índex del segon individu a enquestesResoltes
     * @return Distància normalitzada [0,1]
     */
    double calcularDistancia(double[] vector1, double[] vector2,
                             int indexIndividu1, int indexIndividu2);

    TipusDistancia getTipus();
}