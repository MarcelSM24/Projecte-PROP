package gestio.enquestes.persistencia;

import gestio.enquestes.domini.models.Categoria;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * DAO per gestionar la persistència de categories en fitxers CSV.
 */
public class CategoriaDAO {

    private static final String NOM_FITXER = "categories";
    private static final String[] CAPÇALERA = {"nom", "descripcio"};

    // Cache en memòria
    private Map<String, Categoria> cache;
    private boolean cacheCarregat;

    public CategoriaDAO() {
        this.cache = new HashMap<>();
        this.cacheCarregat = false;
    }

    /**
     * Carrega totes les categories des del fitxer.
     *
     * @return Llista de totes les categories.
     * @throws PersistenciaException si hi ha un error de lectura.
     */
    public List<Categoria> carregarTotes() throws PersistenciaException {
        carregarCacheSiCal();
        return new ArrayList<>(cache.values());
    }

    /**
     * Carrega una categoria pel seu nom.
     *
     * @param nom Nom de la categoria.
     * @return Categoria trobada o null si no existeix.
     * @throws PersistenciaException si hi ha un error de lectura.
     */
    public Categoria carregarPerNom(String nom) throws PersistenciaException {
        carregarCacheSiCal();
        return cache.get(nom);
    }

    /**
     * Guarda una categoria al fitxer.
     *
     * @param categoria Categoria a guardar.
     * @throws PersistenciaException si hi ha un error d'escriptura.
     */
    public void guardar(Categoria categoria) throws PersistenciaException {
        carregarCacheSiCal();
        cache.put(categoria.getNom(), categoria);
        guardarCache();
    }

    /**
     * Guarda totes les categories al fitxer de cop.
     * Aquest mètode substitueix tot el contingut del fitxer amb les categories proporcionades.
     *
     * @param categories Llista de totes les categories a guardar.
     * @throws PersistenciaException si hi ha un error d'escriptura.
     */
    public void guardarTotes(List<Categoria> categories) throws PersistenciaException {
        cache.clear();
        for (Categoria categoria : categories) {
            cache.put(categoria.getNom(), categoria);
        }
        guardarCache();
    }

    /**
     * Elimina una categoria del fitxer.
     *
     * @param nom Nom de la categoria a eliminar.
     * @throws PersistenciaException si hi ha un error d'escriptura.
     */
    public void eliminar(String nom) throws PersistenciaException {
        carregarCacheSiCal();
        cache.remove(nom);
        guardarCache();
    }

    /**
     * Carrega el cache des del fitxer si encara no s'ha carregat.
     */
    private void carregarCacheSiCal() throws PersistenciaException {
        if (!cacheCarregat) {
            carregarCache();
            cacheCarregat = true;
        }
    }

    /**
     * Carrega totes les categories des del fitxer al cache.
     */
    private void carregarCache() throws PersistenciaException {
        cache.clear();
        var pathFitxer = PathProvider.getPathFitxer(NOM_FITXER);
        var línies = CsvUtils.llegirFitxer(pathFitxer);

        if (línies.isEmpty()) {
            return; // Fitxer buit o no existeix
        }

        // Validar capçalera
        var capçalera = línies.get(0);
        CsvUtils.validarCapçalera(capçalera, CAPÇALERA.length);

        // Carregar dades
        for (int i = 1; i < línies.size(); i++) {
            var camps = línies.get(i);
            if (camps.size() >= 2) {
                String nom = camps.get(0);
                String descripcio = camps.get(1);
                if (nom != null && !nom.isEmpty()) {
                    cache.put(nom, new Categoria(nom, descripcio != null ? descripcio : ""));
                }
            }
        }
    }

    /**
     * Guarda el cache al fitxer.
     */
    private void guardarCache() throws PersistenciaException {
        var pathFitxer = PathProvider.getPathFitxer(NOM_FITXER);
        List<List<String>> dades = new ArrayList<>();

        for (Categoria categoria : cache.values()) {
            List<String> línia = new ArrayList<>();
            línia.add(categoria.getNom());
            línia.add(categoria.getDescripcio() != null ? categoria.getDescripcio() : "");
            dades.add(línia);
        }

        CsvUtils.escriureFitxer(pathFitxer, List.of(CAPÇALERA), dades);
    }
}

