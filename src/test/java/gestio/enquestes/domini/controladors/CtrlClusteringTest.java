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
import java.util.Map;
import java.util.HashMap;

public class CtrlClusteringTest {

    @Test
    public void testExecutarClusteringAutomatic() {
        Enquesta enquesta = crearEnquestaAmb3Clusters();
        CtrlClustering ctrl = new CtrlClustering();

        // Setup enquestes map
        Map<Integer, Enquesta> enquestes = new HashMap<>();
        enquestes.put(enquesta.getCodiEnquesta(), enquesta);
        ctrl.setEnquestes(enquestes);

        // Executar amb k=null (automàtic) -> k=0 is treated as null/invalid so auto
        // selection runs if logic allows,
        // but wait, executeClustering(int, Integer, ...) handles null.
        // Here we use executeClustering(int, int, String) which converts int to
        // Integer.
        // If we pass 0, inside it checks if k < 1 -> auto selection.
        String id = ctrl.executarClustering(enquesta.getCodiEnquesta(), 0, "kmeans-random");

        assertNotNull(id);
        Clustering c = ctrl.getClustering(id);
        assertNotNull(c);

        // Hauria de trobar 3 clústers
        assertEquals(3, c.getK());
    }

    @Test
    public void testObtenirInfoClusteringAmbRepresentant() {
        Enquesta enquesta = crearEnquestaAmb3Clusters();
        CtrlClustering ctrl = new CtrlClustering();

        Map<Integer, Enquesta> enquestes = new HashMap<>();
        enquestes.put(enquesta.getCodiEnquesta(), enquesta);
        ctrl.setEnquestes(enquestes);

        String id = ctrl.executarClustering(enquesta.getCodiEnquesta(), 3, "kmeans-random");

        Map<String, Object> info = ctrl.obtenirInfoClustering(id);
        assertNotNull(info);

        @SuppressWarnings("unchecked")
        List<Map<String, Object>> clusters = (List<Map<String, Object>>) info.get("clusters");
        assertNotNull(clusters);
        assertEquals(3, clusters.size());

        for (Map<String, Object> cluster : clusters) {
            @SuppressWarnings("unchecked")
            List<String> representantDades = (List<String>) cluster.get("representantDades");
            assertNotNull(representantDades);
            assertFalse(representantDades.isEmpty());
            // Verify format: "QuestionText: Value"
            assertTrue(representantDades.get(0).contains("p1:"));

            // Check nomRepresentant (should be null for KMeans in this test setup as
            // clusters are centroids,
            // but if we had KMedoids it would be there. Let's add a check for key existence
            // or null)
            if (cluster.containsKey("nomRepresentant")) {
                String nom = (String) cluster.get("nomRepresentant");
                assertNotNull(nom);
            }
        }
    }

    @Test
    public void testObtenirInfoClusteringKMedoids() {
        Enquesta enquesta = crearEnquestaAmb3Clusters();
        CtrlClustering ctrl = new CtrlClustering();

        Map<Integer, Enquesta> enquestes = new HashMap<>();
        enquestes.put(enquesta.getCodiEnquesta(), enquesta);
        ctrl.setEnquestes(enquestes);

        String id = ctrl.executarClustering(enquesta.getCodiEnquesta(), 3, "kmedoids-random");

        Map<String, Object> info = ctrl.obtenirInfoClustering(id);

        @SuppressWarnings("unchecked")
        List<Map<String, Object>> clusters = (List<Map<String, Object>>) info.get("clusters");

        for (Map<String, Object> cluster : clusters) {
            Integer medoidIndex = (Integer) cluster.get("representantIndex");
            if (medoidIndex != null) {
                assertTrue(cluster.containsKey("nomRepresentant"));
                String nom = (String) cluster.get("nomRepresentant");
                assertNotNull(nom);
                assertFalse(nom.isEmpty());

                @SuppressWarnings("unchecked")
                List<String> representantDades = (List<String>) cluster.get("representantDades");
                assertNotNull(representantDades);
                assertFalse(representantDades.isEmpty());
                assertTrue(representantDades.get(0).contains("p1:"));
            }
        }
    }

    @Test
    public void testObtenirInfoClusteringAmbRepresentantProper() {
        Enquesta enquesta = crearEnquestaAmb3Clusters();
        CtrlClustering ctrl = new CtrlClustering();

        Map<Integer, Enquesta> enquestes = new HashMap<>();
        enquestes.put(enquesta.getCodiEnquesta(), enquesta);
        ctrl.setEnquestes(enquestes);

        String id = ctrl.executarClustering(enquesta.getCodiEnquesta(), 3, "kmeans-random");

        Map<String, Object> info = ctrl.obtenirInfoClustering(id);

        @SuppressWarnings("unchecked")
        List<Map<String, Object>> clusters = (List<Map<String, Object>>) info.get("clusters");

        for (Map<String, Object> cluster : clusters) {
            // It's K-Means, so no explicit medoid index
            assertNull(cluster.get("representantIndex"));

            // But should have nearest representative (unless cluster is empty, but setup
            // ensures data)
            assertTrue(cluster.containsKey("representantMesProperNom"));
            String nom = (String) cluster.get("representantMesProperNom");
            assertNotNull(nom);
            assertFalse(nom.isEmpty());
        }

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
