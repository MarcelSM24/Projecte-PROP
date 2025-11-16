package gestio.enquestes.domini.models.clustering.distancies;

import gestio.enquestes.domini.models.*;
import gestio.enquestes.domini.models.clustering.distancies.agregacions.AgregacioEuclidiana;
import gestio.enquestes.domini.models.clustering.distancies.agregacions.AgregacioManhattan;
import gestio.enquestes.domini.models.clustering.distancies.agregacions.IAgregacioDistancia;
import gestio.enquestes.domini.models.clustering.distancies.distanciesLocals.IDistanciaLocal;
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
     * Utilitza el factory intern per obtenir el calculador adequat.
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
        
        IDistanciaLocal calculador = obtenirCalculadorDistanciaLocalIntern(resposta1);
        if (calculador == null) {
            throw new IllegalArgumentException(
                "No s'ha trobat un calculador de distància per al tipus: " + resposta1.getClass().getName()
            );
        }
        
        return calculador.calcular(resposta1, resposta2);
    }
    
    /**
     * Obté el calculador de distància local adequat per al tipus de resposta donat.
     * Aquest és el mètode intern que centralitza la lògica de selecció del calculador.
     * 
     * @param resposta Resposta per a la qual obtenir el calculador
     * @return Calculador de distància local o null si no n'hi ha cap disponible
     */
    private IDistanciaLocal obtenirCalculadorDistanciaLocalIntern(RespostaAPregunta resposta) {
        if (resposta == null) {
            return null;
        }
        
        if (resposta instanceof RespostaNumerica) {
            return new DistanciaLocalNumerica();
        } else if (resposta instanceof RespostaUnicaOrdenada) {
            return new DistanciaLocalOrdenada();
        } else if (resposta instanceof RespostaUnicaNoOrdenada) {
            return new DistanciaLocalNoOrdenada();
        } else if (resposta instanceof RespostaConjuntsNoOrdenada) {
            return new DistanciaLocalConjunt();
        } else if (resposta instanceof RespostaLliure) {
            return new DistanciaLocalLliure();
        }
        
        return null;
    }

    /**
     * Retorna el tipus de distància que estem utilitzant.
     * 
     * @return Tipus de distància (MANHATTAN o EUCLIDIANA)
     */
    public TipusDistancia getTipus() {
        return tipusDistancia;
    }
    
    /**
     * Obté el calculador de distància local adequat per al tipus de resposta donat.
     * 
     * @param resposta Resposta per a la qual obtenir el calculador
     * @return Calculador de distància local o null si no n'hi ha cap disponible
     */
    public IDistanciaLocal obtenirCalculadorDistanciaLocal(RespostaAPregunta resposta) {
        return obtenirCalculadorDistanciaLocalIntern(resposta);
    }
    
    /**
     * Calcula la distància entre dos individus utilitzant només els seus índexs.
     * Aquest mètode simplifica l'API eliminant la necessitat de passar vectors placeholder.
     * 
     * @param indexIndividu1 Índex del primer individu a la llista de respostes
     * @param indexIndividu2 Índex del segon individu a la llista de respostes
     * @return La distància entre els dos individus (un valor entre 0 i 1)
     * @throws IndexOutOfBoundsException si algun índex és invàlid
     */
    public double calcularDistanciaEntreIndividus(int indexIndividu1, int indexIndividu2) {
        int numIndividus = respostesAEnquesta.size();
        if (indexIndividu1 < 0 || indexIndividu1 >= numIndividus) {
            throw new IndexOutOfBoundsException(
                "Índex invàlid per al primer individu: " + indexIndividu1 + 
                ". Rang vàlid: [0, " + (numIndividus - 1) + "]"
            );
        }
        if (indexIndividu2 < 0 || indexIndividu2 >= numIndividus) {
            throw new IndexOutOfBoundsException(
                "Índex invàlid per al segon individu: " + indexIndividu2 + 
                ". Rang vàlid: [0, " + (numIndividus - 1) + "]"
            );
        }
        
        List<RespostaAPregunta> respostesIndividu1 = respostesAEnquesta.get(indexIndividu1).getRespostes();
        List<RespostaAPregunta> respostesIndividu2 = respostesAEnquesta.get(indexIndividu2).getRespostes();
        
        if (respostesIndividu1.size() != respostesIndividu2.size()) {
            throw new IllegalArgumentException(
                "El nombre de respostes no coincideix entre els dos individus"
            );
        }
        
        int dimensio = respostesIndividu1.size();
        double[] distanciesLocals = new double[dimensio];
        
        // Calcular distància local entre cada parella de respostes
        for (int i = 0; i < dimensio; i++) {
            distanciesLocals[i] = calcularDistanciaLocal(respostesIndividu1.get(i), respostesIndividu2.get(i));
        }
        
        return agregacio.agregar(distanciesLocals);
    }
}