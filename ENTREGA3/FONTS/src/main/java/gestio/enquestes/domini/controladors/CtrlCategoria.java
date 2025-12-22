package gestio.enquestes.domini.controladors;

import gestio.enquestes.domini.models.Categoria;
import gestio.enquestes.domini.models.Enquesta;
import java.util.*;

/**
 * Controlador responsable de la gestió de categories.
 * 
 * @author Pol Ormad
 */
public class CtrlCategoria {

    private Map<String, Categoria> categories;
    private CtrlUsuari ctrlUsuari;
    private Map<Integer, Enquesta> enquestes; // Referència per actualitzar enquestes quan es modifica una categoria

    /**
     * Constructor que inicialitza el controlador de categories.
     */
    public CtrlCategoria(CtrlUsuari ctrlUsuari) {
        this.categories = new HashMap<>();
        this.ctrlUsuari = ctrlUsuari;
    }

    /**
     * Estableix el map de categories (utilitzat per CtrlDomini per inicialitzar).
     */
    public void setCategories(Map<String, Categoria> categories) {
        this.categories = categories;
    }

    /**
     * Estableix la referència a les enquestes (necessari per actualitzar
     * referències).
     */
    public void setEnquestes(Map<Integer, Enquesta> enquestes) {
        this.enquestes = enquestes;
    }

    /**
     * Obté el map de categories.
     */
    public Map<String, Categoria> getCategories() {
        return categories;
    }

    /**
     * Crea una nova categoria.
     *
     * @param requestorEmail Email de l'usuari que fa la petició
     * @param nom            Nom de la categoria
     * @param descripcio     Descripció de la categoria (opcional)
     * @return La categoria creada
     * @throws IllegalArgumentException si la categoria ja existeix o l'usuari no
     *                                  és administrador
     */
    public Categoria crearCategoria(String requestorEmail, String nom, String descripcio) {
        // Verificar que l'usuari sigui administrador
        if (!ctrlUsuari.obtenirTotsAdministradors().stream()
                .anyMatch(a -> a.getEmail().equals(requestorEmail))) {
            throw new IllegalArgumentException("Accés denegat: Només els administradors poden crear categories");
        }

        if (categories.containsKey(nom.toLowerCase())) {
            throw new IllegalArgumentException("La categoria '" + nom + "' ja existeix");
        }

        Categoria categoria = new Categoria(nom, descripcio);
        categories.put(nom.toLowerCase(), categoria);

        return categoria;
    }

    /**
     * Crea una categoria només amb el nom.
     *
     * @param requestorEmail Email de l'usuari que fa la petició
     * @param nom            Nom de la categoria
     * @return La categoria creada
     */
    public Categoria crearCategoria(String requestorEmail, String nom) {
        return crearCategoria(requestorEmail, nom, "");
    }

    /**
     * Obté una categoria pel seu nom.
     *
     * @param nom Nom de la categoria
     * @return La categoria o null si no existeix
     */
    public Categoria obtenirCategoria(String nom) {
        return categories.get(nom.toLowerCase());
    }

    /**
     * Obté totes les categories.
     *
     * @return Llista immutable de totes les categories
     */
    public List<Categoria> obtenirTotesCategories() {
        return Collections.unmodifiableList(new ArrayList<>(categories.values()));
    }

    /**
     * Actualitza una categoria existent (CU08).
     *
     * @param requestorEmail Email de l'usuari que fa la petició
     * @param nomActual      Nom actual de la categoria
     * @param nouNom         Nou nom de la categoria
     * @param novaDescripcio Nova descripció
     * @throws IllegalArgumentException si la categoria no existeix, el nou nom ja
     *                                  existeix o l'usuari no és administrador
     */
    public void actualitzarCategoria(String requestorEmail, String nomActual, String nouNom, String novaDescripcio) {
        // Verificar que l'usuari sigui administrador
        if (!ctrlUsuari.obtenirTotsAdministradors().stream()
                .anyMatch(a -> a.getEmail().equals(requestorEmail))) {
            throw new IllegalArgumentException("Accés denegat: Només els administradors poden modificar categories");
        }

        Categoria categoria = obtenirCategoria(nomActual);
        if (categoria == null) {
            throw new IllegalArgumentException("La categoria '" + nomActual + "' no existeix");
        }

        // Si el nou nom és diferent, validar que no existeixi ja
        if (!nomActual.equalsIgnoreCase(nouNom)) {
            if (categories.containsKey(nouNom.toLowerCase())) {
                throw new IllegalArgumentException("Ja existeix una categoria amb el nom '" + nouNom + "'");
            }

            // Actualitzar totes les encuestas que tenen aquesta categoria abans de canviar
            // el nom
            if (enquestes != null) {
                for (Enquesta enquesta : enquestes.values()) {
                    if (enquesta.getCategoria() != null &&
                            enquesta.getCategoria().getNom().equalsIgnoreCase(nomActual)) {
                        // Actualitzar la referència al objecte Categoria del mapa (que és el que es
                        // modificarà)
                        enquesta.actualitzarReferenciaCategoria(categoria);
                    }
                }
            }

            // Eliminar amb la clau antiga i afegir amb la nova
            categories.remove(nomActual.toLowerCase());
            categoria.setNom(nouNom);
            categories.put(nouNom.toLowerCase(), categoria);
        }

        // Actualitzar descripció
        if (novaDescripcio != null) {
            categoria.setDescripcio(novaDescripcio);
        }

        // Actualitzar totes les encuestas associades per mantenir la consistència de
        // referències
        // (necessari per assegurar que totes les encuestas apunten al mateix objecte
        // actualitzat)
        if (enquestes != null) {
            for (Enquesta enquesta : enquestes.values()) {
                if (enquesta.getCategoria() != null &&
                        enquesta.getCategoria().getNom().equalsIgnoreCase(categoria.getNom())) {
                    enquesta.actualitzarReferenciaCategoria(categoria);
                }
            }
        }
    }

