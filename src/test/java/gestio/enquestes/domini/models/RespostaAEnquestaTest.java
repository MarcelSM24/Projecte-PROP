package gestio.enquestes.domini.models;

import org.junit.Before;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class RespostaAEnquestaTest {

    private Enquesta enq;
    private Contestador c;
    private Pregunta p1;
    private RespostaAEnquesta resposta;

    @Before
    public void setUp() {
        Categoria cat = new Categoria("Serveis");
        enq = new Enquesta("Titol prova", "Descripcio prova", cat, "admin");

        // Afegim preguntes a l'enquesta
        p1 = new PreguntaLliure("Comentari", enq);
        enq.afegirPregunta(p1);

        c = new Contestador("user1", "Nom Usuari", "user1@example.com", "password123");

        resposta = new RespostaAEnquesta(c, enq, List.of(new RespostaLliure("Hola")));
    }

    @Test
    public void testConstructorValida() {
        assertNotNull(resposta);
        assertEquals(c, resposta.getContestador());
        assertEquals(1, resposta.getNumValors());
        assertEquals(1, resposta.getRespostes().size());
    }

    @Test
    public void testConstructorContestadorNull() {
        assertThrows(IllegalArgumentException.class, () ->
                new RespostaAEnquesta(null, enq, List.of(new RespostaLliure("Hola")))
        );
    }

    @Test
    public void testConstructorRespostesNull() {
        assertThrows(IllegalArgumentException.class, () ->
                new RespostaAEnquesta(c, enq, null)
        );
    }

    @Test
    public void testConstructorRespostesTamanyIncorrecte() {
        // L'enquesta té 1 pregunta, passem 0 respostes
        assertThrows(IllegalArgumentException.class, () ->
                new RespostaAEnquesta(c, enq, List.of())
        );
    }

    @Test
    public void testGetContestador() {
        assertEquals(c, resposta.getContestador());
    }

    @Test
    public void testGetRespostesImmutables() {
        List<RespostaAPregunta> respostes = resposta.getRespostes();
        assertThrows(UnsupportedOperationException.class, () -> respostes.add(new RespostaLliure("Altres")));
    }

    @Test
    public void testGetNumValors() {
        assertEquals(1, resposta.getNumValors());
    }

    @Test
    public void testGetDataResposta() {
        assertNotNull(resposta.getDataResposta());
    }

    @Test
    public void testToStringContingut() {
        String s = resposta.toString();
        assertTrue(s.contains("contestador="));
        assertTrue(s.contains("respostes=1"));
    }

    @Test
    public void testConstructorTipusIncorrecte() {
        // L'enquesta té una PreguntaLliure, intentem passar una RespostaNumerica
        assertThrows(IllegalArgumentException.class, () ->
                new RespostaAEnquesta(c, enq, List.of(new RespostaNumerica(5, 10, 0)))
        );
    }
}
