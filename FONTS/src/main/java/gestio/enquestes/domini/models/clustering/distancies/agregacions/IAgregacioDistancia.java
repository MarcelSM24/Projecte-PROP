package gestio.enquestes.domini.models.clustering.distancies.agregacions;

import gestio.enquestes.domini.models.clustering.distancies.TipusDistancia;

/**
 * Interfície per a l'agregació de distàncies locals en una distància global.
 * 
 * Les classes que implementen aquesta interfície defineixen com s'agreguen
 * les distàncies locals (per pregunta) en una única distància global entre
 * dos individus.
 * 
 * @author Marcel Sanz Magnusson
 */
public interface IAgregacioDistancia {
    
    /**
     * Agrega un array de distàncies locals en una única distància global.
     * 
     * Les distàncies locals amb valor -1.0 s'ignoren (representen valors
     * faltants o no vàlids).
     * 
     * @param distanciesLocals Array de distàncies locals per cada pregunta
     * @return Distància global agregada normalitzada [0,1]
     */
    double agregar(double[] distanciesLocals);
    
    /**
     * Retorna el tipus de distància que implementa aquesta agregació.
     * 
     * @return Tipus de distància
     */
    TipusDistancia getTipus();
}

