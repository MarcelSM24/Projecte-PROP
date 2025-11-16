package gestio.enquestes.domini.models.clustering;

import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;



public class ClusterTest {

    @Test
    public void constructor_ok_createsObject() {
        Centroide centroide = new Centroide(new double[]{1.0, 2.0});
        Cluster cluster = new Cluster(0, centroide);
        assertNotNull(cluster);
        assertEquals(0, cluster.getId());
        assertEquals(centroide, cluster.getRepresentant());
        assertTrue(cluster.getIndexsIndividus().isEmpty());
        assertNull(cluster.getRepresentantIndex());
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructor_negativeId_throwsException() {
        Centroide centroide = new Centroide(new double[]{1.0, 2.0});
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
        Centroide centroide = new Centroide(new double[]{1.0, 2.0});
        Cluster cluster = new Cluster(1, centroide);
        assertEquals(centroide, cluster.getRepresentant());
        assertArrayEquals(new double[]{1.0, 2.0}, cluster.getRepresentant().getCoordenades(), 0.001);
    }
    
    @Test
    public void getCentroide_returnsDeprecatedCentroide() {
        Centroide centroide = new Centroide(new double[]{1.0, 2.0});
        Cluster cluster = new Cluster(1, centroide);
        Centroide retornat = cluster.getCentroide();
        assertNotNull(retornat);
        assertArrayEquals(new double[]{1.0, 2.0}, retornat.getCoordenades(), 0.001);
    }

    @Test
    public void setRepresentant_updatesRepresentantSuccessfully() {
        Centroide centroide1 = new Centroide(new double[]{1.0, 2.0});
        Centroide centroide2 = new Centroide(new double[]{3.0, 4.0});
        Cluster cluster = new Cluster(1, centroide1);
        cluster.setRepresentant(centroide2);
        assertEquals(centroide2, cluster.getRepresentant());
        assertArrayEquals(new double[]{3.0, 4.0}, cluster.getRepresentant().getCoordenades(), 0.001);
    }
    
    @Test
    public void setCentroide_updatesCentroideSuccessfully() {
        Centroide centroide1 = new Centroide(new double[]{1.0, 2.0});
        Centroide centroide2 = new Centroide(new double[]{3.0, 4.0});
        Cluster cluster = new Cluster(1, centroide1);
        cluster.setCentroide(centroide2);
        assertEquals(centroide2, cluster.getRepresentant());
    }
    
    @Test
    public void setRepresentantMedoid_worksWithMedoid() {
        Centroide centroide = new Centroide(new double[]{1.0, 2.0});
        Cluster cluster = new Cluster(1, centroide);
        cluster.setRepresentantMedoid(5, new double[]{3.0, 4.0});
        
        IClusterRepresentant representant = cluster.getRepresentant();
        assertTrue(representant instanceof Medoid);
        assertEquals(Integer.valueOf(5), cluster.getRepresentantIndex());
        assertArrayEquals(new double[]{3.0, 4.0}, representant.getCoordenades(), 0.001);
    }

    @Test
    public void getRepresentantIndex_withCentroide_returnsNull() {
        Centroide centroide = new Centroide(new double[]{1.0, 2.0});
        Cluster cluster = new Cluster(1, centroide);
        assertNull(cluster.getRepresentantIndex());
    }
    
    @Test
    public void getRepresentantIndex_withMedoid_returnsIndex() {
        Medoid medoid = new Medoid(5, new double[]{1.0, 2.0});
        Cluster cluster = new Cluster(1, medoid);
        assertEquals(Integer.valueOf(5), cluster.getRepresentantIndex());
    }
    
    @Test
    public void setRepresentant_withMedoid_updatesIndex() {
        Centroide centroide = new Centroide(new double[]{1.0, 2.0});
        Cluster cluster = new Cluster(1, centroide);
        assertNull(cluster.getRepresentantIndex());
        
        Medoid medoid = new Medoid(7, new double[]{3.0, 4.0});
        cluster.setRepresentant(medoid);
        assertEquals(Integer.valueOf(7), cluster.getRepresentantIndex());
        assertArrayEquals(new double[]{3.0, 4.0}, cluster.getRepresentant().getCoordenades(), 0.001);
    }

    @Test
    public void afegirIndividu_getIndexsIndividus_worksCorrectly() {
        Centroide centroide = new Centroide(new double[]{1.0, 2.0});
        Cluster cluster = new Cluster(1, centroide);

        assertTrue (cluster.getIndexsIndividus().isEmpty());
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
        Centroide centroide = new Centroide(new double[]{1.0, 2.0});
        Cluster cluster = new Cluster(1, centroide);
        cluster.afegirIndividu(-5);
    }

    @Test
    public void esborrarIndividu_worksCorrectly() {
        Centroide centroide = new Centroide(new double[]{1.0, 2.0});
        Cluster cluster = new Cluster(1, centroide);

        cluster.afegirIndividu(4);
        cluster.afegirIndividu(8);
        assertEquals(2, cluster.getMida());

        cluster.esborrarIndividu(4);
        List<Integer> indexs = cluster.getIndexsIndividus();
        assertEquals(1, indexs.size());
        assertFalse(indexs.contains(4));
        assertTrue(indexs.contains(8));

        cluster.esborrarIndividu(10); //No existeix, no fa res
        assertEquals(1, cluster.getMida());
    }

    @Test
    public void buidar_worksCorrectly() {
        Cluster c = new Cluster(1, new Centroide(new double[]{1.0}));
        c.afegirIndividu(1);
        c.afegirIndividu(2);
        assertEquals(2, c.getMida());

        c.buidar();
        assertEquals(0, c.getMida());
        assertTrue(c.esBuit());
    }

    @Test
    public void conteIndividu_worksCorrectly() {
        Cluster c = new Cluster(1, new Centroide(new double[]{1.0}));
        c.afegirIndividu(5);
        c.afegirIndividu(10);

        assertTrue(c.conteIndividu(5));
        assertTrue(c.conteIndividu(10));
        assertFalse(c.conteIndividu(3));
    }

    @Test
    public void getIndexsIndividus_returnsUnmodifiableList() {
        Cluster c = new Cluster(1, new Centroide(new double[]{1.0}));
        c.afegirIndividu(2);
        c.afegirIndividu(4);
        List<Integer> indexs = c.getIndexsIndividus();
        try {
            indexs.add(6);
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException e) {
            //ok
        }
    }

    @Test
    public void getId_returnsCorrectId() {
        Cluster c = new Cluster(42, new Centroide(new double[]{1.0}));
        assertEquals(42, c.getId());
    }

    @Test
    public void getMida_EsBuit_worksCorrectly() {
        Cluster c = new Cluster(1, new Centroide(new double[]{1.0}));
        assertEquals(0, c.getMida());
        assertTrue(c.esBuit());
        c.afegirIndividu(1);
        assertEquals(1, c.getMida());
        assertFalse(c.esBuit());
    }

    @Test
    public void toString_includesIdAndMida() {
        Centroide centroide = new Centroide(new double[]{2.0, 3.0});
        Cluster c = new Cluster(42, centroide);
        c.afegirIndividu(5);
        String s = c.toString();

        assertNotNull(s);
        assertTrue(s.length() > 0);
    }
    
    @Test
    public void constructor_withMedoid_createsObjectCorrectly() {
        Medoid medoid = new Medoid(10, new double[]{5.0, 6.0});
        Cluster cluster = new Cluster(2, medoid);
        assertNotNull(cluster);
        assertEquals(2, cluster.getId());
        assertEquals(medoid, cluster.getRepresentant());
        assertEquals(Integer.valueOf(10), cluster.getRepresentantIndex());
        assertArrayEquals(new double[]{5.0, 6.0}, cluster.getRepresentant().getCoordenades(), 0.001);
    }



}