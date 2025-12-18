package gestio.enquestes.persistencia;

import gestio.enquestes.domini.models.Categoria;

import java.util.ArrayList;
import java.util.List;

/**
 * DAO per gestionar la persistència de categories en fitxers CSV.
 *
 * @author Pol Ormad
 */
public class CategoriaDAO extends AbstractDAO<Categoria, String> {

    private static final String NOM_FITXER = "categories";
    private static final String[] CAPÇALERA = { "nom", "descripcio" };

    /**
     * Constructor per defecte.
     */
    public CategoriaDAO() {
        super();
    }

    @Override
    protected String getNomFitxer() {
        return NOM_FITXER;
    }

    @Override
    protected String[] getCapçalera() {
        return CAPÇALERA;
    }

    @Override
    protected String obtenirId(Categoria categoria) {
        return categoria.getNom();
    }

    @Override
    protected Categoria parsejarLínia(List<String> camps) {
        if (camps.size() >= 2) {
            String nom = camps.get(0);
            String descripcio = camps.get(1);
            if (nom != null && !nom.isEmpty()) {
                return new Categoria(nom, descripcio != null ? descripcio : "");
            }
        }
        return null; // O llençar excepció si cal
    }

    @Override
    protected List<String> serialitzarEntitat(Categoria categoria) {
        List<String> línia = new ArrayList<>();
        línia.add(categoria.getNom());
        línia.add(categoria.getDescripcio() != null ? categoria.getDescripcio() : "");
        return línia;
    }

    /**
     * Carrega una categoria pel seu nom.
     * Mètode de conveniència que delega en carregarPerId.
     *
     * @param nom Nom de la categoria a carregar.
     * @return La categoria trobada o null si no existeix.
     * @throws PersistenciaException Si hi ha un error en l'accés a les dades.
     */
    public Categoria carregarPerNom(String nom) throws PersistenciaException {
        return carregarPerId(nom);
    }
}
