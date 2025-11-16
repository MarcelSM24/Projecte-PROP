package gestio.enquestes.domini.models;

import org.junit.Before;
import org.junit.Test;


import static org.junit.Assert.*;
import static org.mockito.Mockito.*;


public class ContestadorTest {

    private Contestador contestador;
    private RespostaAEnquesta mockRespostaAEnquesta;

    @Before
    public void setUp() {
        contestador = new Contestador("contestador1", "Contestador name", "mailcontestador@ejemplo.com", "passcontestador");
        mockRespostaAEnquesta = mock(RespostaAEnquesta.class);
    }

    @Test
    public void constructor_ok_createsObject() {
        assertNotNull(contestador);
        assertEquals("contestador1", contestador.getIdUsuari());
        assertEquals("Contestador name", contestador.getNom());
        assertEquals("mailcontestador@ejemplo.com", contestador.getEmail());
        assertEquals("passcontestador", contestador.getPassword());
        assertEquals(0, contestador.getEnquestesContestades());
        assertTrue(contestador.getRespostes().isEmpty());
    }

    @Test
    public void getEnquestesContestades_ok_initiallyZero() {
        assertEquals(0, contestador.getEnquestesContestades());
    }

    @Test
    public void incrementarEnquestesContestades_ok_incrementsCountAndGetsOK() {
        contestador.incrementarEnquestesContestades();
        assertEquals(1, contestador.getEnquestesContestades());
        contestador.incrementarEnquestesContestades();
        assertEquals(2, contestador.getEnquestesContestades());
    }

    @Test
    public void getRespostes_ok_initiallyEmpty() {
        assertTrue(contestador.getRespostes().isEmpty());
    }

    @Test
    public void afegirResposta_ok_addsResposta() {
        contestador.afegirResposta(mockRespostaAEnquesta);
        assertEquals(1, contestador.getRespostes().size());
        assertTrue(contestador.getRespostes().contains(mockRespostaAEnquesta));
    }
}