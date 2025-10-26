
package gestio.enquestes.domini.models.clustering.distancies;

import gestio.enquestes.domini.models.EnquestesResoltes;
import gestio.enquestes.domini.models.PreguntaResolta;
import gestio.enquestes.domini.models.TipusPregunta;

// Imports per les 5 subclasses de PreguntaResolta
import gestio.enquestes.domini.models.PreguntaNumerica;
import gestio.enquestes.domini.models.PreguntaQualitativaOrdenada;
import gestio.enquestes.domini.models.PreguntaQualitativaNoOrdenada;
import gestio.enquestes.domini.models.PreguntaQualitativaMultiple;
import gestio.enquestes.domini.models.PreguntaTextLliure;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Implementació de distància heterogènia que calcula distàncies locals
 * segons el tipus de cada pregunta, i les agrega amb Manhattan o Euclidiana.
 *
 * Suporta 5 tipus de preguntes segons les pautes:
 * 1. NUMERICA: Distància normalitzada per rang
 * 2. QUALITATIVA_ORDENADA: Diferència d'ordinals normalitzada
 * 3. QUALITATIVA_NO_ORDENADA: 0 si igual, 1 si diferent
 * 4. QUALITATIVA_MULTIPLE: Distància de Jaccard (1 - coeficient Jaccard)
 * 5. TEXT_LLIURE: Distància de Levenshtein normalitzada
 */
public class DistanciaHeterogenia implements IDistancia {

    private TipusDistancia tipusGlobal;
    private EnquestesResoltes enquestesResoltes;

    // Cache per no recalcular min/max cada vegada
    private Map<Integer, Double> cacheMins;
    private Map<Integer, Double> cacheMaxs;
    private Map<Integer, Integer> cacheNumModalitats;

    /**
     * Constructor.
     *
     * @param tipusGlobal MANHATTAN o EUCLIDIANA (forma d'agregar distàncies locals)
     * @param enquestesResoltes Necessari per accedir als tipus de preguntes i calcular min/max
     */
    public DistanciaHeterogenia(TipusDistancia tipusGlobal, EnquestesResoltes enquestesResoltes) {
        if (tipusGlobal == null) {
            throw new IllegalArgumentException("El tipus de distància global no pot ser null");
        }
        if (enquestesResoltes == null) {
            throw new IllegalArgumentException("EnquestesResoltes no pot ser null");
        }

        this.tipusGlobal = tipusGlobal;
        this.enquestesResoltes = enquestesResoltes;
        this.cacheMins = new HashMap<>();
        this.cacheMaxs = new HashMap<>();
        this.cacheNumModalitats = new HashMap<>();

        // Pre-calcular mins, maxs i modalitats per eficiència
        precalcularMetadades();
    }

    /**
     * Pre-calcula les metadades necessàries per cada pregunta.
     */
    private void precalcularMetadades() {
        if (enquestesResoltes.getNumIndividus() == 0) return;

        int numPreguntes = enquestesResoltes.getEnquestesResoltes()
                .get(0)
                .getPreguntesResoltes()
                .size();

        for (int j = 0; j < numPreguntes; j++) {
            PreguntaResolta preguntaExemple = enquestesResoltes.getEnquestesResoltes()
                    .get(0)
                    .getPreguntesResoltes()
                    .get(j);

            // Segons el tipus, pre-calcular metadades
            if (preguntaExemple instanceof PreguntaNumerica) {
                calcularMinMax(j);
            } else if (preguntaExemple instanceof PreguntaQualitativaOrdenada) {
                calcularNumModalitats(j);
            }
        }
    }

