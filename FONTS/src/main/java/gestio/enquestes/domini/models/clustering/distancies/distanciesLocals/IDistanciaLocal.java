package gestio.enquestes.domini.models.clustering.distancies.distanciesLocals;

import gestio.enquestes.domini.models.RespostaAPregunta;

/**
 * Interfície per al càlcul de distàncies locals entre dues respostes del mateix tipus.
 * 
 * Cada implementació calcula la distància normalitzada [0,1] entre dues respostes
 * d'un mateix tipus de pregunta. Retorna -1.0 per indicar valors faltants que
 * s'han d'ignorar a l'agregació.
 * 
 * @author Marcel Sanz Magnusson
 */
public interface IDistanciaLocal {
    
    /**
     * Calcula la distància normalitzada entre dues respostes del mateix tipus.
     * 
     * @param resposta1 Primera resposta
     * @param resposta2 Segona resposta
     * @return Distància normalitzada [0,1], o -1.0 si alguna resposta és null/faltant
     */
    double calcular(RespostaAPregunta resposta1, RespostaAPregunta resposta2);
    
    /**
     * Indica si aquesta implementació pot processar el tipus de resposta donat.
     * 
     * @param resposta Resposta a verificar
     * @return true si aquesta implementació pot processar aquest tipus de resposta
     */
    boolean potProcessar(RespostaAPregunta resposta);
}

