package gestio.enquestes.domini.models;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

public class UsuariTest {

    private Usuari usuari;

    private static class Tusuari extends Usuari { // Classe concreta per provar la classe abstracta Usuari
        public Tusuari(String idUsuari, String nom, String email, String password) {
            super(idUsuari, nom, email, password);
        }
    }

    @Before
    public  void setUp() {
        usuari = new Tusuari("id1", "Nom1", "inicial@ejemplo.com", "password123");
    }

    @Test
    public void getidUsuari_ok_returnsCorrectId() {
        assertEquals("id1", usuari.getIdUsuari());
    }

    @Test
    public void setidUsuari_ok_updatesId() {
        usuari.setIdUsuari("id2");
        assertEquals("id2", usuari.getIdUsuari());
    }

    @Test
    public void getNom_ok_returnsCorrectName() {
        assertEquals("Nom1", usuari.getNom());
    }

    @Test
    public void setNom_ok_updatesName() {
        usuari.setNom("Nom2");
        assertEquals("Nom2", usuari.getNom());
    }

    @Test
    public void getEmail_ok_returnsCorrectEmail() {
        assertEquals("inicial@ejemplo.com", usuari.getEmail());

    }

    @Test
    public void setEmail_ok_updatesEmail() {
        usuari.setEmail("nuevomail@ejemplo.com");
        assertEquals("nuevomail@ejemplo.com", usuari.getEmail());
    }

    @Test
    public void getPassword_ok_returnsCorrectPassword() {
        assertEquals("password123", usuari.getPassword());
    }

    @Test
    public void setPassword_ok_updatesPassword() {
        usuari.setPassword("newpassword456");
        assertEquals("newpassword456", usuari.getPassword());
    }
}