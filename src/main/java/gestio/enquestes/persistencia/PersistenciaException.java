package gestio.enquestes.persistencia;

/**
 * Excepció personalitzada per errors relacionats amb la persistència de dades.
 * Encapsula errors d'IO, errors de parseig de CSV i altres problemes relacionats
 * amb la lectura/escriptura de fitxers.
 *
 * @author Sistema de Gestió d'Enquestes
 */
public class PersistenciaException extends Exception {

    /**
     * Crea una nova excepció de persistència amb un missatge d'error.
     *
     * @param missatge Missatge descriptiu de l'error.
     */
    public PersistenciaException(String missatge) {
        super(missatge);
    }

    /**
     * Crea una nova excepció de persistència amb un missatge i una causa.
     *
     * @param missatge Missatge descriptiu de l'error.
     * @param causa    Excepció que va causar aquest error.
     */
    public PersistenciaException(String missatge, Throwable causa) {
        super(missatge, causa);
    }
}

