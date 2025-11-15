package gestio.enquestes.domini.models.clustering;



import org.junit.Test;

import java.util.Arrays;

import static org.junit.Assert.*;


public class CentroideTest {

    @Test
    public void constructor_ok_createsObject() {
        double[] coords = {1.0, 2.0, 3.0};
        Centroide centroide = new Centroide(coords);
        assertNotNull(centroide);
        assertArrayEquals(coords, centroide.getCoordenades(), 0.0001);
        assertEquals(3, centroide.getDimensio());
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructor_nullCoordinates_throwsException() {
        new Centroide(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructor_emptyCoordinates_throwsException() {
        new Centroide(new double[]{});
    }

    @Test
    public void getCoordenades_returnsCopy_notReference() {
        double[] coords = {1.0, 2.0, 3.0};
        Centroide centroide = new Centroide(coords);
        double[] returnedCoords = centroide.getCoordenades();
        assertArrayEquals(coords, returnedCoords, 0.0001);
        assertNotSame(coords, returnedCoords);
    }

    @Test
    public void getDimensio_returnsCorrectDimension() {
        double[] coords = {1.0, 2.0, 3.0, 4.0};
        Centroide centroide = new Centroide(coords);
        assertEquals(4, centroide.getDimensio());
    }

    @Test
    public void setCoordenades_updatesCoordinatesSuccessfully() {
        Centroide centroide = new Centroide(new double[]{1.0, 2.0, 3.0, 4.0});
        double [] newCoords = {5.0, 6.0, 7.0, 8.0};
        centroide.setCoordenades(newCoords);
        assertArrayEquals(newCoords, centroide.getCoordenades(), 0.0001);
        assertNotSame(newCoords, centroide.getCoordenades()); //Assegurar que es copia
    }

    @Test(expected = IllegalArgumentException.class)
    public void setCoordenades_nullCoordinates_throwsException() {
        Centroide centroide = new Centroide(new double[]{1.0, 2.0});
        centroide.setCoordenades(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void setCoordenades_emptyCoordinates_throwsException() {
        Centroide centroide = new Centroide(new double[]{1.0, 2.0});
        centroide.setCoordenades(new double[]{});
    }

    @Test(expected = IllegalArgumentException.class)
    public void setCoordenades_WrongDimension_throwsException() {
        Centroide centroide = new Centroide(new double[]{1.0, 2.0, 3.0});
        centroide.setCoordenades(new double[]{4.0, 5.0}); //Dimensió incorrecta
    }

    @Test
    public void toString_returnsExpectedFormat() {
        double[] coords = {1.0, 2.0, 3.0};
        Centroide centroide = new Centroide(coords);
        String expectedString = "Centroide" + Arrays.toString(coords);
        assertEquals(expectedString, centroide.toString());
    }

    @Test
    public void testEquals_sameValues_returnTrue() {
        double[] coords = {1.0, 2.0, 3.0};
        Centroide centroide1 = new Centroide(coords);
        Centroide centroide2 = new Centroide(coords);
        assertEquals(centroide1, centroide2);
        assertEquals(centroide1.hashCode(), centroide2.hashCode());
    }

    @Test
    public void testEquals_differentValues_returnFalse() {
        Centroide centroide1 = new Centroide(new double[]{1.0, 2.0, 3.0});
        Centroide centroide2 = new Centroide(new double[]{4.0, 5.0, 6.0});
        assertNotEquals(centroide1, centroide2);
    }

    @Test
    public void testEquals_testNull_returnFalse() {
        Centroide centroide = new Centroide(new double[]{1.0, 2.0, 3.0});
        assertNotEquals(null, centroide);
    }

    @Test
    public void testEquals_differentClass_returnFalse() {
        Centroide centroide = new Centroide(new double[]{1.0, 2.0, 3.0});
        String notACentroide = "Not a Centroide";
        assertFalse(centroide.equals(notACentroide));
    }

}