package gestio.enquestes.domini.models;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.List;

/**
 * Proves JUnit 4 per a la jerarquia de classes Pregunta.
 * Inclou validacions de rang i proves polimòrfiques.
 */
public class PreguntaTest {

    private Enquesta enquestaDummy;
    private static final String ENUNCIAT_BASE = "Enunciat de prova";

    @Before

    public void setUp() {
        Categoria categoriaDummy = new Categoria("T");
        enquestaDummy = new Enquesta("E001", "Enquesta de prova", categoriaDummy, "S");
    }

    // =======================================================
    //     TESTS PER A LA CLASSE BASE PREGUNTA
    // =======================================================

    @Test
    public void testSetEnunciatPregunta_Valid() {
        PreguntaLliure pl = new PreguntaLliure(ENUNCIAT_BASE, enquestaDummy);
        pl.setEnunciatPregunta("Nou enunciat");
        assertEquals("Nou enunciat", pl.getEnunciatPregunta());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testSetEnunciatPregunta_Null() {
        PreguntaLliure pl = new PreguntaLliure(ENUNCIAT_BASE, enquestaDummy);
        pl.setEnunciatPregunta(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testSetEnunciatPregunta_Empty() {
        PreguntaLliure pl = new PreguntaLliure(ENUNCIAT_BASE, enquestaDummy);
        pl.setEnunciatPregunta("");
    }

    // =======================================================
    //          PROVES DE PREGUNTANUMERICA (VALIDACIONS)
    // =======================================================

    @Test
    public void testPreguntaNumerica_CreacioValida() {
        PreguntaNumerica pn = new PreguntaNumerica(ENUNCIAT_BASE, enquestaDummy, 1, 10);
        assertEquals("PreguntaNumerica", pn.getTipusPregunta());
        assertEquals(1, pn.getValorMin());
        assertEquals(10, pn.getValorMax());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testPreguntaNumerica_MinIgualMax() {
        new PreguntaNumerica(ENUNCIAT_BASE, enquestaDummy, 5, 5);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testPreguntaNumerica_MinMajorMax() {
        new PreguntaNumerica(ENUNCIAT_BASE, enquestaDummy, 10, 5);
    }

    @Test
    public void testPreguntaNumerica_SetValorMinValida() {
        PreguntaNumerica pn = new PreguntaNumerica(ENUNCIAT_BASE, enquestaDummy, 1, 10);
        pn.setValorMin(5);
        assertEquals(5, pn.getValorMin());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testPreguntaNumerica_SetValorMinInvalida() {
        PreguntaNumerica pn = new PreguntaNumerica(ENUNCIAT_BASE, enquestaDummy, 1, 10);
        pn.setValorMin(15); // min > max
    }

    @Test
    public void testPreguntaNumerica_SetValorMaxValida() {
        PreguntaNumerica pn = new PreguntaNumerica(ENUNCIAT_BASE, enquestaDummy, 1, 10);
        pn.setValorMax(15);
        assertEquals(15, pn.getValorMax());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testPreguntaNumerica_SetValorMaxInvalida() {
        PreguntaNumerica pn = new PreguntaNumerica(ENUNCIAT_BASE, enquestaDummy, 5, 15);
        pn.setValorMax(4); // max < min
    }

    // =======================================================
    //          PROVES DE PREGUNTALLIURE
    // =======================================================

    @Test
    public void testPreguntaLliure_CreacioValida() {
        PreguntaLliure pl = new PreguntaLliure(ENUNCIAT_BASE, enquestaDummy);
        assertEquals("PreguntaLliure", pl.getTipusPregunta());
        assertEquals(ENUNCIAT_BASE, pl.getEnunciatPregunta());
        assertEquals(enquestaDummy, pl.getEnquesta());
    }


    // =======================================================
    //     PROVES DE PREGUNTAUNICA NO ORDENADA
    // =======================================================

    @Test
    public void testPreguntaUnicaNoOrdenada_Creacio() {
        List<String> opcions = Arrays.asList("A", "B", "C");
        PreguntaUnicaNoOrdenada puo = new PreguntaUnicaNoOrdenada(ENUNCIAT_BASE, enquestaDummy, opcions);

        assertEquals("PreguntaUnicaNoOrdenada", puo.getTipusPregunta());
        assertEquals(3, puo.getNumOpcions());
        assertEquals(opcions, puo.getOpcions());
    }

    @Test
    public void testPreguntaUnicaNoOrdenada_SetOpcions() {
        List<String> inicials = Arrays.asList("A", "B");
        PreguntaUnicaNoOrdenada puo = new PreguntaUnicaNoOrdenada(ENUNCIAT_BASE, enquestaDummy, inicials);

        List<String> noves = Arrays.asList("C", "D", "E");
        puo.setOpcions(noves);
        assertEquals(3, puo.getNumOpcions());
        assertEquals("E", puo.getOpcions().get(2));
    }

    // =======================================================
    //     PROVES DE PREGUNTAUNICA ORDENADA
    // =======================================================

    @Test
    public void testPreguntaUnicaOrdenada_Creacio() {
        List<String> opcions = Arrays.asList("A", "B", "C");
        PreguntaUnicaOrdenada puo = new PreguntaUnicaOrdenada(ENUNCIAT_BASE, enquestaDummy, opcions);

        assertEquals("PreguntaUnicaOrdenada", puo.getTipusPregunta());
        assertEquals(3, puo.getNumOpcions());
        assertEquals("B", puo.getOpcions().get(1));
    }

    @Test
    public void testPreguntaUnicaOrdenada_SetOpcions() {
        List<String> inicials = Arrays.asList("A", "B");
        PreguntaUnicaOrdenada puo = new PreguntaUnicaOrdenada(ENUNCIAT_BASE, enquestaDummy, inicials);

        List<String> noves = Arrays.asList("X", "Y", "Z");
        puo.setOpcions(noves);
        assertEquals(3, puo.getNumOpcions());
        assertEquals("Z", puo.getOpcions().get(2));
    }

    // =======================================================
    //     PROVES DE PREGUNTACONJUNTS NO ORDENADA
    // =======================================================

    @Test
    public void testPreguntaConjuntsNoOrdenada_Creacio() {
        List<String> opcions = Arrays.asList("1", "2", "3");
        PreguntaConjuntsNoOrdenada pcno = new PreguntaConjuntsNoOrdenada(ENUNCIAT_BASE, enquestaDummy, opcions);

        assertEquals("PreguntaConjuntsNoOrdenada", pcno.getTipusPregunta());
        assertEquals(3, pcno.getNumOpcions());
        assertEquals(opcions, pcno.getOpcions());
    }

    @Test
    public void testPreguntaConjuntsNoOrdenada_SetOpcions() {
        List<String> inicials = Arrays.asList("A", "B");
        PreguntaConjuntsNoOrdenada pcno = new PreguntaConjuntsNoOrdenada(ENUNCIAT_BASE, enquestaDummy, inicials);

        List<String> noves = Arrays.asList("C", "D", "E", "F");
        pcno.setOpcions(noves);

        assertEquals(4, pcno.getNumOpcions());
        assertEquals("F", pcno.getOpcions().get(3));
    }

}
