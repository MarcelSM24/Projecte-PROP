package gestio.enquestes.persistencia;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Utilitats per a la lectura i escriptura de fitxers CSV amb separador
 * punt i coma (;) i codificació UTF-8.
 * Gestiona l'escapament de caràcters especials i la serialització
 * de llistes utilitzant el separador |.
 *
 * @author Sistema de Gestió d'Enquestes
 * @author Pol Ormad
 */
public class CsvUtils {

    /** Separador de camps CSV */
    private static final String SEPARADOR = ";";

    /** Separador per a llistes dins d'un camp */
    private static final String SEPARADOR_LLISTA = "|";

    /** Caràcter d'escapament */
    private static final String ESCAPE = "\\";

    /**
     * Escapa un valor per a ser escrit en CSV.
     * Escapa el separador, el separador de llista i el caràcter d'escapament.
     *
     * @param valor Valor a escapar.
     * @return Valor escapado.
     */
    public static String escapar(String valor) {
        if (valor == null) {
            return "";
        }
        // Escapar primer el caràcter d'escapament, després els altres
        return valor.replace(ESCAPE, ESCAPE + ESCAPE)
                .replace(SEPARADOR, ESCAPE + SEPARADOR)
                .replace(SEPARADOR_LLISTA, ESCAPE + SEPARADOR_LLISTA);
    }

    /**
     * Desescapa un valor llegit des de CSV.
     *
     * @param valor Valor a desescapar.
     * @return Valor desescapat.
     */
    public static String desescapar(String valor) {
        if (valor == null || valor.isEmpty()) {
            return "";
        }
        // Desescapar en ordre invers
        return valor.replace(ESCAPE + SEPARADOR_LLISTA, SEPARADOR_LLISTA)
                .replace(ESCAPE + SEPARADOR, SEPARADOR)
                .replace(ESCAPE + ESCAPE, ESCAPE);
    }

    /**
     * Serialitza una llista de valors utilitzant el separador de llista.
     *
     * @param llista Llista de valors a serialitzar.
     * @return String serialitzat amb valors separats per |.
     */
    public static String serialitzarLlista(List<String> llista) {
        if (llista == null || llista.isEmpty()) {
            return "";
        }
        List<String> valorsEscapats = new ArrayList<>();
        for (String valor : llista) {
            valorsEscapats.add(escapar(valor));
        }
        return String.join(SEPARADOR_LLISTA, valorsEscapats);
    }

    /**
     * Deserialitza una llista de valors des d'un string.
     *
     * @param valor String serialitzat amb valors separats per |.
     * @return Llista de valors deserialitzats.
     */
    public static List<String> deserialitzarLlista(String valor) {
        if (valor == null || valor.isEmpty()) {
            return new ArrayList<>();
        }
        List<String> resultat = new ArrayList<>();
        String[] parts = valor.split("(?<!\\\\)\\|", -1);
        for (String part : parts) {
            resultat.add(desescapar(part));
        }
        return resultat;
    }

    /**
     * Llegeix totes les línies d'un fitxer CSV, retornant una llista de camps per línia.
     *
     * @param pathFitxer Ruta del fitxer CSV.
     * @return Llista de línies, cada una amb una llista de camps.
     * @throws PersistenciaException si hi ha un error de lectura.
     */
    public static List<List<String>> llegirFitxer(Path pathFitxer) throws PersistenciaException {
        List<List<String>> línies = new ArrayList<>();
        if (!Files.exists(pathFitxer)) {
            return línies; // Retornar llista buida si el fitxer no existeix
        }

        try (BufferedReader reader = Files.newBufferedReader(pathFitxer, StandardCharsets.UTF_8)) {
            String línia;
            while ((línia = reader.readLine()) != null) {
                if (!línia.trim().isEmpty()) {
                    List<String> camps = parsejarLínia(línia);
                    línies.add(camps);
                }
            }
        } catch (IOException e) {
            throw new PersistenciaException("Error en llegir el fitxer: " + pathFitxer, e);
        }

        return línies;
    }

    /**
     * Escriu un fitxer CSV amb les dades proporcionades.
     *
     * @param pathFitxer Ruta del fitxer CSV.
     * @param capçalera Capçalera del fitxer (primera línia).
     * @param dades     Llista de línies, cada una amb una llista de camps.
     * @throws PersistenciaException si hi ha un error d'escriptura.
     */
    public static void escriureFitxer(Path pathFitxer, List<String> capçalera, List<List<String>> dades)
            throws PersistenciaException {
        try {
            // Assegurar que el directori pare existeix
            Files.createDirectories(pathFitxer.getParent());

            try (BufferedWriter writer = Files.newBufferedWriter(pathFitxer, StandardCharsets.UTF_8)) {
                // Escriure capçalera
                if (capçalera != null && !capçalera.isEmpty()) {
                    escriureLínia(writer, capçalera);
                }

                // Escriure dades
                for (List<String> línia : dades) {
                    escriureLínia(writer, línia);
                }
            }
        } catch (IOException e) {
            throw new PersistenciaException("Error en escriure el fitxer: " + pathFitxer, e);
        }
    }

    /**
     * Escriu una línia al fitxer CSV.
     *
     * @param writer BufferedWriter per escriure.
     * @param camps  Llista de camps a escriure.
     * @throws IOException si hi ha un error d'escriptura.
     */
    private static void escriureLínia(BufferedWriter writer, List<String> camps) throws IOException {
        List<String> campsEscapats = new ArrayList<>();
        for (String camp : camps) {
            campsEscapats.add(escapar(camp != null ? camp : ""));
        }
        writer.write(String.join(SEPARADOR, campsEscapats));
        writer.newLine();
    }

    /**
     * Parseja una línia CSV separant els camps.
     *
     * @param línia Línia CSV a parsejar.
     * @return Llista de camps desescapats.
     */
    public static List<String> parsejarLínia(String línia) {
        List<String> camps = new ArrayList<>();
        StringBuilder campActual = new StringBuilder();
        boolean dinsEscape = false;

        for (int i = 0; i < línia.length(); i++) {
            char c = línia.charAt(i);

            if (dinsEscape) {
                // Preservem el caràcter d'escapament i el caràcter següent
                campActual.append('\\');
                campActual.append(c);
                dinsEscape = false;
            } else if (c == '\\') {
                dinsEscape = true;
            } else if (c == ';') {
                camps.add(desescapar(campActual.toString()));
                campActual = new StringBuilder();
            } else {
                campActual.append(c);
            }
        }

        // Afegir l'últim camp
        camps.add(desescapar(campActual.toString()));

        return camps;
    }

    /**
     * Valida que una capçalera tingui el nombre esperat de columnes.
     *
     * @param capçalera      Capçalera llegida.
     * @param columnesEsperades Nombre de columnes esperades.
     * @throws PersistenciaException si el nombre de columnes no coincideix.
     */
    public static void validarCapçalera(List<String> capçalera, int columnesEsperades)
            throws PersistenciaException {
        if (capçalera == null || capçalera.size() != columnesEsperades) {
            throw new PersistenciaException(
                    "Capçalera invàlida. S'esperaven " + columnesEsperades +
                            " columnes però s'han trobat " +
                            (capçalera == null ? 0 : capçalera.size()));
        }
    }
}

