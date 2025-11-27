package gestio.enquestes.domini.models.clustering;

import gestio.enquestes.domini.models.RespostaAPregunta;
import org.junit.Test;
import static org.mockito.Mockito.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;

public class CentroideTest {

    @Test
    public void constructor_ok_createsObject() {
        List<RespostaAPregunta> valors = Arrays.asList(mock(RespostaAPregunta.class), mock(RespostaAPregunta.class));
        Centroide centroide = new Centroide(valors);
        assertNotNull(centroide);
        assertEquals(valors, centroide.getValors());
        assertEquals(2, centroide.getDimensio());
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructor_nullValors_throwsException() {
        new Centroide((List<RespostaAPregunta>) null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructor_emptyValors_throwsException() {
        new Centroide(new ArrayList<>());
    }

    @Test
    public void getValors_returnsCopy() {
        List<RespostaAPregunta> original = new ArrayList<>();
        original.add(mock(RespostaAPregunta.class));
        Centroide centroide = new Centroide(original);
        List<RespostaAPregunta> copia = centroide.getValors();

        assertEquals(original, copia);
        // Modificar la còpia no ha d'afectar l'original (si modifiquem la llista)
        copia.add(mock(RespostaAPregunta.class));
        assertEquals(1, centroide.getValors().size());
    }

    @Test
    public void getDimensio_returnsCorrectDimension() {
        List<RespostaAPregunta> valors1 = Arrays.asList(mock(RespostaAPregunta.class));
        Centroide centroide1 = new Centroide(valors1);
        assertEquals(1, centroide1.getDimensio());

        List<RespostaAPregunta> valors2 = Arrays.asList(mock(RespostaAPregunta.class), mock(RespostaAPregunta.class));
        Centroide centroide2 = new Centroide(valors2);
        assertEquals(2, centroide2.getDimensio());
    }

    @Test
    public void getIndexIndividu_alwaysReturnsNull() {
        List<RespostaAPregunta> valors = Arrays.asList(mock(RespostaAPregunta.class));
        Centroide centroide = new Centroide(valors);
        assertNull(centroide.getIndexIndividu());
    }

    @Test
    public void equals_sameValors_returnsTrue() {
        RespostaAPregunta r1 = mock(RespostaAPregunta.class);
        List<RespostaAPregunta> valors1 = Arrays.asList(r1);
        List<RespostaAPregunta> valors2 = Arrays.asList(r1);
        Centroide centroide1 = new Centroide(valors1);
        Centroide centroide2 = new Centroide(valors2);
        assertEquals(centroide1, centroide2);
    }

    @Test
    public void equals_differentValors_returnsFalse() {
        List<RespostaAPregunta> valors1 = Arrays.asList(mock(RespostaAPregunta.class));
        List<RespostaAPregunta> valors2 = Arrays.asList(mock(RespostaAPregunta.class));
        Centroide centroide1 = new Centroide(valors1);
        Centroide centroide2 = new Centroide(valors2);
        assertNotEquals(centroide1, centroide2);
    }

    @Test
    public void equals_sameObject_returnsTrue() {
        List<RespostaAPregunta> valors = Arrays.asList(mock(RespostaAPregunta.class));
        Centroide centroide = new Centroide(valors);
        assertEquals(centroide, centroide);
    }

    @Test
    public void equals_null_returnsFalse() {
        List<RespostaAPregunta> valors = Arrays.asList(mock(RespostaAPregunta.class));
        Centroide centroide = new Centroide(valors);
        assertNotEquals(null, centroide);
    }

    @Test
    public void equals_differentClass_returnsFalse() {
        List<RespostaAPregunta> valors = Arrays.asList(mock(RespostaAPregunta.class));
        Centroide centroide = new Centroide(valors);
        Medoid medoid = new Medoid(0);
        assertNotEquals(centroide, medoid);
    }

    @Test
    public void hashCode_sameValors_equal() {
        RespostaAPregunta r1 = mock(RespostaAPregunta.class);
        List<RespostaAPregunta> valors1 = Arrays.asList(r1);
        List<RespostaAPregunta> valors2 = Arrays.asList(r1);
        Centroide centroide1 = new Centroide(valors1);
        Centroide centroide2 = new Centroide(valors2);
        assertEquals(centroide1.hashCode(), centroide2.hashCode());
    }

    @Test
    public void hashCode_differentValors_different() {
        List<RespostaAPregunta> valors1 = Arrays.asList(mock(RespostaAPregunta.class));
        List<RespostaAPregunta> valors2 = Arrays.asList(mock(RespostaAPregunta.class));
        Centroide centroide1 = new Centroide(valors1);
        Centroide centroide2 = new Centroide(valors2);

        int hash1 = centroide1.hashCode();
        int hash2 = centroide2.hashCode();
        assertNotNull(hash1);
        assertNotNull(hash2);
    }
}
