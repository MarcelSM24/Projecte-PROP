package gestio.enquestes.domini.models.clustering.distancies.distanciesLocals;

import gestio.enquestes.domini.models.RespostaAPregunta;
import gestio.enquestes.domini.models.RespostaLliure;

/**
 * Calcula la distància entre dues respostes de text lliure utilitzant la distància de Levenshtein.
 * Retorna la distància de Levenshtein normalitzada per la longitud màxima.
 * 
 * @author Marcel Sanz Magnusson
 */
public class DistanciaLocalLliure implements IDistanciaLocal {
    
    @Override
    public double calcular(RespostaAPregunta resposta1, RespostaAPregunta resposta2) {
        if (resposta1 == null || resposta2 == null) {
            return -1.0;
        }
        
        RespostaLliure r1 = (RespostaLliure) resposta1;
        RespostaLliure r2 = (RespostaLliure) resposta2;
        
        String s1 = r1.getContingut();
        String s2 = r2.getContingut();
        
        if (s1 == null || s2 == null) {
            return -1.0;
        }
        if (s1.isEmpty() && s2.isEmpty()) {
            return -1.0;
        }
        if (s1.isEmpty() || s2.isEmpty()) {
            return -1.0;
        }
        
        int levenshtein = calcularLevenshtein(s1, s2);
        int maxLength = Math.max(s1.length(), s2.length());
        
        return levenshtein / (double) maxLength;
    }
    
    @Override
    public double convertirANumero(RespostaAPregunta resposta) {
        if (resposta == null) {
            return 0.0;
        }
        
        RespostaLliure rLliure = (RespostaLliure) resposta;
        String text = rLliure.getContingut();
        
        if (text == null || text.isEmpty()) {
            return 0.0;
        }
        
        // Utilitzem la longitud del text normalitzada (assumint una longitud màxima de 1000 caràcters)
        // Això és una simplificació; en un cas real podríem utilitzar embeddings
        double longitudMaxima = 1000.0;
        return Math.min(text.length() / longitudMaxima, 1.0);
    }
    
    @Override
    public boolean potProcessar(RespostaAPregunta resposta) {
        return resposta instanceof RespostaLliure;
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
}

