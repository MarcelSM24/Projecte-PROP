package gestio.enquestes.domini.controladors;

import gestio.enquestes.domini.models.Categoria;
import gestio.enquestes.domini.models.Contestador;
import gestio.enquestes.domini.models.Enquesta;
import gestio.enquestes.domini.models.PreguntaNumerica;
import gestio.enquestes.domini.models.RespostaAEnquesta;
import gestio.enquestes.domini.models.RespostaAPregunta;
import gestio.enquestes.domini.models.RespostaNumerica;
import gestio.enquestes.domini.models.clustering.Clustering;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.List;

public class CtrlClusteringTest {

    @Test
    public void testExecutarClusteringAutomatic() {
        Enquesta enquesta = crearEnquestaAmb3Clusters();
        CtrlClustering ctrl = new CtrlClustering();

        // Executar amb k=null (automàtic)
        String id = null;
        id = ctrl.executarClustering(enquesta.getCodiEnquesta(), 0, "kmeans-random");

        assertNotNull(id);
        Clustering c = ctrl.getClustering(id);
        assertNotNull(c);

        // Hauria de trobar 3 clústers
        assertEquals(3, c.getK());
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
