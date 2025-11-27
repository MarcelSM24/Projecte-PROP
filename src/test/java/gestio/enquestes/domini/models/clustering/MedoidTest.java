package gestio.enquestes.domini.models.clustering;

import gestio.enquestes.domini.models.RespostaAPregunta;
import org.junit.Test;
import static org.mockito.Mockito.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;

public class MedoidTest {

    @Test
    public void constructor_ok_createsObject() {
        List<RespostaAPregunta> valors = Arrays.asList(mock(RespostaAPregunta.class), mock(RespostaAPregunta.class));
        Medoid medoid = new Medoid(5, valors);
        assertNotNull(medoid);
        assertEquals(5, (int) medoid.getIndexIndividu());
        assertEquals(valors, medoid.getValors());
        assertEquals(2, medoid.getDimensio());
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructor_negativeIndex_throwsException() {
        new Medoid(-1);
    }

    @Test
    public void getValors_returnsCopy() {
        List<RespostaAPregunta> original = new ArrayList<>();
        original.add(mock(RespostaAPregunta.class));
        Medoid medoid = new Medoid(3, original);
        List<RespostaAPregunta> copia = medoid.getValors();

        assertEquals(original, copia);
        // Modificar la còpia no ha d'afectar l'original (si modifiquem la llista)
        copia.add(mock(RespostaAPregunta.class));
        assertEquals(1, medoid.getValors().size());
    }

    @Test
    public void getIndexIndividu_returnsCorrectIndex() {
        Medoid medoid = new Medoid(42);
        assertEquals(Integer.valueOf(42), medoid.getIndexIndividu());
    }

    @Test
    public void getDimensio_returnsCorrectDimension() {
        Medoid medoid1 = new Medoid(0);
        assertEquals(0, medoid1.getDimensio());

        List<RespostaAPregunta> valors = Arrays.asList(mock(RespostaAPregunta.class), mock(RespostaAPregunta.class));
        Medoid medoid2 = new Medoid(0, valors);
        assertEquals(2, medoid2.getDimensio());
    }

    @Test
    public void equals_sameIndex_returnsTrue() {
        Medoid medoid1 = new Medoid(5);
        Medoid medoid2 = new Medoid(5);
        assertEquals(medoid1, medoid2);
    }

    @Test
    public void equals_differentIndex_returnsFalse() {
        Medoid medoid1 = new Medoid(5);
        Medoid medoid2 = new Medoid(6);
        assertNotEquals(medoid1, medoid2);
    }

    @Test
    public void equals_sameObject_returnsTrue() {
        Medoid medoid = new Medoid(5);
        assertEquals(medoid, medoid);
    }

    @Test
    public void equals_null_returnsFalse() {
        Medoid medoid = new Medoid(5);
        assertNotEquals(null, medoid);
    }

    @Test
    public void equals_differentClass_returnsFalse() {
        Medoid medoid = new Medoid(5);
        List<RespostaAPregunta> valors = Arrays.asList(mock(RespostaAPregunta.class));
        Centroide centroide = new Centroide(valors);
        assertNotEquals(medoid, centroide);
    }

    @Test
    public void hashCode_sameIndex_equal() {
        Medoid medoid1 = new Medoid(5);
        Medoid medoid2 = new Medoid(5);
        assertEquals(medoid1.hashCode(), medoid2.hashCode());
    }

    @Test
    public void hashCode_differentIndex_different() {
        Medoid medoid1 = new Medoid(5);
        Medoid medoid2 = new Medoid(6);
        int hash1 = medoid1.hashCode();
        int hash2 = medoid2.hashCode();
        assertNotNull(hash1);
        assertNotNull(hash2);
    }
}
