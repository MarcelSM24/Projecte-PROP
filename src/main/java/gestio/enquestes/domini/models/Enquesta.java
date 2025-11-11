package gestio.enquestes.domini.models;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Objects;



/**
 * Classe Enquesta: representa una enquesta amb preguntes i respostes.
 */
public class Enquesta {
    private static int nextCodi = 1; // Generador automàtic d'identificadors

    private final int codiEnquesta;
    private String titol;
    private String descripcio;
    private String categoria;
    private String creador;
    private TipusEstat estat;
    private List<Pregunta> preguntes;
    private List<RespostaAEnquesta> respostesAEnquesta;
    private final Date dataCreacio;
    private Date dataModificacio;

    public Enquesta(String titol, String descripcio, String categoria, String creador) {
        this.codiEnquesta = nextCodi++;
        this.titol = titol != null ? titol.trim() : null;
        this.descripcio = descripcio;
        this.categoria = categoria != null ? categoria.trim() : null;
        this.creador = creador != null ? creador.trim() : null;
        this.estat = TipusEstat.ACTIVA;
        this.preguntes = new ArrayList<>();
        this.respostesAEnquesta = new ArrayList<>();
        this.dataCreacio = new Date();
        this.dataModificacio = new Date();
    }

    // --- Getters ---
    public int getCodiEnquesta() { return codiEnquesta; }
    public String getTitol() { return titol; }
    public String getDescripcio() { return descripcio; }
    public String getCategoria() { return categoria; }
    public String getCreador() { return creador; }
    public TipusEstat getEstat() { return estat; }
    public List<Pregunta> getPreguntes() { return Collections.unmodifiableList(preguntes); }
    public List<RespostaAEnquesta> getRespostes() { return Collections.unmodifiableList(respostesAEnquesta); }

    // --- Validació bàsica (per CREAR / DESAR) ---
    public void validarPerDesar() throws IllegalArgumentException {
        List<String> errs = new ArrayList<>();
        if (titol == null || titol.isBlank()) errs.add("Títol obligatori");
        if (categoria == null || categoria.isBlank()) errs.add("Categoria obligatòria");
        if (creador == null || creador.isBlank()) errs.add("Creador obligatori");
        if (preguntes.isEmpty()) errs.add("L'enquesta ha de tenir almenys una pregunta");
        if (!errs.isEmpty()) throw new IllegalArgumentException(String.join("; ", errs));
    }

    // --- Operacions sobre preguntes ---
    public void afegirPregunta(Pregunta p) {
        Objects.requireNonNull(p, "pregunta no pot ser null");
        preguntes.add(p);
        dataModificacio = new Date();
    }

    public void eliminarPregunta(int index) {
        if (index < 0 || index >= preguntes.size()) throw new IndexOutOfBoundsException("Índex pregunta invàlid");
        preguntes.remove(index);
        dataModificacio = new Date();
    }

    public void actualitzarPregunta(int index, Pregunta nova) {
        if (index < 0 || index >= preguntes.size()) throw new IndexOutOfBoundsException("Índex pregunta invàlid");
        preguntes.set(index, nova);
        dataModificacio = new Date();
    }

    // --- Operacions sobre metadades ---
    public void actualitzarMetadades(String nouTitol, String novaDescripcio, String novaCategoria) throws IllegalArgumentException {
        boolean teRespostes = !respostesAEnquesta.isEmpty();
        if (teRespostes) {
            if (nouTitol != null && !nouTitol.trim().equalsIgnoreCase(this.titol)) {
                throw new IllegalArgumentException("No es pot canviar el títol: l'enquesta ja té respostes.");
            }
            if (novaCategoria != null && !novaCategoria.trim().equalsIgnoreCase(this.categoria)) {
                throw new IllegalArgumentException("No es pot canviar la categoria: l'enquesta ja té respostes.");
            }
            if (novaDescripcio != null) this.descripcio = novaDescripcio;
        } else {
            if (nouTitol != null) this.titol = nouTitol.trim();
            if (novaDescripcio != null) this.descripcio = novaDescripcio;
            if (novaCategoria != null) this.categoria = novaCategoria.trim();
        }
        this.dataModificacio = new Date();
    }

    // --- Respostes ---
    public void afegirResposta(RespostaAEnquesta r) {
        Objects.requireNonNull(r, "resposta no pot ser null");
        if (r.getNumValors() != preguntes.size()) {
            throw new IllegalArgumentException("La resposta no té el mateix nombre de valors que preguntes (" + preguntes.size() + ").");
        }
        respostesAEnquesta.add(r);
        this.dataModificacio = new Date();
    }

    public int getNumRespostes() { return respostesAEnquesta.size(); }

    public boolean esEditable() { return respostesAEnquesta.isEmpty(); }

    public void desactivar() {
        this.estat = TipusEstat.INACTIVA;
        this.dataModificacio = new Date();
    }

    public void validarEsborratPossible() throws IllegalArgumentException {
        if (!respostesAEnquesta.isEmpty()) {
            throw new IllegalArgumentException("L'enquesta té respostes associades i no es pot eliminar.");
        }
    }

    @Override
    public String toString() {
        return "Enquesta{" +
                "codi=" + codiEnquesta +
                ", titol='" + titol + '\'' +
                ", categoria='" + categoria + '\'' +
                ", creador='" + creador + '\'' +
                ", estat=" + estat +
                ", preguntes=" + preguntes.size() +
                ", respostes=" + respostesAEnquesta.size() +
                '}';
    }
}
