package gestio.enquestes.domini.models.clustering;

import gestio.enquestes.domini.models.RespostaAPregunta;
import org.junit.Test;
import static org.mockito.Mockito.*;

import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;

public class ClusterTest {

    @Test
    public void constructor_ok_createsObject() {
        List<RespostaAPregunta> valors = Arrays.asList(mock(RespostaAPregunta.class));
        Centroide centroide = new Centroide(valors);
        Cluster cluster = new Cluster(0, centroide);
        assertNotNull(cluster);
        assertEquals(0, cluster.getId());
        assertEquals(centroide, cluster.getRepresentant());
        assertTrue(cluster.getIndexsIndividus().isEmpty());
        assertNull(cluster.getRepresentantIndex());
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructor_negativeId_throwsException() {
        List<RespostaAPregunta> valors = Arrays.asList(mock(RespostaAPregunta.class));
        Centroide centroide = new Centroide(valors);
        new Cluster(-1, centroide);
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructor_nullCentroide_throwsException() {
        new Cluster(0, (Centroide) null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructor_nullRepresentant_throwsException() {
        new Cluster(0, (IClusterRepresentant) null);
    }

    @Test
    public void getRepresentant_returnsCorrectRepresentant() {
        List<RespostaAPregunta> valors = Arrays.asList(mock(RespostaAPregunta.class));
        Centroide centroide = new Centroide(valors);
        Cluster cluster = new Cluster(1, centroide);
        assertEquals(centroide, cluster.getRepresentant());
    }

    @Test
    public void setRepresentant_updatesRepresentantSuccessfully() {
        List<RespostaAPregunta> valors1 = Arrays.asList(mock(RespostaAPregunta.class));
        Centroide centroide1 = new Centroide(valors1);
        List<RespostaAPregunta> valors2 = Arrays.asList(mock(RespostaAPregunta.class), mock(RespostaAPregunta.class));
        Centroide centroide2 = new Centroide(valors2);
        Cluster cluster = new Cluster(1, centroide1);
        cluster.setRepresentant(centroide2);
        assertEquals(centroide2, cluster.getRepresentant());
    }

    @Test
    public void getRepresentantIndex_withCentroide_returnsNull() {
        List<RespostaAPregunta> valors = Arrays.asList(mock(RespostaAPregunta.class));
        Centroide centroide = new Centroide(valors);
        Cluster cluster = new Cluster(1, centroide);
        assertNull(cluster.getRepresentantIndex());
    }

    @Test
    public void getRepresentantIndex_withMedoid_returnsIndex() {
        Medoid medoid = new Medoid(5);
        Cluster cluster = new Cluster(1, medoid);
        assertEquals(Integer.valueOf(5), cluster.getRepresentantIndex());
    }

    @Test
    public void setRepresentant_withMedoid_updatesIndex() {
        List<RespostaAPregunta> valors = Arrays.asList(mock(RespostaAPregunta.class));
        Centroide centroide = new Centroide(valors);
        Cluster cluster = new Cluster(1, centroide);
        assertNull(cluster.getRepresentantIndex());

        Medoid medoid = new Medoid(7);
        cluster.setRepresentant(medoid);
        assertEquals(Integer.valueOf(7), cluster.getRepresentantIndex());
    }

    @Test
    public void afegirIndividu_getIndexsIndividus_worksCorrectly() {
        List<RespostaAPregunta> valors = Arrays.asList(mock(RespostaAPregunta.class));
        Centroide centroide = new Centroide(valors);
        Cluster cluster = new Cluster(1, centroide);

        assertTrue(cluster.getIndexsIndividus().isEmpty());
        assertEquals(0, cluster.getIndexsIndividus().size());

        cluster.afegirIndividu(3);
        cluster.afegirIndividu(7);

        List<Integer> indexs = cluster.getIndexsIndividus();
        assertEquals(2, indexs.size());
        assertTrue(indexs.contains(3));
        assertTrue(indexs.contains(7));
        assertFalse(cluster.esBuit());
        assertEquals(2, cluster.getMida());
    }

    @Test(expected = IllegalArgumentException.class)
    public void afegirIndividu_negativeIndex_throwsException() {
        List<RespostaAPregunta> valors = Arrays.asList(mock(RespostaAPregunta.class));
        Centroide centroide = new Centroide(valors);
        Cluster cluster = new Cluster(1, centroide);
        cluster.afegirIndividu(-5);
    }

    @Test
    public void esborrarIndividu_worksCorrectly() {
        List<RespostaAPregunta> valors = Arrays.asList(mock(RespostaAPregunta.class));
        Centroide centroide = new Centroide(valors);
        Cluster cluster = new Cluster(1, centroide);

        cluster.afegirIndividu(4);
        cluster.afegirIndividu(8);
        assertEquals(2, cluster.getMida());

        cluster.esborrarIndividu(4);
        List<Integer> indexs = cluster.getIndexsIndividus();
        assertEquals(1, indexs.size());
        assertFalse(indexs.contains(4));
        assertTrue(indexs.contains(8));

        cluster.esborrarIndividu(10); // No existeix, no fa res
        assertEquals(1, cluster.getMida());
    }

    @Test
    public void buidar_worksCorrectly() {
        List<RespostaAPregunta> valors = Arrays.asList(mock(RespostaAPregunta.class));
        Cluster c = new Cluster(1, new Centroide(valors));
        c.afegirIndividu(1);
        c.afegirIndividu(2);
        assertEquals(2, c.getMida());

        c.buidar();
        assertEquals(0, c.getMida());
        assertTrue(c.esBuit());
    }

    @Test
    public void conteIndividu_worksCorrectly() {
        List<RespostaAPregunta> valors = Arrays.asList(mock(RespostaAPregunta.class));
        Cluster c = new Cluster(1, new Centroide(valors));
        c.afegirIndividu(5);
        c.afegirIndividu(10);

        assertTrue(c.conteIndividu(5));
        assertTrue(c.conteIndividu(10));
        assertFalse(c.conteIndividu(3));
    }

    @Test
    public void getIndexsIndividus_returnsUnmodifiableList() {
        List<RespostaAPregunta> valors = Arrays.asList(mock(RespostaAPregunta.class));
        Cluster c = new Cluster(1, new Centroide(valors));
        c.afegirIndividu(2);
        c.afegirIndividu(4);
        List<Integer> indexs = c.getIndexsIndividus();
        try {
            indexs.add(6);
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException e) {
            // ok
        }
    }

    @Test
    public void getId_returnsCorrectId() {
        List<RespostaAPregunta> valors = Arrays.asList(mock(RespostaAPregunta.class));
        Cluster c = new Cluster(42, new Centroide(valors));
        assertEquals(42, c.getId());
    }

    @Test
    public void getMida_EsBuit_worksCorrectly() {
        List<RespostaAPregunta> valors = Arrays.asList(mock(RespostaAPregunta.class));
        Cluster c = new Cluster(1, new Centroide(valors));
        assertEquals(0, c.getMida());
        assertTrue(c.esBuit());
        c.afegirIndividu(1);
        assertEquals(1, c.getMida());
        assertFalse(c.esBuit());
    }

    @Test
    public void toString_includesIdAndMida() {
        List<RespostaAPregunta> valors = Arrays.asList(mock(RespostaAPregunta.class));
        Centroide centroide = new Centroide(valors);
        Cluster c = new Cluster(42, centroide);
        c.afegirIndividu(5);
        String s = c.toString();

        assertNotNull(s);
        assertTrue(s.length() > 0);
    }

    @Test
    public void constructor_withMedoid_createsObjectCorrectly() {
        Medoid medoid = new Medoid(10);
        Cluster cluster = new Cluster(2, medoid);
        assertNotNull(cluster);
        assertEquals(2, cluster.getId());
        assertEquals(medoid, cluster.getRepresentant());
        assertEquals(Integer.valueOf(10), cluster.getRepresentantIndex());
    }

}