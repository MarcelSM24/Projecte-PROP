package gestio.enquestes.domini.models.clustering.algoritmes.seleccio;

import gestio.enquestes.domini.models.Enquesta;
import gestio.enquestes.domini.models.clustering.Cluster;
import gestio.enquestes.domini.models.clustering.Clustering;
import gestio.enquestes.domini.models.clustering.algoritmes.IAlgorismeClustering;
import gestio.enquestes.domini.models.clustering.distancies.DistanciaHeterogenia;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Implementació del "Mètode del Colze" (Elbow Method) per determinar la K
 * òptima.
 * 
 * Executa un algoritme de clustering per a diferents valors de K i calcula la
 * Suma dels Quadrats dels Errors (SSE) per a cadascun.
 * El punt òptim (el colze) es determina com el punt que maximitza la distància
 * a la línia recta traçada entre els resultats de K-mínima i K-màxima.
 * 
 * @author Marcel Sanz Magnusson
 */
public class MetodeDelColze {

    /**
     * Determina el nombre òptim de clústers (K) per a un conjunt de dades.
     * 
     * @param enquesta        Enquesta amb les dades a analitzar.
     * @param kMin            Valor mínim de K a avaluar (ha de ser >= 1).
     * @param kMax            Valor màxim de K a avaluar (ha de ser <= nombre de
     *                        respostes).
     * @param funcioDistancia Funció de distància per calcular la qualitat del
     *                        clustering.
     * @param algorisme       Implementació de l'algoritme de clustering a utilitzar
     *                        (K-Means, K-Medoids...).
     * @return El valor de K considerat òptim.
     * @throws IllegalArgumentException si els paràmetres de rang no són vàlids.
     */
    public int executar(Enquesta enquesta, int kMin, int kMax, DistanciaHeterogenia funcioDistancia,
            IAlgorismeClustering algorisme) {
        if (kMin < 1)
            throw new IllegalArgumentException("kMin ha de ser >= 1");
        if (kMax > enquesta.getNumRespostes())
            throw new IllegalArgumentException("kMax no pot ser major que el nombre de respostes");
        if (kMin > kMax)
            throw new IllegalArgumentException("kMin no pot ser major que kMax");
        if (algorisme == null)
            throw new IllegalArgumentException("L'algorisme no pot ser null");

        Map<Integer, Double> ssePerK = new HashMap<>();

        for (int k = kMin; k <= kMax; k++) {
            Clustering resultat = algorisme.executar(enquesta, k, funcioDistancia);
            double sse = calcularSSE(resultat);
            ssePerK.put(k, sse);
        }

        return trobarPuntColze(ssePerK, kMin, kMax);
    }

    /**
     * Calcula la Suma d'Errors Quadràtics (SSE) d'un clustering donat.
     * SSE = Suma de les distàncies al quadrat de cada punt al seu centre.
     * 
     * @param clustering Resultat del clustering a avaluar.
     * @return Valor SSE total.
     */
    public double calcularSSE(Clustering clustering) {
        double sse = 0.0;
        List<Cluster> clusters = clustering.getClusters();

        for (Cluster cluster : clusters) {
            for (Integer indexIndividu : cluster.getIndexsIndividus()) {
                double distancia = cluster.getRepresentant().calcularDistancia(indexIndividu,
                        clustering.getFuncioDistancia());
                sse += distancia * distancia;
            }
        }
        return sse;
    }

    /**
     * Troba el millor valor de K utilitzant la geometria de la corba SSE vs K.
     * Busca el punt més allunyat de la línia recta que uneix el primer i l'últim
     * punt.
     * 
     * @param ssePerK Mapa que relaciona K amb el seu SSE.
     * @param kMin    K mínim avaluat.
     * @param kMax    K màxim avaluat.
     * @return El valor de K corresponent al "colze".
     */
    public int trobarPuntColze(Map<Integer, Double> ssePerK, int kMin, int kMax) {
        if (kMin == kMax)
            return kMin;

        // Coordenades del primer punt (P1)
        double x1 = kMin;
        double y1 = ssePerK.get(kMin);

        // Coordenades de l'últim punt (P2)
        double x2 = kMax;
        double y2 = ssePerK.get(kMax);

        double maxDistancia = -1.0;
        int millorK = kMin;

        // Equació de la recta que passa per P1 i P2: Ax + By + C = 0
        double A = y2 - y1;
        double B = -(x2 - x1);
        double C = x2 * y1 - y2 * x1;
        double denominador = Math.sqrt(A * A + B * B);

        for (int k = kMin; k <= kMax; k++) {
            double x0 = k;
            double y0 = ssePerK.get(k);

            // Distància del punt (x0, y0) a la recta
            double distancia = Math.abs(A * x0 + B * y0 + C) / denominador;

            if (distancia > maxDistancia) {
                maxDistancia = distancia;
                millorK = k;
            }
        }

        return millorK;
    }
}
