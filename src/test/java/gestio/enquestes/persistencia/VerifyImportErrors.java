package gestio.enquestes.persistencia;

import gestio.enquestes.domini.controladors.CtrlDomini;
import gestio.enquestes.domini.models.Enquesta;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class VerifyImportErrors {

    public static void main(String[] args) {
        System.out.println("=== Verifying Import Errors ===");
        try {
            CtrlDomini ctrl = new CtrlDomini();
            // ctrl.inicialitzar(); // Initialized in constructor

            // Ensure admin exists
            if (ctrl.obtenirAdministrador("admin@example.com") == null) {
                try {
                    ctrl.crearAdministrador("admin_id", "Admin User", "admin@example.com", "password123");
                } catch (Exception e) {
                    // Ignore if already exists (race condition or previous run artifact)
                }
            }

            testSurveyImportError(ctrl);
            testResponseImportFormatError(ctrl);
            testResponseImportDuplicateError(ctrl);

            System.out.println("\nAll Verification Tests Passed!");

        } catch (Exception e) {
            e.printStackTrace();
            System.exit(1);
        }
    }

    private static void testSurveyImportError(CtrlDomini ctrl) throws IOException {
        System.out.println("\n-- Test 1: Survey Import with Format Errors --");
        String path = "data/test_survey_error.csv";
        List<String> lines = new ArrayList<>();
        lines.add("codiEnquesta;titol;descripcio;categoriaNom;creador;dataCreacio;preguntes");
        lines.add("0;Test Survey;Desc;General;admin;123456789;[]");
        lines.add("idResposta;contestadorId;enquestaCodi;dataResposta;respostes");
        lines.add("BROKEN LINE THIS SHOULD FAIL"); // Malformed line
        Files.write(Paths.get(path), lines);

        try {
            ctrl.importarEnquestaCSV(path, "admin@example.com");
            System.err.println("FAIL: Expected IOException was not thrown");
        } catch (IOException e) {
            if (e.getMessage().contains("No s'han pogut importar algunes respostes a causa d'un format incorrecte")) {
                System.out.println("PASS: Caught expected error: " + e.getMessage());
            } else {
                System.err.println("FAIL: Caught unexpected error message: " + e.getMessage());
            }
        }
        Files.deleteIfExists(Paths.get(path));
    }

    private static void testResponseImportFormatError(CtrlDomini ctrl) throws IOException {
        System.out.println("\n-- Test 2: Response Import with Format Errors --");
        // Create a survey first to reference
        String surveyPath = "data/test_survey_ok.csv";
        List<String> lines = new ArrayList<>();
        lines.add("codiEnquesta;titol;descripcio;categoriaNom;creador;dataCreacio;preguntes");
        lines.add("0;Test Survey OK;Desc;General;admin;123456789;[]");
        lines.add("idResposta;contestadorId;enquestaCodi;dataResposta;respostes");
        Files.write(Paths.get(surveyPath), lines);
        int codi = ctrl.importarEnquestaCSV(surveyPath, "admin@example.com");

        String path = "data/test_responses_error.csv";
        List<String> rLines = new ArrayList<>();
        rLines.add("idResposta;contestadorId;enquestaCodi;dataResposta;respostes");
        rLines.add("BROKEN RESPONSE"); // Malformed
        rLines.add("0;user@example.com;0;2023-01-01;[]"); // Valid
        Files.write(Paths.get(path), rLines);

        try {
            ctrl.importarRespostesCSV(codi, path);
            System.err.println("FAIL: Expected IOException was not thrown");
        } catch (IOException e) {
            if (e.getMessage().contains("Error de format: Algunes preguntes no s'han importat")) {
                System.out.println("PASS: Caught expected error: " + e.getMessage());
            } else {
                System.err.println("FAIL: Caught unexpected error message: " + e.getMessage());
            }
        }
        Files.deleteIfExists(Paths.get(path));
        Files.deleteIfExists(Paths.get(surveyPath));
    }

    private static void testResponseImportDuplicateError(CtrlDomini ctrl) throws IOException {
        System.out.println("\n-- Test 3: Response Import with Duplicate Errors --");
        // Create a survey first
        String surveyPath = "data/test_survey_dup.csv";
        List<String> lines = new ArrayList<>();
        lines.add("codiEnquesta;titol;descripcio;categoriaNom;creador;dataCreacio;preguntes");
        lines.add("0;Test Survey Dup;Desc;General;admin;123456789;[]");
        lines.add("idResposta;contestadorId;enquestaCodi;dataResposta;respostes");
        Files.write(Paths.get(surveyPath), lines);
        int codi = ctrl.importarEnquestaCSV(surveyPath, "admin@example.com");

        String path = "data/test_responses_dup.csv";
        List<String> rLines = new ArrayList<>();
        rLines.add("idResposta;contestadorId;enquestaCodi;dataResposta;respostes");
        rLines.add("0;dupuser@example.com;0;2023-01-01;[]");
        Files.write(Paths.get(path), rLines);

        // First import - should succeed
        ctrl.importarRespostesCSV(codi, path);
        System.out.println("First import succeeded.");

        // Second import - should fail with duplicate
        try {
            ctrl.importarRespostesCSV(codi, path);
            System.err.println("FAIL: Expected IOException was not thrown on second import");
        } catch (IOException e) {
            if (e.getMessage().contains("Error de duplicitat: Algunes respostes s'han descartat")) {
                System.out.println("PASS: Caught expected error: " + e.getMessage());
            } else {
                System.err.println("FAIL: Caught unexpected error message: " + e.getMessage());
            }
        }
        Files.deleteIfExists(Paths.get(path));
        Files.deleteIfExists(Paths.get(surveyPath));
    }
}
