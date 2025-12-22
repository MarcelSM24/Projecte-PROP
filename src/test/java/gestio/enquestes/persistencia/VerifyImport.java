package gestio.enquestes.persistencia;

import gestio.enquestes.domini.models.Enquesta;
import java.io.File;

/**
 * Utilitat de prova manual per verificar la importació d'enquestes des de
 * fitxers CSV.
 * Serveix per validar que tant l'estructura de l'enquesta com les dades es
 * carreguen correctament.
 *
 * @author Pol Ormad
 */
public class VerifyImport {
    /**
     * Mètode principal que executa la prova de verificació.
     * Importa un fitxer CSV predefinit i mostra per consola els detalls de
     * l'enquesta importada,
     * incloent preguntes i respostes, per comprovar-ne la integritat.
     *
     * @param args Arguments de la línia de comandes (no utilitzats).
     */
    public static void main(String[] args) {
        try {
            System.out.println("Starting import verification...");
            CtrlPersistencia ctrl = new CtrlPersistencia();

            // Corrected file path
            String csvPath = "/Users/marcelsm/subgrup-prop43.3/csv-files/loan-test-importable.csv";
            File f = new File(csvPath);
            if (!f.exists()) {
                System.err.println("File not found: " + csvPath);
                System.exit(1);
            }

            Enquesta e = ctrl.importarEnquestaCSV(csvPath, new int[1]);

            System.out.println("Successfully imported survey: " + e.getTitol());
            System.out.println("Number of questions: " + e.getPreguntes().size());
            System.out.println("Number of responses: " + e.getRespostes().size());

            if (!e.getPreguntes().isEmpty()) {
                gestio.enquestes.domini.models.Pregunta p1 = e.getPreguntes().get(0);
                System.out.println("First Question: " + p1.getEnunciatPregunta());
                if (p1 instanceof gestio.enquestes.domini.models.PreguntaUnicaNoOrdenada) {
                    gestio.enquestes.domini.models.PreguntaUnicaNoOrdenada puno = (gestio.enquestes.domini.models.PreguntaUnicaNoOrdenada) p1;
                    System.out.println("Options Count: " + puno.getOpcions().size());
                    for (String opt : puno.getOpcions()) {
                        System.out.println(" - " + opt);
                    }
                    if (puno.getOpcions().size() != 2) {
                        throw new RuntimeException("Expected 2 options for Gender, found " + puno.getOpcions().size());
                    }
                }
            }

            if (e.getRespostes().isEmpty()) {
                System.out.println(
                        "WARNING: No responses imported. If the CSV has responses, this might be an issue (unless they were filtered out).");
            } else {
                System.out.println("First responder email: " + e.getRespostes().get(0).getContestador().getEmail());
            }

        } catch (Exception e) {
            e.printStackTrace();
            System.exit(1);
        }
    }
}
