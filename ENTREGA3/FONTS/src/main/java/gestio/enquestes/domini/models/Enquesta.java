package gestio.enquestes.domini.models;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * Classe que representa una enquesta dins del sistema.
 * Una enquesta conté metadades, un conjunt de preguntes i les respostes
 * aportades pels usuaris.
 *
 * <p>Inclou funcionalitats per validar l’enquesta, afegir o eliminar preguntes,
 * gestionar metadades i controlar si es pot editar o eliminar segons si ja
 * s’han registrat respostes.</p>
 *
 * @author Pol Ormad
 */
public class Enquesta {

    /** Generador automàtic d'identificadors únics per a enquestes. */
    private static int nextCodi = 1;
    
    /**
     * Inicialitza el generador d'IDs basant-se en el màxim ID existent.
     * Aquest mètode s'ha de cridar després de carregar totes les enquestes des de persistència
     * per assegurar que els nous IDs siguin consecutius.
     * 
     * @param maxCodiExistents Màxim codi d'enquesta existent
     */
    public static void inicialitzarNextCodi(int maxCodiExistents) {
        if (maxCodiExistents >= nextCodi) {
            nextCodi = maxCodiExistents + 1;
        }
    }

    /** Identificador únic de l’enquesta. */
    private final int codiEnquesta;

    /** Títol de l’enquesta. */
    private String titol;

    /** Descripció general de l’enquesta. */
    private String descripcio;

    /** Categoria associada a l’enquesta. */
    private Categoria categoria;

    /** Email del creador de l’enquesta. */
    private String creador;

    /** Estat actual de l’enquesta (activa o inactiva). */

    /** Llista de preguntes que formen l’enquesta. */
    private List<Pregunta> preguntes;

    /** Llista de respostes completes enviades pels participants. */
    private List<RespostaAEnquesta> respostesAEnquesta;

    /** Data de creació de l’enquesta. */
    private final Date dataCreacio;

    /** Darrera data de modificació de l’enquesta. */

    /**
     * Crea una nova enquesta amb el títol, descripció, categoria i creador especificats.
     *
     * @param titol      Títol de l’enquesta.
     * @param descripcio Descripció de l’enquesta.
     * @param categoria  Categoria a la qual pertany.
     * @param creador    Email del creador de l’enquesta.
     */
    public Enquesta(String titol, String descripcio, Categoria categoria, String creador) {
        this(nextCodi++, titol, descripcio, categoria, creador, new Date());
    }

    /**
     * Constructora amb control complet (ús per restaurar enquestes des de persistència).
     *
     * @param creador Email del creador de l'enquesta.
     */
    public Enquesta(int codiEnquesta, String titol, String descripcio, Categoria categoria, String creador,
            Date dataCreacio) {
        this.codiEnquesta = codiEnquesta;
        this.titol = titol != null ? titol.trim() : null;
        this.descripcio = descripcio;
        this.categoria = categoria;
        this.creador = creador != null ? creador.trim() : null;
        this.preguntes = new ArrayList<>();
        this.respostesAEnquesta = new ArrayList<>();
        this.dataCreacio = dataCreacio != null ? new Date(dataCreacio.getTime()) : new Date();
        // Només actualitzar nextCodi si el codi és vàlid (positiu) per evitar que els placeholders afectin el contador
        if (codiEnquesta > 0 && codiEnquesta >= nextCodi) {
            nextCodi = codiEnquesta + 1;
        }
    }

    // --- Getters ---

    /** @return Codi identificador de l’enquesta. */
    public int getCodiEnquesta() { return codiEnquesta; }

    /** @return Títol de l’enquesta. */
    public String getTitol() { return titol; }

    /** @return Descripció de l’enquesta. */
    public String getDescripcio() { return descripcio; }

    /** @return Categoria associada a l’enquesta. */
    public Categoria getCategoria() { return categoria; }

    /** @return Email del creador de l’enquesta. */
    public String getCreador() { return creador; }

    /** @return Estat actual de l’enquesta. */

    /** @return Data de creació. */
    public Date getDataCreacio() { return new Date(dataCreacio.getTime()); }


    /** @return Llista immutable de preguntes de l’enquesta. */
    public List<Pregunta> getPreguntes() { return Collections.unmodifiableList(preguntes); }

    /** @return Llista immutable de respostes registrades. */
    public List<RespostaAEnquesta> getRespostes() { return Collections.unmodifiableList(respostesAEnquesta); }

    // --- Validació ---

    /**
     * Valida les dades mínimes necessàries per poder desar l’enquesta.
     *
     * @throws IllegalArgumentException si manca alguna dada obligatòria
     *                                  o si no hi ha cap pregunta definida.
     */
    public void validarPerDesar() throws IllegalArgumentException {
        List<String> errs = new ArrayList<>();
        if (titol == null || titol.isBlank()) errs.add("Títol obligatori");
        if (categoria == null || categoria.getNom().isBlank()) errs.add("Categoria obligatòria");
        if (creador == null || creador.isBlank()) errs.add("Creador obligatori");
        if (preguntes.isEmpty()) errs.add("L'enquesta ha de tenir almenys una pregunta");
        if (!errs.isEmpty()) throw new IllegalArgumentException(String.join("; ", errs));
    }

    // --- Gestió de preguntes ---

