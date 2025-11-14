package gestio.enquestes.domini.models.clustering.distancies;

import gestio.enquestes.domini.models.*;
import gestio.enquestes.domini.models.clustering.distancies.agregacions.AgregacioEuclidiana;
import gestio.enquestes.domini.models.clustering.distancies.agregacions.AgregacioManhattan;
import gestio.enquestes.domini.models.clustering.distancies.agregacions.IAgregacioDistancia;
import gestio.enquestes.domini.models.clustering.distancies.distanciesLocals.DistanciaLocalConjunt;
import gestio.enquestes.domini.models.clustering.distancies.distanciesLocals.DistanciaLocalLliure;
import gestio.enquestes.domini.models.clustering.distancies.distanciesLocals.DistanciaLocalNoOrdenada;
import gestio.enquestes.domini.models.clustering.distancies.distanciesLocals.DistanciaLocalNumerica;
import gestio.enquestes.domini.models.clustering.distancies.distanciesLocals.DistanciaLocalOrdenada;

import java.util.List;

/**
 * Classe per calcular la distància entre dos individus que han respost una enquesta.
 * 
 * Aquesta classe calcula la distància entre dues persones basant-se en les seves respostes.
 * Com que les preguntes poden ser de diferents tipus (numèriques, text, opcions múltiples, etc.),
 * hem de calcular la distància de manera diferent per cada tipus de pregunta.
 * 
 * @author Marcel Sanz Magnusson
 */
public class DistanciaHeterogenia {
    
    // Guardem el tipus d'agregació que volem utilitzar (Manhattan o Euclidiana)
    private IAgregacioDistancia agregacio;
    
    // Llista amb totes les respostes de tots els individus
    private List<RespostaAEnquesta> respostesAEnquesta;
    
    // El tipus de distància que estem utilitzant
    private TipusDistancia tipusDistancia;

    /**
     * Constructor de la classe.
     * 
     * @param tipusAgregacio Tipus de distància global (MANHATTAN o EUCLIDIANA)
     * @param respostesAEnquesta Llista amb totes les respostes de tots els individus
     */
    public DistanciaHeterogenia(TipusDistancia tipusAgregacio, List<RespostaAEnquesta> respostesAEnquesta) {
        if (tipusAgregacio == null) {
            throw new IllegalArgumentException("El tipus d'agregació no pot ser null");
        }
        if (respostesAEnquesta == null || respostesAEnquesta.isEmpty()) {
            throw new IllegalArgumentException("Les enquestes resoltes no poden ser null o buides");
        }

        this.tipusDistancia = tipusAgregacio;
        
        if (tipusAgregacio == TipusDistancia.MANHATTAN) {
            this.agregacio = new AgregacioManhattan();
        } else {
            this.agregacio = new AgregacioEuclidiana();
        }
        
        this.respostesAEnquesta = respostesAEnquesta;
    }

    /**
     * Calcula la distància entre dos individus.
     * 
     * @param vector1 Primer vector 
     * @param vector2 Segon vector 
     * @param indexIndividu1 Índex del primer individu a la llista de respostes
     * @param indexIndividu2 Índex del segon individu a la llista de respostes
     * @return La distància entre els dos individus (un valor entre 0 i 1)
     */
    public double calcularDistancia(double[] vector1, double[] vector2, int indexIndividu1, int indexIndividu2) {
        if (vector1.length != vector2.length) {
            throw new IllegalArgumentException("Els vectors han de tenir la mateixa dimensió.");
        }
        if (vector1.length != respostesAEnquesta.get(indexIndividu1).getRespostes().size()) {
            throw new IllegalArgumentException("La dimensió dels vectors no coincideix amb el nombre de preguntes resoltes.");
        }

        double[] distanciesLocals = new double[vector1.length];
        
        List<RespostaAPregunta> respostesIndividu1 = respostesAEnquesta.get(indexIndividu1).getRespostes();
        List<RespostaAPregunta> respostesIndividu2 = respostesAEnquesta.get(indexIndividu2).getRespostes();

        // Distancia Local entre respostes
        for (int i = 0; i < vector1.length; i++) {
            distanciesLocals[i] = calcularDistanciaLocal(respostesIndividu1.get(i), respostesIndividu2.get(i));
        }

        return agregacio.agregar(distanciesLocals);
    }

    /**
     * Calcula la distància local entre dues respostes del mateix tipus.
     * 
     * @param resposta1 Primera resposta
     * @param resposta2 Segona resposta
     * @return Distància entre 0 i 1, o -1 si alguna resposta és null (per indicar que s'ha d'ignorar)
     */
    //TODO: si dues respostes son null, la distancia local entre respostes ha de ser 0
    private double calcularDistanciaLocal(RespostaAPregunta resposta1, RespostaAPregunta resposta2) {
        if (resposta1 == null || resposta2 == null) {
            return -1.0;
        }
        if (resposta1 instanceof RespostaNumerica) {
            DistanciaLocalNumerica calculador = new DistanciaLocalNumerica();
            return calculador.calcular(resposta1, resposta2);
        } else if (resposta1 instanceof RespostaUnicaOrdenada) {
            DistanciaLocalOrdenada calculador = new DistanciaLocalOrdenada();
            return calculador.calcular(resposta1, resposta2);
        } else if (resposta1 instanceof RespostaUnicaNoOrdenada) {
            DistanciaLocalNoOrdenada calculador = new DistanciaLocalNoOrdenada();
            return calculador.calcular(resposta1, resposta2);
        } else if (resposta1 instanceof RespostaConjuntsNoOrdenada) {
            DistanciaLocalConjunt calculador = new DistanciaLocalConjunt();
            return calculador.calcular(resposta1, resposta2);
        } else if (resposta1 instanceof RespostaLliure) {
            DistanciaLocalLliure calculador = new DistanciaLocalLliure();
            return calculador.calcular(resposta1, resposta2);
        } else {
            throw new IllegalArgumentException(
                    "No s'ha trobat un calculador de distància per al tipus: " + resposta1.getClass().getName()
            );
        }
    }

    /**
     * Retorna el tipus de distància que estem utilitzant.
     * 
     * @return Tipus de distància (MANHATTAN o EUCLIDIANA)
     */
    public TipusDistancia getTipus() {
        return tipusDistancia;
    }
}