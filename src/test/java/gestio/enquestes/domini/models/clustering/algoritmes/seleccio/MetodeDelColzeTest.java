package gestio.enquestes.domini.models.clustering.algoritmes.seleccio;

import gestio.enquestes.domini.models.Categoria;
import gestio.enquestes.domini.models.Contestador;
import gestio.enquestes.domini.models.Enquesta;
import gestio.enquestes.domini.models.PreguntaNumerica;
import gestio.enquestes.domini.models.RespostaAEnquesta;
import gestio.enquestes.domini.models.RespostaAPregunta;
import gestio.enquestes.domini.models.RespostaNumerica;
import gestio.enquestes.domini.models.clustering.distancies.DistanciaHeterogenia;
import gestio.enquestes.domini.models.clustering.distancies.TipusDistancia;
import gestio.enquestes.domini.models.clustering.algoritmes.KMeans;
import gestio.enquestes.domini.models.clustering.algoritmes.InicialitzacioRandom;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.List;
import java.util.HashMap;
import java.util.Map;

public class MetodeDelColzeTest {

    @Test
    public void testExecutar() {
        Enquesta enquesta = crearEnquestaAmb3Clusters();
        DistanciaHeterogenia distancia = new DistanciaHeterogenia(TipusDistancia.EUCLIDIANA, enquesta);

        MetodeDelColze metode = new MetodeDelColze();
        // Provem amb kMin=1 i kMax=6. Hauria de trobar k=3.
        int kOptima = 0;
        try {
            kOptima = metode.executar(enquesta, 1, 6, distancia, new KMeans(new InicialitzacioRandom(12345L)));
        } catch (Exception e) {
            throw e;
        }

        assertTrue("kOptima hauria de ser 2 o 3, però ha retornat " + kOptima, kOptima == 2 || kOptima == 3);
    }

    @Test
    public void testTrobarPuntColze() {
        MetodeDelColze metode = new MetodeDelColze();
        Map<Integer, Double> ssePerK = new HashMap<>();

        // Simulem una corba amb un colze clar a k=3
        ssePerK.put(1, 100.0);
        ssePerK.put(2, 50.0);
        ssePerK.put(3, 10.0); // Colze
        ssePerK.put(4, 8.0);
        ssePerK.put(5, 6.0);

        int kOptima = metode.trobarPuntColze(ssePerK, 1, 5);

        assertEquals(3, kOptima);
    }

    private Enquesta crearEnquestaAmb3Clusters() {
        Categoria categoria = new Categoria("Test");
        Enquesta enquesta = new Enquesta("Test Clusters", "Descripcio", categoria, "Tester");

        PreguntaNumerica p1 = new PreguntaNumerica("p1", enquesta, 0, 100);
        enquesta.afegirPregunta(p1);

        Contestador contestador = new Contestador("user1", "User", "user@example.com", "password");

        afegirIndividus(enquesta, contestador, 10, 10);
        afegirIndividus(enquesta, contestador, 50, 10);
        afegirIndividus(enquesta, contestador, 90, 10);

        return enquesta;
    }

    private void afegirIndividus(Enquesta enquesta, Contestador contestador, double valorBase, int quantitat) {
        for (int i = 0; i < quantitat; i++) {
            List<RespostaAPregunta> respostes = new ArrayList<>();
            double valor = valorBase + (Math.random() - 0.5) * 2;
            valor = Math.max(0, Math.min(100, valor));

            RespostaNumerica rap = new RespostaNumerica(valor, 100, 0);
            respostes.add(rap);

            RespostaAEnquesta re = new RespostaAEnquesta(contestador, enquesta, respostes);
            enquesta.afegirResposta(re);
        }
    }
}