    /**
     * Calcula i guarda el min i max per una pregunta numèrica.
     */
    private void calcularMinMax(int indexPregunta) {
        double min = Double.MAX_VALUE;
        double max = Double.MIN_VALUE;

        for (var enquesta : enquestesResoltes.getEnquestesResoltes()) {
            PreguntaResolta pregunta = enquesta.getPreguntesResoltes().get(indexPregunta);
            if (pregunta instanceof PreguntaNumerica) {
                double valor = ((PreguntaNumerica) pregunta).getValorNumeric();
                if (valor < min) min = valor;
                if (valor > max) max = valor;
            }
        }

        cacheMins.put(indexPregunta, min);
        cacheMaxs.put(indexPregunta, max);
    }

    /**
     * Calcula i guarda el nombre de modalitats per una pregunta qualitativa ordenada.
     */
    private void calcularNumModalitats(int indexPregunta) {
        Set<Integer> modalitatsUniques = new HashSet<>();

        for (var enquesta : enquestesResoltes.getEnquestesResoltes()) {
            PreguntaResolta pregunta = enquesta.getPreguntesResoltes().get(indexPregunta);
            if (pregunta instanceof PreguntaQualitativaOrdenada) {
                modalitatsUniques.add(((PreguntaQualitativaOrdenada) pregunta).getOrdinal());
            }
        }

        cacheNumModalitats.put(indexPregunta, modalitatsUniques.size());
    }

    @Override
    public double calcularDistancia(double[] vector1, double[] vector2) {
        if (vector1.length != vector2.length) {
            throw new IllegalArgumentException(
                    "Els vectors han de tenir la mateixa dimensió. " +
                            "Vector1: " + vector1.length + ", Vector2: " + vector2.length
            );
        }

        if (vector1.length == 0) {
            return 0.0;
        }

        double suma = 0.0;

        // Calcular distància local per cada component
        for (int k = 0; k < vector1.length; k++) {
            // Obtenir les preguntes resoltes dels dos individus
            // (usem índexs dels vectors per trobar-les a enquestesResoltes)
            double distanciaLocal = calcularDistanciaLocalPerIndex(k, vector1[k], vector2[k]);

            if (tipusGlobal == TipusDistancia.EUCLIDIANA) {
                suma += distanciaLocal * distanciaLocal;
            } else {
                suma += distanciaLocal;
            }
        }

        // Agregació final
        if (tipusGlobal == TipusDistancia.EUCLIDIANA) {
            return Math.sqrt(suma / vector1.length);
        } else {
            return suma / vector1.length;
        }
    }

    /**
     * Calcula la distància local per una pregunta específica.
     * Usa polimorfisme per determinar el tipus i cridar el mètode adequat.
     */
    private double calcularDistanciaLocalPerIndex(int indexPregunta, double valor1, double valor2) {
        // Obtenir una pregunta exemple per saber el tipus
        PreguntaResolta preguntaExemple = enquestesResoltes.getEnquestesResoltes()
                .get(0)
                .getPreguntesResoltes()
                .get(indexPregunta);

        // Polimorfisme: segons la classe concreta, cridar el mètode adequat
        if (preguntaExemple instanceof PreguntaNumerica) {
            return calcularDistanciaNumerica(valor1, valor2, indexPregunta);
        }
        else if (preguntaExemple instanceof PreguntaQualitativaOrdenada) {
            return calcularDistanciaQualitativaOrdenada(valor1, valor2, indexPregunta);
        }
        else if (preguntaExemple instanceof PreguntaQualitativaNoOrdenada) {
            return calcularDistanciaQualitativaNoOrdenada(valor1, valor2);
        }
        else if (preguntaExemple instanceof PreguntaQualitativaMultiple) {
            // Per Jaccard necessitem els objectes originals, no els doubles
            return calcularDistanciaJaccardAmbObjectes(indexPregunta, valor1, valor2);
        }
        else if (preguntaExemple instanceof PreguntaTextLliure) {
            // Per Levenshtein necessitem els strings originals
            return calcularDistanciaLevenshteinAmbObjectes(indexPregunta, valor1, valor2);
        }
        else {
            throw new IllegalArgumentException(
                    "Tipus de pregunta no reconegut: " + preguntaExemple.getClass().getName()
            );
        }
    }

