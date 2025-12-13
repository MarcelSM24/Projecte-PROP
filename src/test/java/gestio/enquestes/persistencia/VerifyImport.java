package gestio.enquestes.persistencia;

import gestio.enquestes.domini.models.Enquesta;
import java.io.File;

public class VerifyImport {
    public static void main(String[] args) {
        try {
            System.out.println("Starting import verification...");
            CtrlPersistencia ctrl = new CtrlPersistencia();

            // This file path comes from user metadata
            String csvPath = "C:\\Users\\marce\\IdeaProjects\\subgrup-prop43.3\\csv-files\\simple-test.csv";
            File f = new File(csvPath);
            if (!f.exists()) {
                System.err.println("File not found: " + csvPath);
                System.exit(1);
            }

            Enquesta e = ctrl.importarEnquestaCSV(csvPath);

            System.out.println("Successfully imported survey: " + e.getTitol());
            System.out.println("Number of questions: " + e.getPreguntes().size());
            System.out.println("Number of responses: " + e.getRespostes().size());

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
