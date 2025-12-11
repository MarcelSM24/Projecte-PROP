package gestio.enquestes.persistencia.usuari;

import gestio.enquestes.domini.models.Administrador;
import gestio.enquestes.domini.models.Contestador;
import gestio.enquestes.domini.models.Usuari;
import gestio.enquestes.persistencia.CsvUtils;
import gestio.enquestes.persistencia.PathProvider;
import gestio.enquestes.persistencia.PersistenciaException;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * DAO per gestionar la persistència d'usuaris en fitxers CSV.
 * Gestiona tant Administradors com Contestadors.
 */
public class UsuariDAO {

    private static final String NOM_FITXER = "usuaris";
    private static final String[] CAPÇALERA = {"idUsuari", "nom", "email", "password", "actiu", "tipus", "codiAdmin"};

    // Cache en memòria
    private Map<String, Usuari> cache;
    private boolean cacheCarregat;

    public UsuariDAO() {
        this.cache = new HashMap<>();
        this.cacheCarregat = false;
    }

    /**
     * Carrega tots els usuaris des del fitxer.
     *
     * @return Llista de tots els usuaris.
     * @throws PersistenciaException si hi ha un error de lectura.
     */
    public List<Usuari> carregarTots() throws PersistenciaException {
        carregarCacheSiCal();
        return new ArrayList<>(cache.values());
    }

    /**
     * Carrega un usuari pel seu ID.
     *
     * @param idUsuari ID de l'usuari.
     * @return Usuari trobat o null si no existeix.
     * @throws PersistenciaException si hi ha un error de lectura.
     */
    public Usuari carregarPerId(String idUsuari) throws PersistenciaException {
        carregarCacheSiCal();
        return cache.get(idUsuari);
    }

    /**
     * Carrega un usuari pel seu email.
     *
     * @param email Email de l'usuari.
     * @return Usuari trobat o null si no existeix.
     * @throws PersistenciaException si hi ha un error de lectura.
     */
    public Usuari carregarPerEmail(String email) throws PersistenciaException {
        carregarCacheSiCal();
        for (Usuari usuari : cache.values()) {
            if (usuari.getEmail().equals(email)) {
                return usuari;
            }
        }
        return null;
    }

    /**
     * Guarda un usuari al fitxer.
     *
     * @param usuari Usuari a guardar.
     * @throws PersistenciaException si hi ha un error d'escriptura.
     */
    public void guardar(Usuari usuari) throws PersistenciaException {
        carregarCacheSiCal();
        cache.put(usuari.getIdUsuari(), usuari);
        guardarCache();
    }

    /**
     * Elimina un usuari del fitxer.
     *
     * @param idUsuari ID de l'usuari a eliminar.
     * @throws PersistenciaException si hi ha un error d'escriptura.
     */
    public void eliminar(String idUsuari) throws PersistenciaException {
        carregarCacheSiCal();
        cache.remove(idUsuari);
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
     * Carrega tots els usuaris des del fitxer al cache.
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
            if (camps.size() >= 6) {
                String idUsuari = camps.get(0);
                String nom = camps.get(1);
                String email = camps.get(2);
                String password = camps.get(3);
                boolean actiu = Boolean.parseBoolean(camps.get(4));
                String tipus = camps.size() > 5 ? camps.get(5) : "";
                String codiAdmin = camps.size() > 6 ? camps.get(6) : "";

                if (idUsuari != null && !idUsuari.isEmpty()) {
                    Usuari usuari;
                    if ("Administrador".equals(tipus)) {
                        usuari = new Administrador(idUsuari, nom, email, password, codiAdmin);
                    } else {
                        usuari = new Contestador(idUsuari, nom, email, password);
                    }
                    usuari.setActiu(actiu);
                    cache.put(idUsuari, usuari);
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

        for (Usuari usuari : cache.values()) {
            List<String> línia = new ArrayList<>();
            línia.add(usuari.getIdUsuari());
            línia.add(usuari.getNom());
            línia.add(usuari.getEmail());
            línia.add(usuari.getPassword());
            línia.add(String.valueOf(usuari.isActiu()));
            línia.add(usuari instanceof Administrador ? "Administrador" : "Contestador");
            línia.add(usuari instanceof Administrador ? ((Administrador) usuari).getCodiAdmin() : "");
            dades.add(línia);
        }

        CsvUtils.escriureFitxer(pathFitxer, List.of(CAPÇALERA), dades);
    }
}