    /**
     * Tipus 1: Distància per variables numèriques.
     * Fórmula: |valor1 - valor2| / (max - min)
     */
    private double calcularDistanciaNumerica(double valor1, double valor2, int indexPregunta) {
        double min = cacheMins.get(indexPregunta);
        double max = cacheMaxs.get(indexPregunta);

        // Evitar divisió per zero
        if (max == min) {
            return 0.0;
        }

        return Math.abs(valor1 - valor2) / (max - min);
    }

    /**
     * Tipus 2: Distància per variables qualitatives ordenades.
     * Fórmula: |ord(valor1) - ord(valor2)| / (numModalitats - 1)
     */
    private double calcularDistanciaQualitativaOrdenada(double valor1, double valor2, int indexPregunta) {
        int numModalitats = cacheNumModalitats.get(indexPregunta);

        // Evitar divisió per zero
        if (numModalitats <= 1) {
            return 0.0;
        }

        return Math.abs(valor1 - valor2) / (numModalitats - 1);
    }

    /**
     * Tipus 3: Distància per variables qualitatives no ordenades.
     * Fórmula: 0 si valor1 == valor2, 1 altrament
     */
    private double calcularDistanciaQualitativaNoOrdenada(double valor1, double valor2) {
        return (Math.abs(valor1 - valor2) < 1e-9) ? 0.0 : 1.0;
    }

    /**
     * Tipus 4: Distància de Jaccard per variables qualitatives múltiples.
     * Fórmula: 1 - |A ∩ B| / |A ∪ B|
     *
     * Nota: Per calcular correctament, necessitem accedir als objectes originals
     * per obtenir els conjunts de valors seleccionats.
     */
    private double calcularDistanciaJaccardAmbObjectes(int indexPregunta, double valor1Encoded, double valor2Encoded) {
        // Trobar els individus corresponents (aquesta és una aproximació)
        // En una implementació real, caldria passar els índexs dels individus

        // Per ara, fem servir una aproximació: buscar quin individu té aquests valors
        PreguntaQualitativaMultiple pqm1 = null;
        PreguntaQualitativaMultiple pqm2 = null;

        // Buscar els objectes originals
        for (var enquesta : enquestesResoltes.getEnquestesResoltes()) {
            PreguntaResolta pregunta = enquesta.getPreguntesResoltes().get(indexPregunta);
            if (pregunta instanceof PreguntaQualitativaMultiple) {
                double valorPregunta = ((PreguntaQualitativaMultiple) pregunta).getValor();
                if (Math.abs(valorPregunta - valor1Encoded) < 1e-9 && pqm1 == null) {
                    pqm1 = (PreguntaQualitativaMultiple) pregunta;
                }
                if (Math.abs(valorPregunta - valor2Encoded) < 1e-9 && pqm2 == null) {
                    pqm2 = (PreguntaQualitativaMultiple) pregunta;
                }
            }
        }

        if (pqm1 != null && pqm2 != null) {
            return calcularJaccardReal(pqm1.getValorsSeleccionats(), pqm2.getValorsSeleccionats());
        }

        // Fallback: si no trobem els objectes, tractar com no ordenada
        return calcularDistanciaQualitativaNoOrdenada(valor1Encoded, valor2Encoded);
    }

    /**
     * Calcula la distància de Jaccard entre dos conjunts.
     */
    private double calcularJaccardReal(Set<Integer> conjunt1, Set<Integer> conjunt2) {
        // Cas especial: ambdós buits
        if (conjunt1.isEmpty() && conjunt2.isEmpty()) {
            return 0.0;
        }

        // Calcular intersecció
        Set<Integer> interseccio = new HashSet<>(conjunt1);
        interseccio.retainAll(conjunt2);

        // Calcular unió
        Set<Integer> unio = new HashSet<>(conjunt1);
        unio.addAll(conjunt2);

        // Jaccard = |A ∩ B| / |A ∪ B|
        // Distància = 1 - Jaccard
        if (unio.isEmpty()) {
            return 0.0;
        }

        double jaccard = (double) interseccio.size() / unio.size();
        return 1.0 - jaccard;
    }

