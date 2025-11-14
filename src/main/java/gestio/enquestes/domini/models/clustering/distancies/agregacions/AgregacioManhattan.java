package gestio.enquestes.domini.models.clustering.distancies.agregacions;

import gestio.enquestes.domini.models.clustering.distancies.TipusDistancia;

/**
 * Implementació de l'agregació de distàncies utilitzant la distància Manhattan (L1).
 * 
 * Calcula la mitjana aritmètica de les distàncies locals vàlides.
 * Les distàncies locals amb valor -1.0 (valors faltants) s'ignoren.
 * 
 * @author Marcel Sanz Magnusson
 */
public class AgregacioManhattan implements IAgregacioDistancia {
    
    @Override
    public double agregar(double[] distanciesLocals) {
        double suma = 0.0;
        int comptadorValids = 0;
        
        for (double d : distanciesLocals) {
            if (d >= 0.0) {
                suma += d;
                comptadorValids++;
            }
        }
        
        if (comptadorValids == 0) {
            return 0.0;
        }
        
        return suma / comptadorValids;
    }
    
    @Override
    public TipusDistancia getTipus() {
        return TipusDistancia.MANHATTAN;
    }
}