    /**
     * Afegeix una pregunta a l’enquesta.
     *
     * @param p Pregunta a afegir.
     * @throws NullPointerException si la pregunta és {@code null}.
     */
    public void afegirPregunta(Pregunta p) {
        Objects.requireNonNull(p, "pregunta no pot ser null");
        preguntes.add(p);
    }

    /**
     * Elimina la pregunta situada a un índex concret.
     *
     * @param index Índex de la pregunta a eliminar.
     * @throws IndexOutOfBoundsException si l’índex és invàlid.
     */
    public void eliminarPregunta(int index) {
        if (index < 0 || index >= preguntes.size()) throw new IndexOutOfBoundsException("Índex pregunta invàlid");
        preguntes.remove(index);
    }

    /**
     * Actualitza la pregunta situada a un índex concret.
     *
     * @param index Índex de la pregunta a substituir.
     * @param nova  Nova pregunta.
     * @throws IndexOutOfBoundsException si l’índex és invàlid.
     */
    public void actualitzarPregunta(int index, Pregunta nova) {
        if (index < 0 || index >= preguntes.size()) throw new IndexOutOfBoundsException("Índex pregunta invàlid");
        preguntes.set(index, nova);
    }

    // --- Gestió de metadades ---

    /**
     * Actualitza les metadades de l’enquesta (títol, descripció i categoria).
     * Si l’enquesta té respostes registrades, el títol i la categoria
     * no poden ser modificats.
     *
     * @param nouTitol       Nou títol (opcional).
     * @param novaDescripcio Nova descripció (opcional).
     * @param novaCategoria  Nova categoria (opcional).
     * @throws IllegalArgumentException si es vol modificar una metadada
     *                                  restringida per tenir respostes.
     */
    public void actualitzarMetadades(String nouTitol, String novaDescripcio, Categoria novaCategoria)
            throws IllegalArgumentException {
        boolean teRespostes = !respostesAEnquesta.isEmpty();
        if (teRespostes) {
            if (nouTitol != null && !nouTitol.trim().equalsIgnoreCase(this.titol)) {
                throw new IllegalArgumentException("No es pot canviar el títol: l'enquesta ja té respostes.");
            }
            if (novaCategoria != null && !novaCategoria.getNom().equalsIgnoreCase(this.categoria.getNom())) {
                throw new IllegalArgumentException("No es pot canviar la categoria: l'enquesta ja té respostes.");
            }
            if (novaDescripcio != null) this.descripcio = novaDescripcio;
        } else {
            if (nouTitol != null) this.titol = nouTitol.trim();
            if (novaDescripcio != null) this.descripcio = novaDescripcio;
            if (novaCategoria != null) this.categoria = novaCategoria;
        }
    }

    /**
     * Actualitza la referència de la categoria de l'enquesta.
     * Aquest mètode s'utilitza quan es modifica una categoria existent
     * per mantenir la consistència de les referències.
     *
     * @param novaCategoria Nova referència a la categoria (actualitzada).
     */
    public void actualitzarReferenciaCategoria(Categoria novaCategoria) {
        if (novaCategoria != null && this.categoria != null &&
            this.categoria.getNom().equalsIgnoreCase(novaCategoria.getNom())) {
            this.categoria = novaCategoria;
        }
    }

    // --- Gestió de respostes ---

    /**
     * Afegeix una resposta completa a l’enquesta.
     *
     * @param r Resposta a afegir.
     * @throws NullPointerException      si la resposta és {@code null}.
     * @throws IllegalArgumentException  si el nombre de valors de la resposta
     *                                   no coincideix amb el nombre de preguntes.
     */
    public void afegirResposta(RespostaAEnquesta r) {
        Objects.requireNonNull(r, "resposta no pot ser null");
        if (r.getNumValors() != preguntes.size()) {
            throw new IllegalArgumentException("La resposta no té el mateix nombre de valors que preguntes (" + preguntes.size() + ").");
        }
        respostesAEnquesta.add(r);
    }

    /**
     * @return Nombre total de respostes registrades.
     */
    public int getNumRespostes() { return respostesAEnquesta.size(); }

    /**
     * Indica si l’enquesta pot ser editada (només si no té respostes).
     *
     * @return {@code true} si no té respostes; {@code false} altrament.
     */
    public boolean esEditable() { return respostesAEnquesta.isEmpty(); }

    /**

    /**
     * Valida si es pot eliminar l’enquesta. Només es permet esborrar si
     * no hi ha respostes associades.
     *
     * @throws IllegalArgumentException si existeixen respostes associades.
     */
    public void validarEsborratPossible() throws IllegalArgumentException {
        if (!respostesAEnquesta.isEmpty()) {
            throw new IllegalArgumentException("L'enquesta té respostes associades i no es pot eliminar.");
        }
    }

    /**
     * Retorna una representació textual de l’enquesta per a depuració o registre.
     *
     * @return String amb les dades principals de l’enquesta.
     */
    @Override
    public String toString() {
        return "Enquesta{" +
                "codi=" + codiEnquesta +
                ", titol='" + titol + '\'' +
                ", categoria='" + categoria + '\'' +
                ", creador='" + creador + '\'' +
                ", preguntes=" + preguntes.size() +
                ", respostes=" + respostesAEnquesta.size() +
                '}';
    }
}
