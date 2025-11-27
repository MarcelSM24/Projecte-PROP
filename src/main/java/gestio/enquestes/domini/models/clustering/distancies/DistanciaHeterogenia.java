package gestio.enquestes.domini.models.clustering.distancies;

import gestio.enquestes.domini.models.*;
import gestio.enquestes.domini.models.clustering.distancies.agregacions.AgregacioEuclidiana;
import gestio.enquestes.domini.models.clustering.distancies.agregacions.AgregacioManhattan;
import gestio.enquestes.domini.models.clustering.distancies.agregacions.IAgregacioDistancia;

import java.util.List;

/**
 * Classe per calcular la distància entre dos individus que han respost una
 * enquesta.
 * 
 * Aquesta classe calcula la distància entre dues persones basant-se en les
 * seves respostes.
 * Com que les preguntes poden ser de diferents tipus (numèriques, text, opcions
 * múltiples, etc.),
 * hem de calcular la distància de manera diferent per cada tipus de pregunta.
 * 
 * @author Marcel Sanz Magnusson
 */
public class DistanciaHeterogenia {

    private IAgregacioDistancia estrategiaAgregacio;
    /** Agregació de distàncies */

    private List<RespostaAEnquesta> respostesAEnquesta;
    /** Llista de respostes de tots els individus */

    private TipusDistancia tipusDistanciaGlobal;
    private Enquesta enquesta;

    /**
     * Constructor de la classe DistanciaHeterogenia.
     *
     * @param tipusDistanciaGlobal Tipus d'agregació global (Euclidiana o
     *                             Manhattan).
     * @param enquesta             Enquesta sobre la qual es calculen les
     *                             distàncies.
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

        // Seleccionem l'estratègia d'agregació
        if (tipusDistanciaGlobal == TipusDistancia.EUCLIDIANA) {
            this.estrategiaAgregacio = new AgregacioEuclidiana();
        } else {
            this.estrategiaAgregacio = new AgregacioManhattan();
        }
    }

    /**
     * Calcula la distància entre dos individus.
     * 
     * @param vector1        Primer vector
     * @param vector2        Segon vector
     * @param indexIndividu1 Índex del primer individu a la llista de respostes
     * @param indexIndividu2 Índex del segon individu a la llista de respostes
     * @return La distància entre els dos individus (un valor entre 0 i 1)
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

        // Distancia Local entre respostes
        for (int i = 0; i < vector1.length; i++) {
            distanciesLocals[i] = calcularDistanciaLocal(respostesIndividu1.get(i), respostesIndividu2.get(i), i);
        }

        return estrategiaAgregacio.agregar(distanciesLocals);
    }

    /**
     * Retorna el tipus de distància que estem utilitzant.
     * 
     * @return Tipus de distància (MANHATTAN o EUCLIDIANA)
     */
    public TipusDistancia getTipus() {
        return tipusDistanciaGlobal;
    }

    /**
     * Calcula la distància entre dos individus utilitzant només els seus índexs.
     * Aquest mètode simplifica l'API eliminant la necessitat de passar vectors
     * placeholder.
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

        // Calcular distància local entre cada parella de respostes
        for (int i = 0; i < dimensio; i++) {
            distanciesLocals[i] = calcularDistanciaLocal(respostesIndividu1.get(i), respostesIndividu2.get(i), i);
        }

        return estrategiaAgregacio.agregar(distanciesLocals);
    }

    /**
     * Converteix una resposta a un valor numèric normalitzat (entre 0 i 1).
     * Utilitza les classes de distància local per reutilitzar la lògica existent.
     * 
     * @param resposta Resposta a convertir
     * @param pregunta Pregunta associada (per tenir context, especialment per
     *                 RespostaUnicaNoOrdenada)
     * @return Valor numèric entre 0 i 1
     */
    private double calcularDistanciaLocal(RespostaAPregunta r1, RespostaAPregunta r2, int indexPregunta) {
        // Obtenim la pregunta corresponent a l'índex
        List<Pregunta> preguntes = enquesta.getPreguntes();
        if (indexPregunta < 0 || indexPregunta >= preguntes.size()) {
            return -1.0; // Índex invàlid
        }

        Pregunta pregunta = preguntes.get(indexPregunta);

        // Deleguem el càlcul a la pregunta
        return pregunta.calcularDistancia(r1, r2);
    }

    /**
     * Calcula la distància entre un centroide heterogeni i un individu.
     * 
     * @param centroide     Llista de respostes que formen el centroide
     * @param indexIndividu Índex de l'individu
     * @return Distància calculada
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

            // Calcular distància local usant la pregunta corresponent
            distanciesLocals[i] = calcularDistanciaLocal(rCentroide, rIndividu, i);
        }

        return estrategiaAgregacio.agregar(distanciesLocals);
    }

    /**
     * Calcula la distància entre dos centroides heterogenis.
     * Útil per comprovar convergència.
     * 
     * @param c1 Primer centroide
     * @param c2 Segon centroide
     * @return Distància entre ells
     */
    public double calcularDistanciaEntreCentroides(List<RespostaAPregunta> c1, List<RespostaAPregunta> c2) {
        if (c1.size() != c2.size()) {
            throw new IllegalArgumentException("Els centroides han de tenir la mateixa dimensió");
        }

        double[] distanciesLocals = new double[c1.size()];

        for (int i = 0; i < c1.size(); i++) {
            RespostaAPregunta r1 = c1.get(i);
            RespostaAPregunta r2 = c2.get(i);

            // Usem la pregunta corresponent per calcular la distància
            // Assumim que l'ordre correspon a les preguntes de l'enquesta
            distanciesLocals[i] = calcularDistanciaLocal(r1, r2, i);
        }

        return estrategiaAgregacio.agregar(distanciesLocals);
    }
}