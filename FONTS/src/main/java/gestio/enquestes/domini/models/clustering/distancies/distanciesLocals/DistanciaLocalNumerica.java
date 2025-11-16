package gestio.enquestes.domini.models.clustering.distancies.distanciesLocals;

import gestio.enquestes.domini.models.RespostaAPregunta;
import gestio.enquestes.domini.models.RespostaNumerica;

/**
 * Calcula la distància entre dues respostes numèriques normalitzada pel rang.
 * 
 * @author Marcel Sanz Magnusson
 */
public class DistanciaLocalNumerica implements IDistanciaLocal {
    
    @Override
    public double calcular(RespostaAPregunta resposta1, RespostaAPregunta resposta2) {
        if (resposta1 == null || resposta2 == null) {
            return -1.0;
        }
        
        RespostaNumerica r1 = (RespostaNumerica) resposta1;
        RespostaNumerica r2 = (RespostaNumerica) resposta2;
        
        int valor1 = r1.getValorEscollit();
        int valor2 = r2.getValorEscollit();
        int valorMin = r1.getMin();
        int valorMax = r1.getMax();
        
        if (valorMax == valorMin) {
            return 0.0;
        }
        
        return Math.abs(valor1 - valor2) / (double) (valorMax - valorMin);
    }
    
    @Override
    public boolean potProcessar(RespostaAPregunta resposta) {
        return resposta instanceof RespostaNumerica;
    }
}

