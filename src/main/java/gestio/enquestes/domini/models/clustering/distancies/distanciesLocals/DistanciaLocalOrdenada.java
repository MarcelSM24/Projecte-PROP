package gestio.enquestes.domini.models.clustering.distancies.distanciesLocals;

import gestio.enquestes.domini.models.RespostaAPregunta;
import gestio.enquestes.domini.models.RespostaUnicaOrdenada;

/**
 * Calcula la distància entre dues respostes d'una pregunta ordenada (ex: escala Likert).
 * La distància es basa en la diferència de posicions normalitzada pel nombre d'opcions.
 * 
 * @author Marcel Sanz Magnusson
 */
public class DistanciaLocalOrdenada implements IDistanciaLocal {
    
    @Override
    public double calcular(RespostaAPregunta resposta1, RespostaAPregunta resposta2) {
        if (resposta1 == null || resposta2 == null) {
            return -1.0;
        }
        
        RespostaUnicaOrdenada r1 = (RespostaUnicaOrdenada) resposta1;
        RespostaUnicaOrdenada r2 = (RespostaUnicaOrdenada) resposta2;
        
        int pos1 = r1.getOpcioEscollida();
        int pos2 = r2.getOpcioEscollida();
        int numModalitats = r1.getNumOpcions();
        
        if (numModalitats <= 1) {
            return 0.0;
        }
        
        return Math.abs(pos1 - pos2) / (double) (numModalitats - 1);
    }
    
    @Override
    public double convertirANumero(RespostaAPregunta resposta) {
        if (resposta == null) {
            return 0.0;
        }
        
        RespostaUnicaOrdenada rOrd = (RespostaUnicaOrdenada) resposta;
        int opcio = rOrd.getOpcioEscollida();
        int numOpcions = rOrd.getNumOpcions();
        
        if (numOpcions <= 1) {
            return 0.0;
        }
        
        // Normalitzar índex entre 0 i 1
        return opcio / (double) (numOpcions - 1);
    }
    
    @Override
    public boolean potProcessar(RespostaAPregunta resposta) {
        return resposta instanceof RespostaUnicaOrdenada;
    }
}

