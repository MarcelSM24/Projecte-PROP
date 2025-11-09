package gestio.enquestes.domini.models.clustering.distancies;

import gestio.enquestes.domini.models.*;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Implementació de distància heterogènia que calcula distàncies locals segons
 * el tipus de cada pregunta i les agrega amb Manhattan o Euclidiana.
 */
public class DistanciaHeterogenia implements IDistancia {

    private TipusDistancia tipusAgregacio;
    private RespostaAEnquesta RespostaAEnquesta;
    private List<Pregunta> preguntes;

    /**
     * Constructor que inicialitza la distància heterogènia.
     *
     * @param tipusAgregacio Tipus d'agregació (Manhattan o Euclidiana)
     * @param RespostaAEnquesta Enquestes resoltes
     */
    public DistanciaHeterogenia(TipusDistancia tipusAgregacio, RespostaAEnquesta RespostaAEnquesta) {
        if (tipusAgregacio == null) {
            throw new IllegalArgumentException("El tipus d'agregació no pot ser null");
        }
        if (RespostaAEnquesta == null || RespostaAEnquesta.getNumIndividus() == 0) {
            throw new IllegalArgumentException("Les enquestes resoltes no poden ser null o buides");
        }

        this.tipusAgregacio = tipusAgregacio;
        this.RespostaAEnquesta = RespostaAEnquesta;
        // Obtenir l'estructura de preguntes de la primera enquesta
        this.preguntes = RespostaAEnquesta.getRespostaAEnquesta().get(0)
                .getEnquesta().getPreguntes();
    }

    @Override
    public double calcularDistancia(double[] vector1, double[] vector2,
                                    int indexIndividu1, int indexIndividu2) {
        if (vector1.length != vector2.length) {
            throw new IllegalArgumentException(
                    "Els vectors han de tenir la mateixa dimensió. " +
                            "Vector1: " + vector1.length + ", Vector2: " + vector2.length
            );
        }

        if (vector1.length != preguntes.size()) {
            throw new IllegalArgumentException(
                    "La dimensió dels vectors no coincideix amb el nombre de preguntes"
            );
        }

        if (vector1.length == 0) {
            return 0.0;
        }

        // Obtenir les respostes originals per poder accedir als valors reals
        List<RespostaAPregunta> respostes1 = RespostaAEnquesta.getRespostaAEnquesta()
                .get(indexIndividu1).getRespostesAPreguntes();
        List<RespostaAPregunta> respostes2 = RespostaAEnquesta.getRespostaAEnquesta()
                .get(indexIndividu2).getRespostesAPreguntes();

        // Calcular distàncies locals per cada pregunta
        double[] distanciesLocals = new double[vector1.length];

        for (int i = 0; i < vector1.length; i++) {
            distanciesLocals[i] = calcularDistanciaLocal(
                    respostes1.get(i),
                    respostes2.get(i)
            );
        }

        // Agregar segons el tipus escollit
        return agregarDistancies(distanciesLocals);
    }

    /**
     * Calcula la distància local entre dues respostes segons el seu tipus.
     */
    private double calcularDistanciaLocal(RespostaAPregunta resposta1, RespostaAPregunta resposta2) {
        Pregunta pregunta = resposta1.getPregunta();

        if (pregunta instanceof PreguntaNumerica) {
            return calcularDistanciaQuantitativa(
                    (PreguntaNumerica) pregunta,
                    (RSeleccioValor) resposta1,
                    (RSeleccioValor) resposta2
            );

        } else if (pregunta instanceof PreguntaUnicaOrdenada) {
            return calcularDistanciaQualitativaOrdenada(
                    (PreguntaUnicaOrdenada) pregunta,
                    (RSeleccioUnica) resposta1,
                    (RSeleccioUnica) resposta2
            );

        } else if (pregunta instanceof PreguntaUnicaNoOrdenada) {
            return calcularDistanciaQualitativaNoOrdenada(
                    (RSeleccioUnica) resposta1,
                    (RSeleccioUnica) resposta2
            );

        } else if (pregunta instanceof PreguntaConjuntsNoOrdenada) {
            return calcularDistanciaConjunt(
                    (RSeleccioMultiple) resposta1,
                    (RSeleccioMultiple) resposta2
            );

        } else if (pregunta instanceof PreguntaLliure) {
            return calcularDistanciaString(
                    (RRespostaLliure) resposta1,
                    (RRespostaLliure) resposta2
            );

        } else {
            throw new IllegalArgumentException("Tipus de pregunta desconegut: " + pregunta.getClass().getName());
        }
    }

    /**
     * Distància per variables quantitatives/numèriques.
     * Fórmula: d(Xi, Xj) = |Xi - Xj| / (max - min)
     */
    private double calcularDistanciaQuantitativa(PreguntaNumerica pregunta,
                                                 RSeleccioValor resposta1,
                                                 RSeleccioValor resposta2) {
        int valor1 = resposta1.getValorEscollit();
        int valor2 = resposta2.getValorEscollit();
        int valorMin = pregunta.getValorMin();
        int valorMax = pregunta.getValorMax();

        if (valorMax == valorMin) {
            return 0.0;
        }

        return Math.abs(valor1 - valor2) / (double) (valorMax - valorMin);
    }

