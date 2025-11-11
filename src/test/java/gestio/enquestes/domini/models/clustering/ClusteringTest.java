package gestio.enquestes.domini.models.clustering;

import gestio.enquestes.domini.models.Pregunta;
import gestio.enquestes.domini.models.Enquesta;
import gestio.enquestes.domini.models.clustering.distancies.IDistancia;
import gestio.enquestes.domini.models.clustering.distancies.TipusDistancia;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;




public class ClusteringTest {

    private Enquesta mockEnquesta;
    private IDistancia mockDistancia;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        //mock Enquesta
        mockEnquesta = Mockito.mock(Enquesta.class);
        when(mockEnquesta.getNumRespostes()).thenReturn(10);
        Pregunta p1 = mock(Pregunta.class);
        Pregunta p2 = mock(Pregunta.class);
        List<Pregunta> preguntas = Arrays.asList(p1, p2, mock(Pregunta.class));
        when(mockEnquesta.getPreguntes()).thenReturn(preguntas);
        //mock IDistancia
        mockDistancia = mock(IDistancia.class);
        when(mockDistancia.getTipus()).thenReturn(TipusDistancia.EUCLIDIANA);
    }

    @Test
    public void constructor_ok_createsObject() {
        Clustering clustering = new Clustering(3, mockEnquesta, mockDistancia);
        assertNotNull(clustering);
        assertEquals(3, clustering.getK());
        assertEquals(mockEnquesta, clustering.getEnquesta());
        assertEquals(mockDistancia, clustering.getFuncioDistancia());
        assertTrue(clustering.getClusters().isEmpty());
        assertNull(clustering.getCoeficientSilhouette());
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructor_invalidK_throwsException() {
        new Clustering(0, mockEnquesta, mockDistancia);
    }


    @Test(expected = IllegalArgumentException.class)
    public void constructor_nullEnquesta_throwsException() {
        new Clustering(3, null, mockDistancia);
    }


    @Test(expected = IllegalArgumentException.class)
    public void constructor_enquestaEmpty_throwsException() {
        Enquesta emptyEnquesta = Mockito.mock(Enquesta.class);
        when(emptyEnquesta.getNumRespostes()).thenReturn(0);
        when(emptyEnquesta.getPreguntes()).thenReturn(Collections.emptyList());
        new Clustering(3, emptyEnquesta, mockDistancia);
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructor_kGreaterThanNumIndividus_throwsException() {
        //el mock devuelve 10, 10 < 15 => exception
        new Clustering(15, mockEnquesta, mockDistancia);
    }


    @Test(expected = IllegalArgumentException.class)
    public void constructor_nullDistancia_throwsException() {
        new Clustering(3, mockEnquesta, null);
    }


    @Test(expected = IllegalArgumentException.class)
    public void afegirCluster_nullCluster_throwsException() {
            Clustering clustering = new Clustering(3, mockEnquesta, mockDistancia);
            clustering.afegirCluster(null);
    }

    @Test
    public void agegirCluster_validCluster_addsCluster() {
        Clustering clustering = new Clustering(3, mockEnquesta, mockDistancia);
        Cluster mockCluster = Mockito.mock(Cluster.class);
        clustering.afegirCluster(mockCluster);
        assertEquals(1, clustering.getClusters().size());
        assertSame(mockCluster, clustering.getClusters().getFirst());
    }

    @Test(expected = IllegalArgumentException.class)
    public void setClusters_nullList_throwsException() {
        Clustering clustering = new Clustering(3, mockEnquesta, mockDistancia);
        clustering.setClusters(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void setClusters_sizeMismach_throwsException() {
        Clustering clustering = new Clustering(3, mockEnquesta, mockDistancia);
        List<Cluster> wrongSizeList = Arrays.asList(Mockito.mock(Cluster.class), Mockito.mock(Cluster.class));
        clustering.setClusters(wrongSizeList); //la llista te 2 elements, k=3
    }

    @Test
    public void setClusters_validList_setsClusters() {
        Clustering clustering = new Clustering(2, mockEnquesta, mockDistancia);
        Cluster mockCluster1 = Mockito.mock(Cluster.class);
        Cluster mockCluster2 = Mockito.mock(Cluster.class);
        List<Cluster> clusterList = Arrays.asList(mockCluster1, mockCluster2);
        clustering.setClusters(clusterList);
        assertEquals(2, clustering.getClusters().size());
        assertTrue(clustering.getClusters().contains(mockCluster1));
        assertTrue(clustering.getClusters().contains(mockCluster2));
    }


    @Test
    public void getK() {
    }

    @Test
    public void getEnquesta() {
    }

    @Test
    public void getVectorIndividu_indexOK_ReturnsArrayWithPreguntaSize() {
        //getPreguntes devuelve 2 objetos
        Clustering clustering = new Clustering(3, mockEnquesta, mockDistancia);
        double[] vector = clustering.getVectorIndividu(5);
        assertNotNull(vector);
        assertEquals(mockEnquesta.getPreguntes().size(), vector.length);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void getVectorIndividu_indexNegative_throwsException() {
        Clustering clustering = new Clustering(3, mockEnquesta, mockDistancia);
        clustering.getVectorIndividu(-1);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void getVectorIndividu_indexTooHigh_throwsException() {
        Clustering clustering = new Clustering(3, mockEnquesta, mockDistancia);
        clustering.getVectorIndividu(10); //10 es igual al num de individuos, fuera de rang
    }

    @Test
    public void getNumIndividus() {
    }

    @Test
    public void getFuncioDistancia() {
    }

    @Test
    public void getTipusDistancia() {
    }

    @Test
    public void setCoefficientSilhouette_validValue_setsValue() {
        Clustering clustering = new Clustering(3, mockEnquesta, mockDistancia);
        clustering.setCoeficientSilhouette(0.75);
        assertEquals(Double.valueOf(0.75), clustering.getCoeficientSilhouette());
    }

    @Test(expected = IllegalArgumentException.class)
    public void setCoeficientSilhouette_outOfRange_throws() {
        Clustering c = new Clustering(2, mockEnquesta, mockDistancia);
        c.setCoeficientSilhouette(2.0); // fuera de [-1,1]
    }

    @Test
    public void getClusterDeIndividu_indexInCluster_returnsCluster() {
        Clustering c = new Clustering(2, mockEnquesta, mockDistancia);
        Cluster cluster = mock(Cluster.class);
        // simulamos que el cluster contiene al individuo 1
        when(cluster.conteIndividu(1)).thenReturn(true);
        c.afegirCluster(cluster);
        Cluster found = c.getClusterDeIndividu(1);
        assertNotNull(found);
        assertSame(cluster, found);
    }

    @Test
    public void getClusterDeIndividu_indexNotInCluster_returnsNull() {
        Clustering c = new Clustering(2, mockEnquesta, mockDistancia);
        Cluster cluster = mock(Cluster.class);
        // simulamos que el cluster no contiene al individuo 1
        when(cluster.conteIndividu(1)).thenReturn(false);
        c.afegirCluster(cluster);
        Cluster found = c.getClusterDeIndividu(1);
        assertNull(found);
    }

    @Test
    public void toString_containsKeyFields() {
        Clustering c = new Clustering(2, mockEnquesta, mockDistancia);
        // añadimos clusters para que el tamaño cambie
        c.afegirCluster(mock(Cluster.class));
        c.afegirCluster(mock(Cluster.class));
        c.setCoeficientSilhouette(0.1);
        String s = c.toString();
        assertTrue(s.contains("k=" + c.getK()));
        assertTrue(s.contains("clusters=" + c.getClusters().size()));
        assertTrue(s.contains("coeficientSilhouette=") || s.contains("coeficientSilhouette")); // al menos aparece la etiqueta
    }
}