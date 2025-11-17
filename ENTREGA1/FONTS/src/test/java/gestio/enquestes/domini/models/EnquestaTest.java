package gestio.enquestes.domini.models;

import org.junit.Before;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class EnquestaTest {

    private Categoria cat;
    private Enquesta enq;

    @Before
    public void setUp() {
       // Categoria categoriaDummy = new Categoria("T");
        cat = new Categoria("Serveis");
        enq = new Enquesta("Titol prova", "Descripcio prova", cat, "admin");
    }

    @Test
    public void testGetCodiEnquesta() {
        Enquesta e2 = new Enquesta("Altres", "Desc", cat, "admin");
        assertTrue(e2.getCodiEnquesta() > enq.getCodiEnquesta());
    }

    @Test
    public void testGetTitol() {
        assertEquals("Titol prova", enq.getTitol());
    }

    @Test
    public void testGetDescripcio() {
        assertEquals("Descripcio prova", enq.getDescripcio());
    }

    @Test
    public void testGetCategoria() {
        assertEquals(cat, enq.getCategoria());
        assertEquals("Serveis", enq.getCategoria().getNom());
    }

    @Test
    public void testGetCreador() {
        assertEquals("admin", enq.getCreador());
    }

    @Test
    public void testGetEstat() {
        assertEquals(TipusEstat.ACTIVA, enq.getEstat());
    }

    @Test
    public void testGetPreguntes() {
        Pregunta p = new PreguntaNumerica("Edat", enq, 0, 120);
        enq.afegirPregunta(p);

        assertEquals(1, enq.getPreguntes().size());

        assertThrows(UnsupportedOperationException.class, () -> enq.getPreguntes().add(p));
    }

    @Test
    public void testValidarPerDesar() {
        enq.afegirPregunta(new PreguntaNumerica("Edat", enq, 0, 120));

        enq.validarPerDesar(); // ha de funcionar

        Enquesta e2 = new Enquesta(null, "desc", cat, "user");
        assertThrows(IllegalArgumentException.class, e2::validarPerDesar);
    }

    @Test
    public void testAfegirPregunta() {
        assertEquals(0, enq.getPreguntes().size());
        enq.afegirPregunta(new PreguntaLliure("Comentari", enq));
        assertEquals(1, enq.getPreguntes().size());
    }

    @Test
    public void testEliminarPregunta() {
        enq.afegirPregunta(new PreguntaNumerica("Edat", enq, 0, 120));
        enq.afegirPregunta(new PreguntaLliure("Nom", enq));

        enq.eliminarPregunta(0);

        assertEquals(1, enq.getPreguntes().size());
        assertEquals("Nom", enq.getPreguntes().get(0).getEnunciatPregunta());
    }

    @Test
    public void testActualitzarPregunta() {
        enq.afegirPregunta(new PreguntaLliure("Inicial", enq));
        Pregunta nova = new PreguntaLliure("Nova", enq);

        enq.actualitzarPregunta(0, nova);

        assertEquals("Nova", enq.getPreguntes().get(0).getEnunciatPregunta());
    }

    @Test
    public void testActualitzarMetadades() {
        enq.afegirPregunta(new PreguntaLliure("P1", enq));

        Categoria novaCat = new Categoria("NovaCat");
        enq.actualitzarMetadades("NouTitol", "NovaDesc", novaCat);

        assertEquals("NouTitol", enq.getTitol());
        assertEquals("NovaDesc", enq.getDescripcio());
        assertEquals("NovaCat", enq.getCategoria().getNom());

        // afegim resposta -> ja no es pot modificar
        Contestador c = new Contestador("user1", "", "", "");

        List<RespostaAPregunta> res = List.of(
                new RespostaLliure("abc")
        );

        enq.afegirResposta(new RespostaAEnquesta(c, enq, res));

        assertThrows(IllegalArgumentException.class,
                () -> enq.actualitzarMetadades("Impossible", null, null));
    }

    @Test
    public void testAfegirResposta() {
        enq.afegirPregunta(new PreguntaLliure("Q1", enq));

        Contestador c = new Contestador("user", "", "", "");

        List<RespostaAPregunta> resp = List.of(
                new RespostaLliure("Hola")
        );

        enq.afegirResposta(new RespostaAEnquesta(c, enq, resp));

        assertEquals(1, enq.getNumRespostes());
    }

    @Test
    public void testEsEditable() {
        assertTrue(enq.esEditable());

        enq.afegirPregunta(new PreguntaLliure("Q1", enq));

        List<RespostaAPregunta> res = List.of(
                new RespostaLliure("x")
        );

        enq.afegirResposta(new RespostaAEnquesta(new Contestador("u", "", "", ""), enq, res));

        assertFalse(enq.esEditable());
    }

    @Test
    public void testDesactivar() {
        enq.desactivar();
        assertEquals(TipusEstat.INACTIVA, enq.getEstat());
    }

    @Test
    public void testValidarEsborratPossible() {
        enq.afegirPregunta(new PreguntaLliure("Q1", enq));

        enq.validarEsborratPossible(); // ha de funcionar

        enq.afegirResposta(
                new RespostaAEnquesta(
                        new Contestador("u", "", "", ""),
                        enq,
                        List.of(new RespostaLliure("Si"))
                )
        );

        assertThrows(IllegalArgumentException.class,
                () -> enq.validarEsborratPossible());
    }

    @Test
    public void testToString() {
        String s = enq.toString();
        assertTrue(s.contains("codi="));
        assertTrue(s.contains("titol='"));
        assertTrue(s.contains("categoria='"));
    }
}
