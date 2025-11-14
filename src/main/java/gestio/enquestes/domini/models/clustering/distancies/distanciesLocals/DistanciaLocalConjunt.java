package gestio.enquestes.domini.models.clustering.distancies.distanciesLocals;

import gestio.enquestes.domini.models.RespostaAPregunta;
import gestio.enquestes.domini.models.RespostaConjuntsNoOrdenada;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Calcula la distància entre dues respostes de conjunts utilitzant la distància de Jaccard.
 * Retorna 1 - Jaccard, on Jaccard és la intersecció sobre la unió.
 * 
 * @author Marcel Sanz Magnusson
 */
public class DistanciaLocalConjunt implements IDistanciaLocal {
    
    @Override
    public double calcular(RespostaAPregunta resposta1, RespostaAPregunta resposta2) {
        List<Integer> opcions1 = resposta1 == null ? null : ((RespostaConjuntsNoOrdenada) resposta1).getOpcionsEscollides();
        List<Integer> opcions2 = resposta2 == null ? null : ((RespostaConjuntsNoOrdenada) resposta2).getOpcionsEscollides();
        
        boolean empty1 = opcions1 == null || opcions1.isEmpty();
        boolean empty2 = opcions2 == null || opcions2.isEmpty();
        
        if (empty1 && empty2) {
            return -1.0;
        }
        if (empty1 || empty2) {
            return -1.0;
        }
        
        Set<Integer> set1 = new HashSet<>(opcions1);
        Set<Integer> set2 = new HashSet<>(opcions2);
        
        Set<Integer> intersection = new HashSet<>(set1);
        intersection.retainAll(set2);
        
        Set<Integer> union = new HashSet<>(set1);
        union.addAll(set2);
        
        if (union.isEmpty()) {
            return -1.0;
        }
        
        double jaccard = intersection.size() / (double) union.size();
        return 1.0 - jaccard;
    }
    
    @Override
    public boolean potProcessar(RespostaAPregunta resposta) {
        return resposta instanceof RespostaConjuntsNoOrdenada;
    }
}

