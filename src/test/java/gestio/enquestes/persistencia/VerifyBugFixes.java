package gestio.enquestes.persistencia;

import gestio.enquestes.domini.controladors.CtrlDomini;
import gestio.enquestes.domini.models.Contestador;
import gestio.enquestes.domini.models.Enquesta;
import gestio.enquestes.domini.models.RespostaAEnquesta;
import gestio.enquestes.domini.models.RespostaAPregunta;
import gestio.enquestes.domini.models.clustering.distancies.TipusDistancia;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class VerifyBugFixes {

    public static void main(String[] args) {
        System.out.println("=== Verificant Fix de Bugs ===");

        // 1. Setup Environment
        Path dataDir = Paths.get("data");
        Path backupDir = Paths.get("data_backup_test");

        try {
            // Backup
            if (Files.exists(dataDir)) {
                // Simple backup (copying files not dir structure for brevity, assuming flat)
                Files.createDirectories(backupDir);
                Files.list(dataDir).forEach(p -> {
                    try {
                        Files.copy(p, backupDir.resolve(p.getFileName()));
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                });
            }

            // Nuke respostes and clusterings specifically for clean test
            Files.deleteIfExists(dataDir.resolve("respostes_enquesta.csv"));
            Files.deleteIfExists(dataDir.resolve("clusterings.csv"));
            Files.deleteIfExists(dataDir.resolve("enquestes.csv"));
            Files.deleteIfExists(dataDir.resolve("usuaris.csv"));
            Files.deleteIfExists(dataDir.resolve("categories.csv"));

            // Initialize fresh CtrlDomini (creates files)
            CtrlDomini ctrl = new CtrlDomini();

            // Create Admin
            ctrl.crearAdministrador("admin", "Admin", "admin@test.com", "password123");
            ctrl.crearCategoria("admin@test.com", "General");
            int codiEnquesta = ctrl.crearEnquesta("Enquesta Test", "Desc", "General", "admin@test.com");
            ctrl.afegirPreguntaNumerica(codiEnquesta, "Pregunta 1", 0, 10);

            // Create User and Answer
            ctrl.crearContestador("user1", "Bob", "bob@test.com", "password123");
            List<Map<String, Object>> respostes = new ArrayList<>();
            respostes.add(Map.of("tipus", "PreguntaNumerica", "valor", 5, "valorMax", 10, "valorMin", 0));
            ctrl.afegirRespostaAEnquestaAmbDades(codiEnquesta, "bob@test.com", respostes);

            System.out.println("[OK] Setup completat. Bob ha respost.");

            // 2. Test Deletion Retention
            System.out.println("\n--- Test 1: Eliminació d'Usuari ---");
            ctrl.eliminarUsuari("admin@test.com", "bob@test.com");
            System.out.println("Usuari Bob eliminat.");

            // Simulate App Restart (Reload)
            ctrl = new CtrlDomini();
            // Check if response exists
            Enquesta enquesta = ctrl.obtenirEnquesta(codiEnquesta);
            List<RespostaAEnquesta> responses = enquesta.getRespostes();

            if (responses.size() == 1) {
                Contestador c = responses.get(0).getContestador();
                System.out.println("Resposta trobada de: " + c.getNom() + " (" + c.getEmail() + ")");
                if (c.getNom().contains("Eliminat")) {
                    System.out.println("[OK] La resposta persisteix i l'usuari està marcat com eliminat.");
                } else {
                    System.out.println("[WARN] La resposta persisteix però el nom no indica eliminació: " + c.getNom());
                }
            } else {
                System.err.println("[FAIL] La resposta ha desaparegut!");
            }

            // 3. Test Empty Clustering Crash
            System.out.println("\n--- Test 2: Clustering amb dades buides ---");
            // Create a clustering on this survey (which has 1 response now)
            String idCluster = ctrl.executarClustering(codiEnquesta, 1, "kmeans-random", TipusDistancia.EUCLIDIANA);
            System.out.println("Clustering creat: " + idCluster);

            // Now MANUALLY delete respostes_enquesta.csv to simulate data corruption/wiping
            Files.delete(dataDir.resolve("respostes_enquesta.csv"));
            System.out.println("Fitxer de respostes eliminat manualment.");

            try {
                // Reload app
                ctrl = new CtrlDomini();
                System.out.println("[OK] L'aplicació s'ha iniciat sense petar.");

                // Check if clustering is gone
                if (ctrl.obtenirInfoClustering(idCluster) == null) {
                    System.out.println("[OK] El clustering invàlid ha estat ignorat.");
                } else {
                    System.err.println("[FAIL] El clustering encara existeix (això és estrany si no hi ha dades)!");
                }

            } catch (Exception e) {
                System.err.println("[FAIL] L'aplicació ha petat inicialitzant: " + e.getMessage());
                e.printStackTrace();
            }

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            // Restore? Maybe not for inspection.
            System.out.println("\nTest finalitzat.");
        }
    }
}
