package gestio.enquestes.domini.models;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Implementació de pregunta lliure, on l'usuari pot introduir
 * qualsevol text com a resposta. No conté opcions predefinides.
 *
 * @author Carles Ramon Fortuny
 */
public class PreguntaLliure extends Pregunta {

    /**
     * Constructor de la classe PreguntaLliure.
     *
     * @param enunciatPregunta Enunciat o text de la pregunta.
     * @param enquesta         Enquesta a la qual pertany aquesta pregunta.
     */
    public PreguntaLliure(String enunciatPregunta, Enquesta enquesta) {

        super(enunciatPregunta, enquesta);
    }

    /** @return El tipus de pregunta: "PreguntaLliure". */
    public String getTipusPregunta() {

        return "PreguntaLliure";
    }

    /**
     * Calcula una mètrica de distància normalitzada entre dues respostes de text lliure.
     *
     * @param r1 La primera resposta de text lliure.
     * @param r2 La segona resposta de text lliure.
     * @return La distància entre 0.0 i 1.0. Retorna -1.0 si alguna entrada és nul·la.
     */
    @Override
    public double calcularDistancia(RespostaAPregunta r1, RespostaAPregunta r2) {
        if (r1 == null || r2 == null) {
            return -1.0;
        }

        RespostaLliure resp1 = (RespostaLliure) r1;
        RespostaLliure resp2 = (RespostaLliure) r2;

        String s1 = resp1.getContingut();
        String s2 = resp2.getContingut();

        if (s1 == null)
            s1 = "";
        if (s2 == null)
            s2 = "";

        if (s1.equals(s2)) {
            return 0.0;
        }

        int len1 = s1.length();
        int len2 = s2.length();
        int maxLen = Math.max(len1, len2);

        if (maxLen == 0)
            return 0.0;

        int[][] dp = new int[len1 + 1][len2 + 1];

        for (int i = 0; i <= len1; i++)
            dp[i][0] = i;
        for (int j = 0; j <= len2; j++)
            dp[0][j] = j;

        for (int i = 1; i <= len1; i++) {
            for (int j = 1; j <= len2; j++) {
                int cost = (s1.charAt(i - 1) == s2.charAt(j - 1)) ? 0 : 1;
                dp[i][j] = Math.min(Math.min(dp[i - 1][j] + 1, dp[i][j - 1] + 1), dp[i - 1][j - 1] + cost);
            }
        }

        int diffLen = Math.abs(len1 - len2);
        int denominator = maxLen - diffLen;

        if (denominator == 0) {
            return 0.0;
        }

        return (double) (dp[len1][len2] - diffLen) / denominator;
    }


    /**
     * Calcula el valor representatiu d'una llista de respostesde text lliure.
     *
     * @param respostes Llista de respostes de text lliure a analitzar.
     * @return Una nova RespostaLliure que conté les paraules semànticament representatives.
     * Si la llista d'entrada és nul·la o buida, retorna una resposta buida.
     */
    @Override
    public RespostaAPregunta calcularValorRepresentatiu(List<RespostaAPregunta> respostes) {
        if (respostes == null || respostes.isEmpty()) {
            return new RespostaLliure("");
        }

        Map<String, Integer> wordFrequencies = new HashMap<>();
        int totalRespostes = 0;

        for (RespostaAPregunta r : respostes) {
            if (r instanceof RespostaLliure) {
                String content = ((RespostaLliure) r).getContingut();
                if (content != null && !content.isEmpty()) {
                    String[] words = content.toLowerCase().split("[^a-zA-Z0-9]+");
                    Set<String> uniqueWords = new HashSet<>();
                    for (String word : words) {
                        if (!word.isEmpty()) {
                            uniqueWords.add(word);
                        }
                    }

                    for (String word : uniqueWords) {
                        wordFrequencies.put(word, wordFrequencies.getOrDefault(word, 0) + 1);
                    }
                }
                totalRespostes++;
            }
        }

        double tau = 0.5 * totalRespostes;
        List<String> semanticWords = new ArrayList<>();

        for (Map.Entry<String, Integer> entry : wordFrequencies.entrySet()) {
            if (entry.getValue() > tau) {
                semanticWords.add(entry.getKey());
            }
        }

        Collections.sort(semanticWords);
        return new RespostaLliure(String.join(" ", semanticWords));
    }
}
