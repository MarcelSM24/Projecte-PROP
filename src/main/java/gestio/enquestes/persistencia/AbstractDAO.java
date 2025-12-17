package gestio.enquestes.persistencia;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Classe abstracta que implementa la lògica base per als Objectes d'Accés a
 * Dades (DAO).
 * Aquesta classe forma part de la capa de Persistència.
 * 
 * Responsabilitats:
 * - Proporcionar una implementació genèrica per a operacions CRUD (Create,
 * Read, Update, Delete).
 * - Gestionar la memòria cau (cache) per minimitzar els accessos a disc.
 * - Abstraure la lectura i escriptura de fitxers CSV mitjançant mètodes
 * plantilla.
 * - Gestionar la serialització i deserialització bàsica d'entitats.
 * 
 * Utilitza generics per adaptar-se a qualsevol tipus d'entitat (T) i
 * identificador (ID).
 * 
 * @param <T>  Tipus de l'entitat gestionada.
 * @param <ID> Tipus de l'identificador de l'entitat.
 * 
 * @author Victor Salinas
 */
public abstract class AbstractDAO<T, ID> {

    protected Map<ID, T> cache;
    protected boolean cacheCarregat;

    public AbstractDAO() {
        this.cache = new HashMap<>();
        this.cacheCarregat = false;
    }

    /**
     * Retorna el nom del fitxer (sense extensió) on es guarden les dades.
     */
    protected abstract String getNomFitxer();

    /**
     * Retorna la capçalera del fitxer CSV.
     */
    protected abstract String[] getCapçalera();

    /**
     * Converteix una llista de camps (llegida del CSV) en una entitat.
     * Retorna null si la línia no és vàlida o no es pot parsejar.
     */
    protected abstract T parsejarLínia(List<String> camps);

    /**
     * Converteix una entitat en una llista de camps (per escriure al CSV).
     */
    protected abstract List<String> serialitzarEntitat(T entitat);

    /**
     * Obté l'identificador d'una entitat.
     */
    protected abstract ID obtenirId(T entitat);

    /**
     * Carrega totes les entitats.
     */
    public List<T> carregarTots() throws PersistenciaException {
        carregarCacheSiCal();
        return new ArrayList<>(cache.values());
    }

    /**
     * Carrega una entitat pel seu ID.
     */
    public T carregarPerId(ID id) throws PersistenciaException {
        carregarCacheSiCal();
        return cache.get(id);
    }

    /**
     * Guarda una entitat.
     */
    public void guardar(T entitat) throws PersistenciaException {
        carregarCacheSiCal();
        ID id = obtenirId(entitat);
        if (id != null) {
            cache.put(id, entitat);
            guardarCache();
        }
    }

    /**
     * Guarda una llista d'entitats (sobreescrivint tot).
     */
    public void guardarTotes(List<T> entitats) throws PersistenciaException {
        // En aquest cas, potser és millor netejar el cache i posar les noves?
        // O simplement fer put de totes. CategoriaDAO feia clear().
        // Per coherència amb CategoriaDAO original:
        cache.clear();
        for (T entitat : entitats) {
            ID id = obtenirId(entitat);
            if (id != null) {
                cache.put(id, entitat);
            }
        }
        guardarCache();
    }

    /**
     * Elimina una entitat.
     */
    public void eliminar(ID id) throws PersistenciaException {
        carregarCacheSiCal();
        cache.remove(id);
        guardarCache();
    }

    /**
     * Carrega el cache des del fitxer si encara no s'ha carregat.
     */
    protected void carregarCacheSiCal() throws PersistenciaException {
        if (!cacheCarregat) {
            carregarCache();
            cacheCarregat = true;
        }
    }

    /**
     * Carrega les dades del fitxer al cache.
     */
    protected void carregarCache() throws PersistenciaException {
        cache.clear();
        var pathFitxer = PathProvider.getPathFitxer(getNomFitxer());
        var línies = CsvUtils.llegirFitxer(pathFitxer);

        if (línies.isEmpty()) {
            return;
        }

        // Validar capçalera
        var capçalera = línies.get(0);
        CsvUtils.validarCapçalera(capçalera, getCapçalera().length);

        // Carregar dades
        for (int i = 1; i < línies.size(); i++) {
            var camps = línies.get(i);
            try {
                T entitat = parsejarLínia(camps);
                if (entitat != null) {
                    ID id = obtenirId(entitat);
                    if (id != null) {
                        cache.put(id, entitat);
                    }
                }
            } catch (Exception e) {
                // Opcional: Log error?
                // Per ara ignorem línies corruptes individualment o propaguem segons disseny
                // original.
                // El disseny original feia throw o printstacktrace segons el DAO.
                // EnquestaDAO: throw exception on inner loop? No, just inside main method.
            }
        }
    }

    /**
     * Guarda les dades del cache al fitxer.
     */
    protected void guardarCache() throws PersistenciaException {
        var pathFitxer = PathProvider.getPathFitxer(getNomFitxer());
        List<List<String>> dades = new ArrayList<>();

        for (T entitat : cache.values()) {
            dades.add(serialitzarEntitat(entitat));
        }

        CsvUtils.escriureFitxer(pathFitxer, List.of(getCapçalera()), dades);
    }
}
