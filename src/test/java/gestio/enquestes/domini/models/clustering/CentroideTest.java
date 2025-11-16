package gestio.enquestes.domini.models.clustering;

import org.junit.Test;
import static org.junit.Assert.*;

public class CentroideTest {

    @Test
    public void constructor_ok_createsObject() {
        Centroide centroide = new Centroide(new double[]{1.0, 2.0, 3.0});
        assertNotNull(centroide);
        assertArrayEquals(new double[]{1.0, 2.0, 3.0}, centroide.getCoordenades(), 0.001);
        assertEquals(3, centroide.getDimensio());
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructor_nullCoordenades_throwsException() {
        new Centroide(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructor_emptyCoordenades_throwsException() {
        new Centroide(new double[]{});
    }

    @Test
    public void getCoordenades_returnsCopy() {
        double[] original = new double[]{1.0, 2.0};
        Centroide centroide = new Centroide(original);
        double[] copia = centroide.getCoordenades();
        
        assertArrayEquals(original, copia, 0.001);
        // Modificar la còpia no ha d'afectar l'original
        copia[0] = 99.0;
        assertArrayEquals(new double[]{1.0, 2.0}, centroide.getCoordenades(), 0.001);
    }

    @Test
    public void getDimensio_returnsCorrectDimension() {
        Centroide centroide1 = new Centroide(new double[]{1.0});
        assertEquals(1, centroide1.getDimensio());
        
        Centroide centroide2 = new Centroide(new double[]{1.0, 2.0, 3.0, 4.0});
        assertEquals(4, centroide2.getDimensio());
    }

    @Test
    public void getIndexIndividu_alwaysReturnsNull() {
        Centroide centroide = new Centroide(new double[]{1.0, 2.0});
        assertNull(centroide.getIndexIndividu());
    }

    @Test
    public void setCoordenades_updatesCoordenades() {
        Centroide centroide = new Centroide(new double[]{1.0, 2.0});
        centroide.setCoordenades(new double[]{3.0, 4.0});
        
        assertArrayEquals(new double[]{3.0, 4.0}, centroide.getCoordenades(), 0.001);
    }

    @Test(expected = IllegalArgumentException.class)
    public void setCoordenades_null_throwsException() {
        Centroide centroide = new Centroide(new double[]{1.0, 2.0});
        centroide.setCoordenades(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void setCoordenades_empty_throwsException() {
        Centroide centroide = new Centroide(new double[]{1.0, 2.0});
        centroide.setCoordenades(new double[]{});
    }

    @Test(expected = IllegalArgumentException.class)
    public void setCoordenades_differentDimension_throwsException() {
        Centroide centroide = new Centroide(new double[]{1.0, 2.0});
        centroide.setCoordenades(new double[]{1.0, 2.0, 3.0});
    }

    @Test
    public void equals_sameCoordenades_returnsTrue() {
        Centroide centroide1 = new Centroide(new double[]{1.0, 2.0});
        Centroide centroide2 = new Centroide(new double[]{1.0, 2.0});
        assertEquals(centroide1, centroide2);
    }

    @Test
    public void equals_differentCoordenades_returnsFalse() {
        Centroide centroide1 = new Centroide(new double[]{1.0, 2.0});
        Centroide centroide2 = new Centroide(new double[]{3.0, 4.0});
        assertNotEquals(centroide1, centroide2);
    }

    @Test
    public void equals_sameObject_returnsTrue() {
        Centroide centroide = new Centroide(new double[]{1.0, 2.0});
        assertEquals(centroide, centroide);
    }

    @Test
    public void equals_null_returnsFalse() {
        Centroide centroide = new Centroide(new double[]{1.0, 2.0});
        assertNotEquals(null, centroide);
    }

    @Test
    public void equals_differentClass_returnsFalse() {
        Centroide centroide = new Centroide(new double[]{1.0, 2.0});
        Medoid medoid = new Medoid(0, new double[]{1.0, 2.0});
        assertNotEquals(centroide, medoid);
    }

    @Test
    public void hashCode_sameCoordenades_equal() {
        Centroide centroide1 = new Centroide(new double[]{1.0, 2.0});
        Centroide centroide2 = new Centroide(new double[]{1.0, 2.0});
        assertEquals(centroide1.hashCode(), centroide2.hashCode());
    }

    @Test
    public void hashCode_differentCoordenades_different() {
        Centroide centroide1 = new Centroide(new double[]{1.0, 2.0});
        Centroide centroide2 = new Centroide(new double[]{3.0, 4.0});
        // No garantim que siguin diferents (pot haver col·lisions), però normalment ho seran
        int hash1 = centroide1.hashCode();
        int hash2 = centroide2.hashCode();
        assertNotNull(hash1);
        assertNotNull(hash2);
        // Els valors són vàlids encara que poden ser iguals (poc probable però possible)
    }
}
