package gestio.enquestes.domini.models.clustering.distancies.agregacions;

import gestio.enquestes.domini.models.clustering.distancies.TipusDistancia;

/**
 * Implementació de l'agregació de distàncies utilitzant la distància Euclidiana (L2).
 * 
 * Calcula l'arrel quadrada de la mitjana dels quadrats de les distàncies locals vàlides.
 * Les distàncies locals amb valor -1.0 (valors faltants) s'ignoren.
 * 
 * @author Marcel Sanz Magnusson
 */
public class AgregacioEuclidiana implements IAgregacioDistancia {
    
    @Override
    public double agregar(double[] distanciesLocals) {
        double sumQuadrats = 0.0;
        int comptadorValids = 0;
        
        for (double d : distanciesLocals) {
            if (d >= 0.0) {
                sumQuadrats += d * d;
                comptadorValids++;
            }
        }
        
        if (comptadorValids == 0) {
            return 0.0;
        }
        
        return Math.sqrt(sumQuadrats / comptadorValids);
    }
    
    @Override
    public TipusDistancia getTipus() {
        return TipusDistancia.EUCLIDIANA;
    }
}

