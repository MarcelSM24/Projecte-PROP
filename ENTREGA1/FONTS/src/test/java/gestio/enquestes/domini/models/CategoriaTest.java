package gestio.enquestes.domini.models;

import org.junit.Test;
import static org.junit.Assert.*;

public class CategoriaTest {

    @Test
    public void testConstructorNomIvalorDescripcio() {
        Categoria cat = new Categoria("Serveis", "Descripció de proves");
        assertEquals("Serveis", cat.getNom());
        assertEquals("Descripció de proves", cat.getDescripcio());
    }

    @Test
    public void testConstructorNomNomés() {
        Categoria cat = new Categoria("Altres");
        assertEquals("Altres", cat.getNom());
        assertEquals("", cat.getDescripcio());
    }

    @Test
    public void testConstructorNomNull() {
        assertThrows(IllegalArgumentException.class, () -> new Categoria(null));
    }

    @Test
    public void testConstructorNomBuit() {
        assertThrows(IllegalArgumentException.class, () -> new Categoria("   "));
    }

    @Test
    public void testSetDescripcio() {
        Categoria cat = new Categoria("Serveis");
        assertEquals("", cat.getDescripcio());

        cat.setDescripcio("Nova descripció");
        assertEquals("Nova descripció", cat.getDescripcio());

        cat.setDescripcio(null);
        assertEquals("", cat.getDescripcio());
    }

    @Test
    public void testEqualsIHashCode() {
        Categoria cat1 = new Categoria("Serveis");
        Categoria cat2 = new Categoria("Serveis");
        Categoria cat3 = new Categoria("altres");

        assertEquals(cat1, cat2);
        assertEquals(cat1.hashCode(), cat2.hashCode());

        assertNotEquals(cat1, cat3);
        assertNotEquals(cat1.hashCode(), cat3.hashCode());
    }

    @Test
    public void testEqualsCaseInsensitive() {
        Categoria cat1 = new Categoria("Serveis");
        Categoria cat2 = new Categoria("sErvEis");

        assertEquals(cat1, cat2);
        assertEquals(cat1.hashCode(), cat2.hashCode());
    }
}

