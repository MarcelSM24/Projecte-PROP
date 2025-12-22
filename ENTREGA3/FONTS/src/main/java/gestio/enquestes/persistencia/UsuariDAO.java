package gestio.enquestes.persistencia;

import gestio.enquestes.domini.models.Administrador;
import gestio.enquestes.domini.models.Contestador;
import gestio.enquestes.domini.models.Usuari;

import java.util.ArrayList;
import java.util.List;

/**
 * Implementació concreta del DAO per a la gestió d'Usuaris.
 * Aquesta classe forma part de la capa de Persistència.
 * 
 * Responsabilitats:
 * - Gestionar la persistència de les entitats Usuari (Administrador i
 * Contestador) en fitxers CSV.
 * - Implementar la conversió específica entre objectes Usuari i format text
 * (serialització/deserialització).
 * - Proporcionar mètodes de cerca específics, com cercar per email.
 * - Gestionar el polimorfisme en la instanciació d'usuaris segons el seu tipus.
 * 
 * Hereta d'AbstractDAO per reutilitzar la lògica base de persistència.
 * 
 * @author Victor Salinas
 */
public class UsuariDAO extends AbstractDAO<Usuari, String> {

    private static final String NOM_FITXER = "usuaris";
    private static final String[] CAPÇALERA = { "idUsuari", "nom", "email", "password", "tipus" };

    public UsuariDAO() {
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
    protected String obtenirId(Usuari usuari) {
        return usuari.getIdUsuari();
    }

    @Override
    protected Usuari parsejarLínia(List<String> camps) {
        if (camps.size() >= 5) {
            String idUsuari = camps.get(0);
            String nom = camps.get(1);
            String email = camps.get(2);
            String password = camps.get(3);
            String tipus = camps.size() > 4 ? camps.get(4) : "";

            if (idUsuari != null && !idUsuari.isEmpty()) {
                if ("Administrador".equals(tipus)) {
                    return new Administrador(idUsuari, nom, email, password);
                } else {
                    return new Contestador(idUsuari, nom, email, password);
                }
            }
        }
        return null;
    }

    @Override
    protected List<String> serialitzarEntitat(Usuari usuari) {
        List<String> línia = new ArrayList<>();
        línia.add(usuari.getIdUsuari());
        línia.add(usuari.getNom());
        línia.add(usuari.getEmail());
        línia.add(usuari.getPassword());
        línia.add(usuari instanceof Administrador ? "Administrador" : "Contestador");
        return línia;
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
}
