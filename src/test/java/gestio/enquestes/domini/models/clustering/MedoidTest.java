package gestio.enquestes.domini.models.clustering;

import org.junit.Test;
import static org.junit.Assert.*;

public class MedoidTest {

    @Test
    public void constructor_ok_createsObject() {
        Medoid medoid = new Medoid(5, new double[]{1.0, 2.0, 3.0});
        assertNotNull(medoid);
        assertEquals(5, (int) medoid.getIndexIndividu());
        assertArrayEquals(new double[]{1.0, 2.0, 3.0}, medoid.getCoordenades(), 0.001);
        assertEquals(3, medoid.getDimensio());
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructor_negativeIndex_throwsException() {
        new Medoid(-1, new double[]{1.0, 2.0});
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructor_nullCoordenades_throwsException() {
        new Medoid(0, null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructor_emptyCoordenades_throwsException() {
        new Medoid(0, new double[]{});
    }

    @Test
    public void getCoordenades_returnsCopy() {
        double[] original = new double[]{1.0, 2.0};
        Medoid medoid = new Medoid(3, original);
        double[] copia = medoid.getCoordenades();
        
        assertArrayEquals(original, copia, 0.001);
        // Modificar la còpia no ha d'afectar l'original
        copia[0] = 99.0;
        assertArrayEquals(new double[]{1.0, 2.0}, medoid.getCoordenades(), 0.001);
    }

    @Test
    public void getIndexIndividu_returnsCorrectIndex() {
        Medoid medoid = new Medoid(42, new double[]{1.0});
        assertEquals(Integer.valueOf(42), medoid.getIndexIndividu());
    }

    @Test
    public void getDimensio_returnsCorrectDimension() {
        Medoid medoid1 = new Medoid(0, new double[]{1.0});
        assertEquals(1, medoid1.getDimensio());
        
        Medoid medoid2 = new Medoid(0, new double[]{1.0, 2.0, 3.0, 4.0});
        assertEquals(4, medoid2.getDimensio());
    }

    @Test
    public void setCoordenades_updatesCoordenades() {
        Medoid medoid = new Medoid(5, new double[]{1.0, 2.0});
        medoid.setCoordenades(new double[]{3.0, 4.0});
        
        assertArrayEquals(new double[]{3.0, 4.0}, medoid.getCoordenades(), 0.001);
        // L'índex no ha de canviar
        assertEquals(Integer.valueOf(5), medoid.getIndexIndividu());
    }

    @Test(expected = IllegalArgumentException.class)
    public void setCoordenades_null_throwsException() {
        Medoid medoid = new Medoid(0, new double[]{1.0, 2.0});
        medoid.setCoordenades(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void setCoordenades_empty_throwsException() {
        Medoid medoid = new Medoid(0, new double[]{1.0, 2.0});
        medoid.setCoordenades(new double[]{});
    }

    @Test(expected = IllegalArgumentException.class)
    public void setCoordenades_differentDimension_throwsException() {
        Medoid medoid = new Medoid(0, new double[]{1.0, 2.0});
        medoid.setCoordenades(new double[]{1.0, 2.0, 3.0});
    }

    @Test
    public void actualitzar_updatesBothIndexAndCoordenades() {
        Medoid medoid = new Medoid(5, new double[]{1.0, 2.0});
        medoid.actualitzar(10, new double[]{3.0, 4.0});
        
        assertEquals(Integer.valueOf(10), medoid.getIndexIndividu());
        assertArrayEquals(new double[]{3.0, 4.0}, medoid.getCoordenades(), 0.001);
    }

    @Test(expected = IllegalArgumentException.class)
    public void actualitzar_negativeIndex_throwsException() {
        Medoid medoid = new Medoid(0, new double[]{1.0, 2.0});
        medoid.actualitzar(-1, new double[]{3.0, 4.0});
    }

    @Test(expected = IllegalArgumentException.class)
    public void actualitzar_differentDimension_throwsException() {
        Medoid medoid = new Medoid(0, new double[]{1.0, 2.0});
        medoid.actualitzar(5, new double[]{1.0});
    }

    @Test
    public void equals_sameIndexAndCoordenades_returnsTrue() {
        Medoid medoid1 = new Medoid(5, new double[]{1.0, 2.0});
        Medoid medoid2 = new Medoid(5, new double[]{1.0, 2.0});
        assertEquals(medoid1, medoid2);
    }

    @Test
    public void equals_differentIndex_returnsFalse() {
        Medoid medoid1 = new Medoid(5, new double[]{1.0, 2.0});
        Medoid medoid2 = new Medoid(6, new double[]{1.0, 2.0});
        assertNotEquals(medoid1, medoid2);
    }

    @Test
    public void equals_differentCoordenades_returnsFalse() {
        Medoid medoid1 = new Medoid(5, new double[]{1.0, 2.0});
        Medoid medoid2 = new Medoid(5, new double[]{3.0, 4.0});
        assertNotEquals(medoid1, medoid2);
    }

    @Test
    public void equals_sameObject_returnsTrue() {
        Medoid medoid = new Medoid(5, new double[]{1.0, 2.0});
        assertEquals(medoid, medoid);
    }

    @Test
    public void equals_null_returnsFalse() {
        Medoid medoid = new Medoid(5, new double[]{1.0, 2.0});
        assertNotEquals(null, medoid);
    }

    @Test
    public void equals_differentClass_returnsFalse() {
        Medoid medoid = new Medoid(5, new double[]{1.0, 2.0});
        Centroide centroide = new Centroide(new double[]{1.0, 2.0});
        assertNotEquals(medoid, centroide);
    }

    @Test
    public void hashCode_sameIndexAndCoordenades_equal() {
        Medoid medoid1 = new Medoid(5, new double[]{1.0, 2.0});
        Medoid medoid2 = new Medoid(5, new double[]{1.0, 2.0});
        assertEquals(medoid1.hashCode(), medoid2.hashCode());
    }

    @Test
    public void hashCode_differentIndex_different() {
        Medoid medoid1 = new Medoid(5, new double[]{1.0, 2.0});
        Medoid medoid2 = new Medoid(6, new double[]{1.0, 2.0});
        int hash1 = medoid1.hashCode();
        int hash2 = medoid2.hashCode();
        assertNotNull(hash1);
        assertNotNull(hash2);
    }
}

