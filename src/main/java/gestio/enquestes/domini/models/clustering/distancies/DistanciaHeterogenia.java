package gestio.enquestes.domini.models.clustering.distancies;

import gestio.enquestes.domini.models.*;
import gestio.enquestes.domini.models.clustering.distancies.agregacions.AgregacioEuclidiana;
import gestio.enquestes.domini.models.clustering.distancies.agregacions.AgregacioManhattan;
import gestio.enquestes.domini.models.clustering.distancies.agregacions.IAgregacioDistancia;

import java.util.List;

/**
 * Calcula la distància entre dos individus basant-se en les seves respostes a
 * l'enquesta.
 * 
 * Aquesta classe gestiona la heterogeneïtat de les dades, calculant distàncies
 * locals
 * per a cada tipus de pregunta (numèrica, categòrica, text, etc.) i
 * agregant-les
 * en una distància global (Euclidiana o Manhattan).
 * 
 * @author Marcel Sanz Magnusson
 */
public class DistanciaHeterogenia {

    /** Estratègia d'agregació de distàncies (Euclidiana o Manhattan). */
    private IAgregacioDistancia estrategiaAgregacio;

    /** Referència a les respostes de l'enquesta. */
    private List<RespostaAEnquesta> respostesAEnquesta;

    /** Tipus de distància global configurada. */
    private TipusDistancia tipusDistanciaGlobal;

    /** Enquesta associada per obtenir informació de les preguntes. */
    private Enquesta enquesta;

    /**
     * Constructor principal.
     *
     * @param tipusDistanciaGlobal Tipus d'agregació a utilitzar (EUCLIDIANA o
     *                             MANHATTAN).
     * @param enquesta             Enquesta context.
     * @throws IllegalArgumentException si els paràmetres són nuls.
     */
    public DistanciaHeterogenia(TipusDistancia tipusDistanciaGlobal, Enquesta enquesta) {
        if (tipusDistanciaGlobal == null) {
            throw new IllegalArgumentException("El tipus de distància global no pot ser null.");
        }
        if (enquesta == null) {
            throw new IllegalArgumentException("L'enquesta no pot ser null.");
        }

        this.tipusDistanciaGlobal = tipusDistanciaGlobal;
        this.enquesta = enquesta;
        this.respostesAEnquesta = enquesta.getRespostes();

        if (tipusDistanciaGlobal == TipusDistancia.EUCLIDIANA) {
            this.estrategiaAgregacio = new AgregacioEuclidiana();
        } else {
            this.estrategiaAgregacio = new AgregacioManhattan();
        }
    }

    /**
     * Calcula la distància entre dos vectors de característiques.
     * 
     * @param vector1        Valors del primer individu.
     * @param vector2        Valors del segon individu.
     * @param indexIndividu1 Índex del primer individu (per context de preguntes).
     * @param indexIndividu2 Índex del segon individu (per context de preguntes).
     * @return Valor de distància normalitzat [0, 1].
     * @throws IllegalArgumentException si les dimensions no coincideixen.
     */
    public double calcularDistancia(double[] vector1, double[] vector2, int indexIndividu1, int indexIndividu2) {
        if (vector1.length != vector2.length) {
            throw new IllegalArgumentException("Els vectors han de tenir la mateixa dimensió.");
        }
        if (vector1.length != respostesAEnquesta.get(indexIndividu1).getRespostes().size()) {
            throw new IllegalArgumentException(
                    "La dimensió dels vectors no coincideix amb el nombre de preguntes resoltes.");
        }

        double[] distanciesLocals = new double[vector1.length];

        List<RespostaAPregunta> respostesIndividu1 = respostesAEnquesta.get(indexIndividu1).getRespostes();
        List<RespostaAPregunta> respostesIndividu2 = respostesAEnquesta.get(indexIndividu2).getRespostes();

        for (int i = 0; i < vector1.length; i++) {
            distanciesLocals[i] = calcularDistanciaLocal(respostesIndividu1.get(i), respostesIndividu2.get(i), i);
        }

        return estrategiaAgregacio.agregar(distanciesLocals);
    }

    /**
     * Obté el tipus de distància configurat.
     * 
     * @return L'enum TipusDistancia corresponent.
     */
    public TipusDistancia getTipus() {
        return tipusDistanciaGlobal;
    }