    /**
     * Modifica una categoria (sobrecarrega que només actualitza la descripció).
     *
     * @param requestorEmail Email de l'usuari que fa la petició
     * @param nom            Nom de la categoria
     * @param novaDescripcio Nova descripció
     * @throws IllegalArgumentException si la categoria no existeix o l'usuari no
     *                                  és administrador
     */
    public void modificarCategoria(String requestorEmail, String nom, String novaDescripcio) {
        // Verificar que l'usuari sigui administrador
        if (!ctrlUsuari.obtenirTotsAdministradors().stream()
                .anyMatch(a -> a.getEmail().equals(requestorEmail))) {
            throw new IllegalArgumentException("Accés denegat: Només els administradors poden modificar categories");
        }

        Categoria categoria = obtenirCategoria(nom);
        if (categoria == null) {
            throw new IllegalArgumentException("La categoria '" + nom + "' no existeix");
        }
        categoria.setDescripcio(novaDescripcio);

        // Actualitzar totes les encuestas associades per mantenir la consistència de
        // referències
        if (enquestes != null) {
            for (Enquesta enquesta : enquestes.values()) {
                if (enquesta.getCategoria() != null &&
                        enquesta.getCategoria().getNom().equalsIgnoreCase(categoria.getNom())) {
                    enquesta.actualitzarReferenciaCategoria(categoria);
                }
            }
        }
    }

    /**
     * Modifica una categoria (sobrecarrega completa - per compatibilitat amb
     * tests).
     *
     * @param requestorEmail Email de l'usuari que fa la petició
     * @param nomActual      Nom actual de la categoria
     * @param nouNom         Nou nom de la categoria
     * @param novaDescripcio Nova descripció
     * @throws IllegalArgumentException si la categoria no existeix, el nou nom ja
     *                                  existeix o l'usuari no és administrador
     */
    public void modificarCategoria(String requestorEmail, String nomActual, String nouNom, String novaDescripcio) {
        actualitzarCategoria(requestorEmail, nomActual, nouNom, novaDescripcio);
    }

    /**
     * Elimina una categoria (CU09).
     *
     * @param requestorEmail Email de l'usuari que fa la petició
     * @param nom            Nom de la categoria a eliminar
     * @throws IllegalArgumentException si la categoria no existeix, té enquestes
     *                                  associades o l'usuari no és administrador
     */
    public void eliminarCategoria(String requestorEmail, String nom) {
        // Verificar que l'usuari sigui administrador
        if (!ctrlUsuari.obtenirTotsAdministradors().stream()
                .anyMatch(a -> a.getEmail().equals(requestorEmail))) {
            throw new IllegalArgumentException("Accés denegat: Només els administradors poden eliminar categories");
        }

        Categoria categoria = obtenirCategoria(nom);
        if (categoria == null) {
            throw new IllegalArgumentException("La categoria '" + nom + "' no existeix");
        }

        // Verificar que no hi hagi enquestes associades
        if (enquestes != null) {
            for (Enquesta enquesta : enquestes.values()) {
                if (enquesta.getCategoria() != null && enquesta.getCategoria().equals(categoria)) {
                    throw new IllegalArgumentException("No es pot eliminar la categoria '" + nom +
                            "' perquè té enquestes associades");
                }
            }
        }

        categories.remove(nom.toLowerCase());
    }

    /**
     * Afegeix una categoria a la cache interna sense validacions de negoci.
     * Útil per sincronitzar estat després d'operacions de persistència directa.
     *
     * @param categoria Categoria a afegir
     */
    public void afegirCategoriaCache(Categoria categoria) {
        if (categoria != null) {
            categories.put(categoria.getNom().toLowerCase(), categoria);
        }
    }
}
