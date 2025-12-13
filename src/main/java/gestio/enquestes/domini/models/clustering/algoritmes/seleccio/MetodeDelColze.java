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
 * Classe de suport per al Mètode del Colze (Elbow Method).
 * Proporciona mètodes per calcular el SSE i determinar el punt del colze.
 * 
 * @author Marcel Sanz Magnusson
 */
public class MetodeDelColze {

    /**
     * Executa el mètode del colze per trobar la k òptima.
     * 
     * @param enquesta        Enquesta amb les dades
     * @param kMin            k mínima a avaluar (ha de ser >= 1)
     * @param kMax            k màxima a avaluar (ha de ser mes gran que nombre d'individus)
     * @param funcioDistancia Funció de distància a utilitzar
     * @param algorisme       Algorisme de clustering a utilitzar
     * @return El nombre òptim de clústers (k)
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
     * Calcula la Suma d'Errors Quadratics (SSE) d'un clustering.
     * 
     * @param clustering Resultat del clustering
     * @return Valor SSE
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
     * Troba el punt del colze utilitzant la distància màxima a la línia que uneix
     * el primer i l'últim punt.
     * 
     * @param ssePerK Mapa de k -> SSE
     * @param kMin    k mínima
     * @param kMax    k màxima
     * @return La k òptima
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
        // (y2 - y1)x - (x2 - x1)y + x2y1 - y2x1 = 0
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
