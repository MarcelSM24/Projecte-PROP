package gestio.enquestes.persistencia;

/**
 * Excepció personalitzada per a la gestió d'errors en la capa de Persistència.
 * 
 * Responsabilitats:
 * - Encapsular errors derivats d'operacions d'entrada/sortida (IO).
 * - Unificar el tractament d'errors de format en fitxers CSV.
 * - Proporcionar missatges descriptius per a la depuració d'errors de dades.
 * 
 * Hereta de la classe Exception de Java.
 * 
 * @author Victor Salinas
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