    /**
     * Tipus 5: Distància de Levenshtein per variables de text lliure.
     *
     * Fórmula segons les pautes:
     * D = (lev(s1, s2) - |len(s1) - len(s2)|) / (max(len(s1), len(s2)) - |len(s1) - len(s2)|)
     */
    private double calcularDistanciaLevenshteinAmbObjectes(int indexPregunta, double valor1Encoded, double valor2Encoded) {
        // Buscar els objectes originals per obtenir els strings
        PreguntaTextLliure ptl1 = null;
        PreguntaTextLliure ptl2 = null;

        for (var enquesta : enquestesResoltes.getEnquestesResoltes()) {
            PreguntaResolta pregunta = enquesta.getPreguntesResoltes().get(indexPregunta);
            if (pregunta instanceof PreguntaTextLliure) {
                double valorPregunta = ((PreguntaTextLliure) pregunta).getValor();
                if (Math.abs(valorPregunta - valor1Encoded) < 1e-9 && ptl1 == null) {
                    ptl1 = (PreguntaTextLliure) pregunta;
                }
                if (Math.abs(valorPregunta - valor2Encoded) < 1e-9 && ptl2 == null) {
                    ptl2 = (PreguntaTextLliure) pregunta;
                }
            }
        }

        if (ptl1 != null && ptl2 != null) {
            return calcularLevenshteinReal(ptl1.getText(), ptl2.getText());
        }

        // Fallback: si no trobem els objectes, tractar com no ordenada
        return calcularDistanciaQualitativaNoOrdenada(valor1Encoded, valor2Encoded);
    }

    /**
     * Calcula la distància de Levenshtein normalitzada entre dos strings.
     */
    private double calcularLevenshteinReal(String s1, String s2) {
        int len1 = s1.length();
        int len2 = s2.length();

        // Casos especials
        if (len1 == 0 && len2 == 0) return 0.0;
        if (len1 == 0) return 1.0;
        if (len2 == 0) return 1.0;

        // Calcular distància de Levenshtein
        int lev = calcularLevenshtein(s1, s2);

        // Aplicar fórmula de les pautes
        int maxLen = Math.max(len1, len2);
        int diffLen = Math.abs(len1 - len2);

        double denominador = maxLen - diffLen;
        if (denominador == 0) return 0.0;

        return (double) (lev - diffLen) / denominador;
    }

    /**
     * Calcula la distància de Levenshtein entre dos strings
     * (nombre mínim d'operacions per transformar s1 en s2).
     */
    private int calcularLevenshtein(String s1, String s2) {
        int[][] dp = new int[s1.length() + 1][s2.length() + 1];

        // Inicialitzar primera fila i columna
        for (int i = 0; i <= s1.length(); i++) {
            dp[i][0] = i;
        }
        for (int j = 0; j <= s2.length(); j++) {
            dp[0][j] = j;
        }

        // Omplir la taula
        for (int i = 1; i <= s1.length(); i++) {
            for (int j = 1; j <= s2.length(); j++) {
                int cost = (s1.charAt(i - 1) == s2.charAt(j - 1)) ? 0 : 1;

                dp[i][j] = Math.min(
                        Math.min(
                                dp[i - 1][j] + 1,      // eliminació
                                dp[i][j - 1] + 1       // inserció
                        ),
                        dp[i - 1][j - 1] + cost    // substitució
                );
            }
        }

        return dp[s1.length()][s2.length()];
    }

    @Override
    public TipusDistancia getTipus() {
        return tipusGlobal;
    }
}