    /**
     * Calcula la distància entre dos individus identificats pel seu índex.
     * 
     * @param indexIndividu1 Índex del primer individu.
     * @param indexIndividu2 Índex del segon individu.
     * @return Distància calculada [0, 1].
     * @throws IndexOutOfBoundsException si els índexs estan fora de rang.
     */
    public double calcularDistanciaEntreIndividus(int indexIndividu1, int indexIndividu2) {
        int numIndividus = respostesAEnquesta.size();
        if (indexIndividu1 < 0 || indexIndividu1 >= numIndividus) {
            throw new IndexOutOfBoundsException(
                    "Índex invàlid per al primer individu: " + indexIndividu1 +
                            ". Rang vàlid: [0, " + (numIndividus - 1) + "]");
        }
        if (indexIndividu2 < 0 || indexIndividu2 >= numIndividus) {
            throw new IndexOutOfBoundsException(
                    "Índex invàlid per al segon individu: " + indexIndividu2 +
                            ". Rang vàlid: [0, " + (numIndividus - 1) + "]");
        }

        List<RespostaAPregunta> respostesIndividu1 = respostesAEnquesta.get(indexIndividu1).getRespostes();
        List<RespostaAPregunta> respostesIndividu2 = respostesAEnquesta.get(indexIndividu2).getRespostes();

        if (respostesIndividu1.size() != respostesIndividu2.size()) {
            throw new IllegalArgumentException(
                    "El nombre de respostes no coincideix entre els dos individus");
        }

        int dimensio = respostesIndividu1.size();
        double[] distanciesLocals = new double[dimensio];

        for (int i = 0; i < dimensio; i++) {
            distanciesLocals[i] = calcularDistanciaLocal(respostesIndividu1.get(i), respostesIndividu2.get(i), i);
        }

        return estrategiaAgregacio.agregar(distanciesLocals);
    }

    /**
     * Calcula la distància local entre dues respostes a una mateixa pregunta.
     * Delega a la lògica específica de cada tipus de pregunta.
     * 
     * @param r1            Primera resposta.
     * @param r2            Segona resposta.
     * @param indexPregunta Índex de la pregunta a l'enquesta.
     * @return Distància local [0, 1].
     */
    private double calcularDistanciaLocal(RespostaAPregunta r1, RespostaAPregunta r2, int indexPregunta) {
        List<Pregunta> preguntes = enquesta.getPreguntes();
        if (indexPregunta < 0 || indexPregunta >= preguntes.size()) {
            return -1.0;
        }

        Pregunta pregunta = preguntes.get(indexPregunta);
        return pregunta.calcularDistancia(r1, r2);
    }

    /**
     * Calcula la distància entre un centroide i un individu real.
     * 
     * @param centroide     Llista de respostes del centroide.
     * @param indexIndividu Índex de l'individu a comparar.
     * @return Distància calculada.
     */
    public double calcularDistanciaACentroide(List<RespostaAPregunta> centroide, int indexIndividu) {
        int numIndividus = respostesAEnquesta.size();
        if (indexIndividu < 0 || indexIndividu >= numIndividus) {
            throw new IndexOutOfBoundsException("Índex invàlid: " + indexIndividu);
        }

        List<RespostaAPregunta> respostesIndividu = respostesAEnquesta.get(indexIndividu).getRespostes();

        if (centroide.size() != respostesIndividu.size()) {
            throw new IllegalArgumentException("La dimensió del centroide no coincideix amb el nombre de preguntes.");
        }

        double[] distanciesLocals = new double[centroide.size()];

        for (int i = 0; i < centroide.size(); i++) {
            RespostaAPregunta rCentroide = centroide.get(i);
            RespostaAPregunta rIndividu = respostesIndividu.get(i);

            distanciesLocals[i] = calcularDistanciaLocal(rCentroide, rIndividu, i);
        }

        return estrategiaAgregacio.agregar(distanciesLocals);
    }

    /**
     * Calcula la distància entre dos centroides (o punts sintètics).
     * 
     * @param c1 Valors del primer centroide.
     * @param c2 Valors del segon centroide.
     * @return Distància calculada.
     */
    public double calcularDistanciaEntreCentroides(List<RespostaAPregunta> c1, List<RespostaAPregunta> c2) {
        if (c1.size() != c2.size()) {
            throw new IllegalArgumentException("Els centroides han de tenir la mateixa dimensió");
        }

        double[] distanciesLocals = new double[c1.size()];

        for (int i = 0; i < c1.size(); i++) {
            RespostaAPregunta r1 = c1.get(i);
            RespostaAPregunta r2 = c2.get(i);

            distanciesLocals[i] = calcularDistanciaLocal(r1, r2, i);
        }

        return estrategiaAgregacio.agregar(distanciesLocals);
    }
}