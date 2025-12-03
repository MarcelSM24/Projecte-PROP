package gestio.enquestes.domini.models;

import java.util.Objects;

/**
 * Representa una categoria que pot ser assignada a una enquesta.
 * El camp {@code nom} actua com a clau primària i és únic dins del sistema.
 * Dues categories es consideren iguals si tenen el mateix nom, ignorant majúscules
 * i minúscules.
 *
 * <p>La categoria pot tenir una descripció opcional per ampliar la informació
 * del seu propòsit.</p>
 *
 * @author Pol Ormad
 */
public class Categoria {

    /** Nom únic de la categoria. Actua com a identificador principal. */
    private String nom;

    /** Descripció opcional de la categoria. */
    private String descripcio;

    /**
     * Crea una categoria amb nom i descripció.
     *
     * @param nom         Nom de la categoria (obligatori).
     * @param descripcio  Descripció opcional de la categoria.
     *
     * @throws IllegalArgumentException si el nom és {@code null} o està en blanc.
     */
    public Categoria(String nom, String descripcio) {
        if (nom == null || nom.isBlank())
            throw new IllegalArgumentException("El nom de la categoria és obligatori");

        this.nom = nom.trim();
        this.descripcio = descripcio != null ? descripcio.trim() : "";
    }

    /**
     * Crea una categoria només amb el nom.
     * La descripció queda buida.
     *
     * @param nom Nom de la categoria.
     *
     * @throws IllegalArgumentException si el nom és {@code null} o està en blanc.
     */
    public Categoria(String nom) {
        this(nom, "");
    }

    /**
     * @return Nom de la categoria.
     */
    public String getNom() {
        return nom;
    }

    /**
     * @return Descripció de la categoria.
     */
    public String getDescripcio() {
        return descripcio;
    }

    /**
     * Actualitza el nom de la categoria.
     *
     * @param nom Nou nom de la categoria (obligatori).
     * @throws IllegalArgumentException si el nom és {@code null} o està en blanc.
     */
    public void setNom(String nom) {
        if (nom == null || nom.isBlank())
            throw new IllegalArgumentException("El nom de la categoria és obligatori");
        this.nom = nom.trim();
    }

    /**
     * Actualitza la descripció de la categoria.
     *
     * @param descripcio Nova descripció (si és {@code null}, s’estableix a cadena buida).
     */
    public void setDescripcio(String descripcio) {
        this.descripcio = descripcio != null ? descripcio.trim() : "";
    }

    /**
     * Determina si dues categories són iguals pel seu nom, ignorant majúscules
     * i minúscules.
     *
     * @param o Objecte a comparar.
     * @return {@code true} si tenen el mateix nom; {@code false} altrament.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Categoria)) return false;
        Categoria categoria = (Categoria) o;
        return nom.equalsIgnoreCase(categoria.nom);
    }

    /**
     * Genera un hash consistent amb {@link #equals(Object)}.
     * El nom s’utilitza en minúscules per garantir coherència.
     *
     * @return Codi hash de la categoria.
     */
    @Override
    public int hashCode() {
        return Objects.hash(nom.toLowerCase());
    }
}
