package gestio.enquestes.domini.models;

import java.util.Objects;

/**
 * Representa una categoria a la qual pot pertànyer una enquesta.
 * El nom actua com a clau primària (únic i immutable).
 */
public class Categoria {

    private String nom;     // Clau primària
    private String descripcio;

    public Categoria(String nom, String descripcio) {
        if (nom == null || nom.isBlank())
            throw new IllegalArgumentException("El nom de la categoria és obligatori");

        this.nom = nom.trim();
        this.descripcio = descripcio != null ? descripcio.trim() : "";
    }

    public Categoria(String nom) {
        this(nom, "");
    }

    public String getNom() {
        return nom;
    }

    public String getDescripcio() {
        return descripcio;
    }

    public void setDescripcio(String descripcio) {
        this.descripcio = descripcio != null ? descripcio.trim() : "";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Categoria)) return false;
        Categoria categoria = (Categoria) o;
        return nom.equalsIgnoreCase(categoria.nom); // tractem noms iguals
    }

    @Override
    public int hashCode() {
        return Objects.hash(nom.toLowerCase());
    }
}