    /**
     * Distància per variables qualitatives ordenades.
     * Fórmula: d(Xi, Xj) = |pos(Xi) - pos(Xj)| / (#modalitats - 1)
     */
    private double calcularDistanciaQualitativaOrdenada(PreguntaUnicaOrdenada pregunta,
                                                        RSeleccioUnica resposta1,
                                                        RSeleccioUnica resposta2) {
        int pos1 = resposta1.getOpcioEscollida();
        int pos2 = resposta2.getOpcioEscollida();
        int numModalitats = pregunta.getNumOpcions();

        if (numModalitats <= 1) {
            return 0.0;
        }

        return Math.abs(pos1 - pos2) / (double) (numModalitats - 1);
    }

    /**
     * Distància per variables qualitatives no ordenades (un sol valor).
     * Fórmula: d(Xi, Xj) = 0 si Xi == Xj, 1 si Xi != Xj
     */
    private double calcularDistanciaQualitativaNoOrdenada(RSeleccioUnica resposta1,
                                                          RSeleccioUnica resposta2) {
        return resposta1.getOpcioEscollida() == resposta2.getOpcioEscollida() ? 0.0 : 1.0;
    }

    /**
     * Distància per variables de conjunt (múltiples opcions).
     * Utilitza coeficient de Jaccard: d(Xi, Xj) = 1 - |Xi ∩ Xj| / |Xi ∪ Xj|
     */
    private double calcularDistanciaConjunt(RSeleccioMultiple resposta1,
                                            RSeleccioMultiple resposta2) {
        List<Integer> opcions1 = resposta1.getOpcionsEscollides();
        List<Integer> opcions2 = resposta2.getOpcionsEscollides();

        // Convertir a conjunts per calcular intersecció i unió
        Set<Integer> set1 = new HashSet<>(opcions1);
        Set<Integer> set2 = new HashSet<>(opcions2);

        // Si ambdós conjunts estan buits, són iguals
        if (set1.isEmpty() && set2.isEmpty()) {
            return 0.0;
        }

        // Calcular intersecció
        Set<Integer> interseccio = new HashSet<>(set1);
        interseccio.retainAll(set2);

        // Calcular unió
        Set<Integer> unio = new HashSet<>(set1);
        unio.addAll(set2);

        // Coeficient de Jaccard
        double similitud = interseccio.size() / (double) unio.size();

        return 1.0 - similitud;
    }

    /**
     * Distància per variables string lliure.
     * Utilitza distància de Levenshtein normalitzada.
     */
    private double calcularDistanciaString(RRespostaLliure resposta1,
                                           RRespostaLliure resposta2) {
        String s1 = resposta1.getContingut();
        String s2 = resposta2.getContingut();

        // Si ambdós strings són buits o nulls, distància 0
        if ((s1 == null || s1.isEmpty()) && (s2 == null || s2.isEmpty())) {
            return 0.0;
        }

        // Si un és null/buit i l'altre no, distància màxima
        if ((s1 == null || s1.isEmpty()) || (s2 == null || s2.isEmpty())) {
            return 1.0;
        }

        int levenshtein = calcularLevenshtein(s1, s2);
        int maxLength = Math.max(s1.length(), s2.length());

        return levenshtein / (double) maxLength;
    }

    /**
     * Calcula la distància de Levenshtein entre dos strings.
     */
    private int calcularLevenshtein(String s1, String s2) {
        int m = s1.length();
        int n = s2.length();

        int[][] dp = new int[m + 1][n + 1];

        for (int i = 0; i <= m; i++) {
            dp[i][0] = i;
        }
        for (int j = 0; j <= n; j++) {
            dp[0][j] = j;
        }

        for (int i = 1; i <= m; i++) {
            for (int j = 1; j <= n; j++) {
                if (s1.charAt(i - 1) == s2.charAt(j - 1)) {
                    dp[i][j] = dp[i - 1][j - 1];
                } else {
                    dp[i][j] = 1 + Math.min(
                            Math.min(dp[i - 1][j], dp[i][j - 1]),
                            dp[i - 1][j - 1]
                    );
                }
            }
        }

        return dp[m][n];
    }

    /**
     * Agrega les distàncies locals segons el tipus d'agregació escollit.
     */
    private double agregarDistancies(double[] distanciesLocals) {
        if (tipusAgregacio == TipusDistancia.MANHATTAN) {
            return agregarManhattan(distanciesLocals);
        } else if (tipusAgregacio == TipusDistancia.EUCLIDIANA) {
            return agregarEuclidiana(distanciesLocals);
        } else {
            throw new IllegalStateException("Tipus d'agregació desconegut: " + tipusAgregacio);
        }
    }

    /**
     * Agregació Manhattan: d = Σ(d_local) / N
     */
    private double agregarManhattan(double[] distanciesLocals) {
        double suma = 0.0;
        for (double d : distanciesLocals) {
            suma += d;
        }
        return suma / distanciesLocals.length;
    }

    /**
     * Agregació Euclidiana: d = sqrt(Σ(d_local²) / N)
     */
    private double agregarEuclidiana(double[] distanciesLocals) {
        double sumQuadrats = 0.0;
        for (double d : distanciesLocals) {
            sumQuadrats += d * d;
        }
        return Math.sqrt(sumQuadrats / distanciesLocals.length);
    }

    @Override
    public TipusDistancia getTipus() {
        return tipusAgregacio;
    }
}