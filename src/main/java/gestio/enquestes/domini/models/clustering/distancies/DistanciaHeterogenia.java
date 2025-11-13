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
        // Validacions bàsiques
        if (tipusAgregacio == null) {
            throw new IllegalArgumentException("El tipus d'agregació no pot ser null");
        }
        if (respostesAEnquesta == null || respostesAEnquesta.isEmpty()) {
            throw new IllegalArgumentException("Les enquestes resoltes no poden ser null o buides");
        }

        // Guardem el tipus de distància
        this.tipusDistancia = tipusAgregacio;
        
        // Creem l'objecte d'agregació segons el tipus que ens han passat
        if (tipusAgregacio == TipusDistancia.MANHATTAN) {
            this.agregacio = new AgregacioManhattan();
        } else {
            // Si no és Manhattan, aleshores és Euclidiana
            this.agregacio = new AgregacioEuclidiana();
        }
        
        this.respostesAEnquesta = respostesAEnquesta;
    }

    /**
     * Calcula la distància entre dos individus.
     * 
     * @param vector1 Primer vector (no s'utilitza realment, però cal per la signatura)
     * @param vector2 Segon vector (no s'utilitza realment, però cal per la signatura)
     * @param indexIndividu1 Índex del primer individu a la llista de respostes
     * @param indexIndividu2 Índex del segon individu a la llista de respostes
     * @return La distància entre els dos individus (un valor entre 0 i 1)
     */
    public double calcularDistancia(double[] vector1, double[] vector2, int indexIndividu1, int indexIndividu2) {
        // Comprovem que els vectors tinguin la mateixa mida
        if (vector1.length != vector2.length) {
            throw new IllegalArgumentException("Els vectors han de tenir la mateixa dimensió.");
        }

        // Comprovem que la mida dels vectors coincideixi amb el nombre de preguntes
        if (vector1.length != respostesAEnquesta.get(indexIndividu1).getRespostes().size()) {
            throw new IllegalArgumentException("La dimensió dels vectors no coincideix amb el nombre de preguntes resoltes.");
        }

        // Array on guardarem les distàncies locals (una per cada pregunta)
        double[] distanciesLocals = new double[vector1.length];
        
        // Agafem les respostes dels dos individus
        List<RespostaAPregunta> respostesIndividu1 = respostesAEnquesta.get(indexIndividu1).getRespostes();
        List<RespostaAPregunta> respostesIndividu2 = respostesAEnquesta.get(indexIndividu2).getRespostes();

        // Per cada pregunta, calculem la distància local
        for (int i = 0; i < vector1.length; i++) {
            distanciesLocals[i] = calcularDistanciaLocal(respostesIndividu1.get(i), respostesIndividu2.get(i));
        }

        // Finalment, agreguem totes les distàncies locals en una sola distància global
        return agregacio.agregar(distanciesLocals);
    }

    /**
     * Calcula la distància local entre dues respostes del mateix tipus.
     * 
     * @param resposta1 Primera resposta
     * @param resposta2 Segona resposta
     * @return Distància entre 0 i 1, o -1 si alguna resposta és null (per indicar que s'ha d'ignorar)
     */
    private double calcularDistanciaLocal(RespostaAPregunta resposta1, RespostaAPregunta resposta2) {
        // Si alguna resposta és null, retornem -1 per indicar que s'ha d'ignorar
        if (resposta1 == null || resposta2 == null) {
            return -1.0;
        }
        
        // Depenent del tipus de resposta, utilitzem un calculador diferent
        // Comprovem quin tipus és fent servir instanceof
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
            // Si no és cap dels tipus que coneixem, llencem una excepció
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