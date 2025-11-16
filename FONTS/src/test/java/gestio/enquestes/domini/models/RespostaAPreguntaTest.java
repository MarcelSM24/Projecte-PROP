package gestio.enquestes.domini.models;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.List;

/**
 * Proves JUnit 4 per a la jerarquia de classes RespostaAPregunta.
 * Inclou validacions específiques per a cada subclasse.
 */
public class RespostaAPreguntaTest {

    // =======================================================
    //          PROVES DE RESPOSTANUMERICA (VALIDACIONS)
    // =======================================================

    @Test
    public void testRespostaNumerica_CreacioValida() {
        RespostaNumerica rn = new RespostaNumerica(5, 10, 1);
        assertEquals(5, rn.getValorEscollit());
        assertEquals(10, rn.getMax());
        assertEquals(1, rn.getMin());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testRespostaNumerica_CreacioInvalida_ValorMassaBaix() {
        new RespostaNumerica(0, 10, 1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testRespostaNumerica_CreacioInvalida_ValorMassaAlt() {
        new RespostaNumerica(15, 10, 1);
    }

    @Test
    public void testRespostaNumerica_SetValorEscollitValid() {
        RespostaNumerica rn = new RespostaNumerica(5, 10, 1);
        rn.setValorEscollit(8);
        assertEquals(8, rn.getValorEscollit());
    }

    @Test
    public void testRespostaNumerica_SetValorEscollitInvalid() {
        RespostaNumerica rn = new RespostaNumerica(5, 10, 1);
        try {
            rn.setValorEscollit(15);
            fail("S'esperava IllegalArgumentException quan valorEscollit > max.");
        } catch (IllegalArgumentException e) {
            assertEquals(5, rn.getValorEscollit());
        }
    }

    // =======================================================
    //               PROVES DE RESPOSTALLIURE
    // =======================================================

    @Test
    public void testRespostaLliure_CreacioIGetters() {
        RespostaLliure rl = new RespostaLliure("Text de prova");
        assertEquals("Text de prova", rl.getContingut());
        assertEquals("Text de prova", rl.getValorDeResposta());
    }

    @Test
    public void testRespostaLliure_SetContingut() {
        RespostaLliure rl = new RespostaLliure("Inicial");
        rl.setContingut("Modificat");
        assertEquals("Modificat", rl.getContingut());
    }

    // =======================================================
    //        PROVES DE RESPOSTAUNICA NO ORDENADA
    // =======================================================

    @Test
    public void testRespostaUnicaNoOrdenada_Creacio() {
        RespostaUnicaNoOrdenada ru = new RespostaUnicaNoOrdenada(2);
        assertEquals(2, ru.getOpcioEscollida());
        assertEquals(2, ru.getValorDeResposta());
    }

    @Test
    public void testRespostaUnicaNoOrdenada_SetOpcio() {
        RespostaUnicaNoOrdenada ru = new RespostaUnicaNoOrdenada(1);
        ru.setOpcioEscollida(3);
        assertEquals(3, ru.getOpcioEscollida());
    }

    // =======================================================
    //        PROVES DE RESPOSTAUNICA ORDENADA
    // =======================================================

    @Test
    public void testRespostaUnicaOrdenada_Creacio() {
        RespostaUnicaOrdenada ruo = new RespostaUnicaOrdenada(2, 5);
        assertEquals(2, ruo.getOpcioEscollida());
        assertEquals(5, ruo.getNumOpcions());
    }

    @Test
    public void testRespostaUnicaOrdenada_SetOpcioINumOpcions() {
        RespostaUnicaOrdenada ruo = new RespostaUnicaOrdenada(1, 3);
        ruo.setOpcioEscollida(2);
        ruo.setNumOpcions(4);
        assertEquals(2, ruo.getOpcioEscollida());
        assertEquals(4, ruo.getNumOpcions());
    }

    // =======================================================
    //        PROVES DE RESPOSTACONJUNTS NO ORDENADA
    // =======================================================

    @Test
    public void testRespostaConjuntsNoOrdenada_Creacio() {
        List<Integer> opcions = Arrays.asList(1, 3, 5);
        RespostaConjuntsNoOrdenada rcno = new RespostaConjuntsNoOrdenada(opcions, 3);
        assertEquals(3, rcno.getNumOpcions());
        assertEquals(opcions, rcno.getValorDeResposta());
    }

    @Test
    public void testRespostaConjuntsNoOrdenada_SetOpcions() {
        List<Integer> inicials = Arrays.asList(1, 2);
        RespostaConjuntsNoOrdenada rcno = new RespostaConjuntsNoOrdenada(inicials, 2);

        List<Integer> noves = Arrays.asList(3, 4, 5);
        rcno.setOpcionsEscollides(noves, 3);

        assertEquals(3, rcno.getNumOpcions());
        assertEquals(noves, rcno.getOpcionsEscollides());
    }

}
