package gestio.enquestes.persistencia;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Gestiona les rutes dels fitxers de persistència de manera compatible
 * amb qualsevol sistema operatiu.
 * Crea automàticament el directori base si no existeix, amb fallback
 * a un directori alternatiu si no es pot crear al directori d'execució.
 *
 * @author Sistema de Gestió d'Enquestes
 * @author Pol Ormad
 */
public class PathProvider {

    /** Nom del directori base per defecte */
    private static final String DIRECTORI_BASE = "data";

    /** Nom del directori alternatiu al home de l'usuari */
    private static final String DIRECTORI_ALTERNATIU = ".enquestes";

    /** Ruta base on es guarden els fitxers de persistència */
    private static Path basePath;

    /**
     * Inicialitza el PathProvider i crea el directori base si no existeix.
     * Intenta crear el directori al directori d'execució, i si falla,
     * utilitza el directori home de l'usuari.
     */
    public static void inicialitzar() {
        if (basePath == null) {
            // Intentar crear al directori d'execució
            Path directoriExecucio = Paths.get("").toAbsolutePath().resolve(DIRECTORI_BASE);
            try {
                Files.createDirectories(directoriExecucio);
                basePath = directoriExecucio;
            } catch (Exception e) {
                // Fallback al directori home de l'usuari
                String userHome = System.getProperty("user.home");
                Path directoriHome = Paths.get(userHome, DIRECTORI_ALTERNATIU, DIRECTORI_BASE);
                try {
                    Files.createDirectories(directoriHome);
                    basePath = directoriHome;
                } catch (Exception e2) {
                    throw new RuntimeException(
                            "No s'ha pogut crear el directori de persistència ni a " +
                                    directoriExecucio + " ni a " + directoriHome, e2);
                }
            }
        }
    }

    /**
     * Retorna la ruta base on es guarden els fitxers de persistència.
     *
     * @return Path del directori base.
     */
    public static Path getBasePath() {
        if (basePath == null) {
            inicialitzar();
        }
        return basePath;
    }

    /**
     * Retorna la ruta completa per a un fitxer CSV donat el seu nom.
     *
     * @param nomFitxer Nom del fitxer (sense extensió .csv).
     * @return Path complet del fitxer CSV.
     */
    public static Path getPathFitxer(String nomFitxer) {
        return getBasePath().resolve(nomFitxer + ".csv");
    }

    /**
     * Assegura que el directori base existeix, creant-lo si cal.
     *
     * @throws PersistenciaException si no es pot crear el directori.
     */
    public static void assegurarDirectoriBase() throws PersistenciaException {
        try {
            Files.createDirectories(getBasePath());
        } catch (Exception e) {
            throw new PersistenciaException(
                    "Error en crear el directori de persistència: " + getBasePath(), e);
        }
    }
}

