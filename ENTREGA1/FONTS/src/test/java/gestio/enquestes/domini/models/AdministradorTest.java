package gestio.enquestes.domini.models;

import org.junit.Before;
import org.junit.Test;

import static org.mockito.Mockito.*;
import static org.junit.Assert.*;

public class AdministradorTest {
    private Administrador administrador;
    private Enquesta mockEnquesta;

    @Before
    public void setUp() {
        administrador = new Administrador("admin1", "Admin Name", "mailadmin@ejemplo.com", "adminpass", "SuperAdmin");
        mockEnquesta = mock(Enquesta.class);
    }

    @Test
    public void constructor_ok_createsObject() {
        assertNotNull(administrador);
        assertEquals("admin1", administrador.getIdUsuari());
        assertEquals("Admin Name", administrador.getNom());
        assertEquals("mailadmin@ejemplo.com", administrador.getEmail());
        assertEquals("adminpass", administrador.getPassword());
        assertEquals("SuperAdmin", administrador.getCodiAdmin());
    }

    @Test
    public void getCodiAdmin_ok_returnsCorrectCode() {
        assertEquals("SuperAdmin", administrador.getCodiAdmin());
    }

    @Test
    public void setCodiAdmin_ok_updatesCode() {
        administrador.setCodiAdmin("MegaAdmin");
        assertEquals("MegaAdmin", administrador.getCodiAdmin());
    }

    @Test
    public void getEnquestes_ok_initiallyEmpty() {
        assertTrue(administrador.getEnquestes().isEmpty());
    }

    @Test
    public void afegirEnquesta_ok_addsEnquesta() {
        administrador.afegirEnquesta(mockEnquesta);
        assertEquals(1, administrador.getEnquestes().size());
        assertTrue(administrador.getEnquestes().contains(mockEnquesta));
    }

    @Test
    public void incrementarEnquestesCreades_ok_incrementsCount() {
        int initial = administrador.getEnquestesCreades();
        administrador.incrementarEnquestesCreades();
        assertEquals(initial + 1, administrador.getEnquestesCreades());
    }

    @Test
    public void incrementarEnquestesActives_ok_incrementsActiveCount() {
        int initial = administrador.getEnquestesActives();
        administrador.incrementarEnquestesActives();
        assertEquals(initial + 1, administrador.getEnquestesActives());
    }

    @Test
    public void decrementarEnquestesActives_ok_decrementsActiveCount() {
        administrador.incrementarEnquestesActives(); // almenys una enquesta activa per evitar valors negatius
        int initial = administrador.getEnquestesActives();
        administrador.decrementarEnquestesActives();
        assertEquals(initial - 1, administrador.getEnquestesActives());
    }

    @Test
    public void getEnquestesCreades_ok_returnsCorrectCount() {
        assertEquals(0, administrador.getEnquestesCreades());
        administrador.incrementarEnquestesCreades();
        assertEquals(1, administrador.getEnquestesCreades());
    }

    @Test
    public void getEnquestesActives_ok_returnsCorrectCount() {
        assertEquals(0, administrador.getEnquestesActives());
        administrador.incrementarEnquestesActives();
        assertEquals(1, administrador.getEnquestesActives());
    }

    //test superclase
    @Test
    public void getEnquestes_ok_returnsCorrectList() {

    }

}