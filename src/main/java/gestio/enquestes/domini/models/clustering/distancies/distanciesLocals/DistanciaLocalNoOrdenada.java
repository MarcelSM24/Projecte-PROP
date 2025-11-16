package gestio.enquestes.domini.models.clustering.distancies.distanciesLocals;

import gestio.enquestes.domini.models.RespostaAPregunta;
import gestio.enquestes.domini.models.RespostaUnicaNoOrdenada;

/**
 * Calcula la distància entre dues respostes d'una pregunta no ordenada.
 * Retorna 0.0 si són iguals, 1.0 si són diferents.
 * 
 * @author Marcel Sanz Magnusson
 */
public class DistanciaLocalNoOrdenada implements IDistanciaLocal {
    
    @Override
    public double calcular(RespostaAPregunta resposta1, RespostaAPregunta resposta2) {
        if (resposta1 == null && resposta2 == null) {
            return -1.0;
        }
        if (resposta1 == null || resposta2 == null) {
            return -1.0;
        }
        
        RespostaUnicaNoOrdenada r1 = (RespostaUnicaNoOrdenada) resposta1;
        RespostaUnicaNoOrdenada r2 = (RespostaUnicaNoOrdenada) resposta2;
        
        if (r1.getOpcioEscollida() == r2.getOpcioEscollida()) {
            return 0.0;
        }
        
        return 1.0;
    }
    
    @Override
    public double convertirANumero(RespostaAPregunta resposta) {
        if (resposta == null) {
            return 0.0;
        }
        
        RespostaUnicaNoOrdenada rNoOrd = (RespostaUnicaNoOrdenada) resposta;
        // Per a preguntes no ordenades, utilitzem l'índex com a valor numèric
        // Necessitem el nombre d'opcions de la pregunta, però no el tenim aquí
        // Per tant, retornem l'índex directament (serà normalitzat a nivell superior si cal)
        return rNoOrd.getOpcioEscollida();
    }
    
    @Override
    public boolean potProcessar(RespostaAPregunta resposta) {
        return resposta instanceof RespostaUnicaNoOrdenada;
    }
}

