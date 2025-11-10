package gestio.enquestes.domini.models.clustering.distancies;

import gestio.enquestes.domini.models.*;


import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class DistanciaHeterogenia implements IDistancia {
    private TipusDistancia tipusAgregacio;
    private List<RespostaAEnquesta> respostesAEnquesta;

    public DistanciaHeterogenia(TipusDistancia tipusAgregacio, List<RespostaAEnquesta> respostesAEnquesta) {
        if (tipusAgregacio == null) {
            throw new IllegalArgumentException("El tipus d'agregació no pot ser null");
        }
        if (respostesAEnquesta == null || respostesAEnquesta.isEmpty()) {
            throw new IllegalArgumentException("Les enquestes resoltes no poden ser null o buides");
        }

        this.tipusAgregacio = tipusAgregacio;
        this.respostesAEnquesta = respostesAEnquesta;
    }

    @Override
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

        for (int i = 0; i < vector1.length; i++) {
            distanciesLocals[i] = calcularDistanciaLocal(respostesIndividu1.get(i), respostesIndividu2.get(i));
        }

        return agregarDistancies(distanciesLocals);
    }

    private double calcularDistanciaLocal(RespostaAPregunta resposta1, RespostaAPregunta resposta2) {
        // Tractament homogeni de valors en blanc: si alguna de les dues respostes és nul·la,
        // ignorem aquest component a l'agregació (es marca amb -1.0).
        if (resposta1 == null || resposta2 == null) {
            return -1.0;
        }
        if (resposta1 instanceof RespostaNumerica && resposta2 instanceof RespostaNumerica) {
            return calcularDistanciaQuantitativa((RespostaNumerica) resposta1, (RespostaNumerica) resposta2);
        } else if (resposta1 instanceof RespostaUnicaOrdenada && resposta2 instanceof RespostaUnicaOrdenada) {
            return calcularDistanciaQualitativaOrdenada((RespostaUnicaOrdenada) resposta1, (RespostaUnicaOrdenada) resposta2);
        } else if (resposta1 instanceof RespostaUnicaNoOrdenada && resposta2 instanceof RespostaUnicaNoOrdenada) {
            return calcularDistanciaQualitativaNoOrdenada((RespostaUnicaNoOrdenada) resposta1, (RespostaUnicaNoOrdenada) resposta2);
        } else if (resposta1 instanceof RespostaConjuntsNoOrdenada && resposta2 instanceof RespostaConjuntsNoOrdenada) {
            return calcularDistanciaConjunt((RespostaConjuntsNoOrdenada) resposta1, (RespostaConjuntsNoOrdenada) resposta2);
        } else if (resposta1 instanceof RespostaLliure && resposta2 instanceof RespostaLliure) {
            return calcularDistanciaString((RespostaLliure) resposta1, (RespostaLliure) resposta2);
        } else {
            throw new IllegalArgumentException("Tipus de pregunta desconegut: " + resposta1.getClass().getName());
        }
    }

    private double calcularDistanciaQuantitativa(RespostaNumerica resposta1, RespostaNumerica resposta2) {
        int valor1 = resposta1.getValorEscollit();
        int valor2 = resposta2.getValorEscollit();
        int valorMin = resposta1.getMin();
        int valorMax = resposta1.getMax();

        if (valorMax == valorMin) {
            return 0.0;
        }

        return Math.abs(valor1 - valor2) / (double) (valorMax - valorMin);
    }

    private double calcularDistanciaQualitativaOrdenada(RespostaUnicaOrdenada resposta1, RespostaUnicaOrdenada resposta2) {
        int pos1 = resposta1.getOpcioEscollida();
        int pos2 = resposta2.getOpcioEscollida();
        int numModalitats = resposta1.getNumOpcions();

        if (numModalitats <= 1) {
            return 0.0;
        }

        return Math.abs(pos1 - pos2) / (double) (numModalitats - 1);
    }


    private double calcularDistanciaQualitativaNoOrdenada(RespostaUnicaNoOrdenada resposta1, RespostaUnicaNoOrdenada resposta2) {

        // Missing: ignorar component
        if (resposta1 == null && resposta2 == null) return -1.0;
        if (resposta1 == null || resposta2 == null) return -1.0;
        if (resposta1.getOpcioEscollida() == resposta2.getOpcioEscollida()) {
            return 0.0;
        }

        return 1.0;
    }

    private double calcularDistanciaConjunt(RespostaConjuntsNoOrdenada resposta1, RespostaConjuntsNoOrdenada resposta2) {
        List<Integer> opcions1 = resposta1 == null ? null : resposta1.getOpcionsEscollides();
        List<Integer> opcions2 = resposta2 == null ? null : resposta2.getOpcionsEscollides();

        boolean empty1 = opcions1 == null || opcions1.isEmpty();
        boolean empty2 = opcions2 == null || opcions2.isEmpty();

        if (empty1 && empty2) {
            // Missing en ambdós: ignorar component
            return -1.0;
        }
        if (empty1 || empty2) {
            // Missing en un dels dos: ignorar component
            return -1.0;
        }

        Set<Integer> set1 = new HashSet<>(opcions1);
        Set<Integer> set2 = new HashSet<>(opcions2);

        Set<Integer> intersection = new HashSet<>(set1);
        intersection.retainAll(set2);

        Set<Integer> union = new HashSet<>(set1);
        union.addAll(set2);

        if (union.isEmpty()) {
            // Sense informació efectiva
            return -1.0;
        }

        double jaccard = intersection.size() / (double) union.size();
        return 1.0 - jaccard;
    }


    private double calcularDistanciaString(RespostaLliure resposta1, RespostaLliure resposta2) {
        String s1 = resposta1.getContingut();
        String s2 = resposta2.getContingut();

        // Missing: si algun és nul o buit, ignorem component
        if (s1 == null || s2 == null) return -1.0;
        if (s1.isEmpty() && s2.isEmpty()) return -1.0;
        if (s1.isEmpty() || s2.isEmpty()) return -1.0;

        int levenshtein = calcularLevenshtein(s1, s2);
        int maxLength = Math.max(s1.length(), s2.length());

        return levenshtein / (double) maxLength;
    }

    private int calcularLevenshtein(String s1, String s2) {
        int m = s1.length();
        int n = s2.length();
        int[][] dp = new int[m + 1][n + 1];

        for (int i = 0; i <= m; i++) {
            for (int j = 0; j <= n; j++) {
                if (i == 0) {
                    dp[i][j] = j;
                } else if (j == 0) {
                    dp[i][j] = i;
                } else {
                    int cost = s1.charAt(i - 1) == s2.charAt(j - 1) ? 0 : 1;
                    dp[i][j] = Math.min(Math.min(dp[i - 1][j] + 1, dp[i][j - 1] + 1), dp[i - 1][j - 1] + cost);
                }
            }
        }

        return dp[m][n];
    }

    private double agregarDistancies(double[] distanciesLocals) {
        int comptadorValids = 0;
        if (tipusAgregacio == TipusDistancia.MANHATTAN) {
            double suma = 0.0;
            for (double d : distanciesLocals) {
                if (d >= 0.0) {
                    suma += d;
                    comptadorValids++;
                }
            }
            if (comptadorValids == 0) return 0.0;
            return suma / comptadorValids;
        } else if (tipusAgregacio == TipusDistancia.EUCLIDIANA) {
            double sumQuadrats = 0.0;
            for (double d : distanciesLocals) {
                if (d >= 0.0) {
                    sumQuadrats += d * d;
                    comptadorValids++;
                }
            }
            if (comptadorValids == 0) return 0.0;
            return Math.sqrt(sumQuadrats / comptadorValids);
        } else {
            throw new IllegalStateException("Tipus d'agregació desconegut: " + tipusAgregacio);
        }
    }

    @Override
    public TipusDistancia getTipus() {
        return tipusAgregacio;
    }
}