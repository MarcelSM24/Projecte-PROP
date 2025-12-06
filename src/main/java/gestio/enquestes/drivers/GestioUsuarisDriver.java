package gestio.enquestes.drivers;

import gestio.enquestes.domini.controladors.CtrlDomini;
import gestio.enquestes.domini.models.Administrador;
import gestio.enquestes.domini.models.Contestador;
import gestio.enquestes.domini.models.Usuari;
import java.util.List;
import java.util.Scanner;

public class GestioUsuarisDriver {

    private static final Scanner scanner = new Scanner(System.in);
    private static final CtrlDomini ctrl = new CtrlDomini();
    private static Usuari usuariActual = null;

    public static void main(String[] args) {
        System.out.println("=== DRIVER GESTIÓ USUARIS (INTERACTIU) ===");

        boolean sortir = false;
        while (!sortir) {
            mostrarMenu();
            int opcio = llegirEnter("Selecciona una opció: ");

            try {
                switch (opcio) {
                    case 1:
                        crearAdministrador();
                        break;
                    case 2:
                        crearContestador();
                        break;
                    case 3:
                        autenticarUsuari();
                        break;
                    case 4:
                        tancarSessio();
                        break;
                    case 5:
                        modificarUsuari();
                        break;
                    case 6:
                        eliminarUsuari();
                        break;
                    case 7:
                        consultarUsuaris();
                        break;
                    case 8:
                        executarTestsAutomatics();
                        break;
                    case 0:
                        sortir = true;
                        System.out.println("Sortint...");
                        break;
                    default:
                        System.out.println("Opció no vàlida.");
                }
            } catch (Exception e) {
                System.out.println("ERROR: " + e.getMessage());
            }
        }

        scanner.close();
    }

    private static void mostrarMenu() {
        System.out.println("\n--- MENÚ ---");
        if (usuariActual != null) {
            System.out.println("Usuari actual: " + usuariActual.getEmail() + " ("
                    + (usuariActual instanceof Administrador ? "Admin" : "Contestador") + ")");
        } else {
            System.out.println("Usuari actual: Cap (No autenticat)");
        }
        System.out.println("1. Crear Administrador");
        System.out.println("2. Crear Contestador");
        System.out.println("3. Autenticar Usuari (Login)");
        System.out.println("4. Tancar Sessió (Logout)");
        System.out.println("5. Modificar Usuari (Només Admin)");
        System.out.println("6. Eliminar Usuari (Només Admin)");
        System.out.println("7. Consultar/Llistar Usuaris (Només Admin)");
        System.out.println("8. Executar Tests Automàtics");
        System.out.println("0. Sortir");
    }

    private static void crearAdministrador() {
        System.out.println("\n--- Crear Administrador ---");
        String id = llegirString("ID Usuari: ");
        String nom = llegirString("Nom: ");
        String email = llegirString("Email: ");
        String password = llegirString("Password: ");
        String codiAdmin = llegirString("Codi Admin: ");

        Administrador admin = ctrl.crearAdministrador(id, nom, email, password, codiAdmin);
        System.out.println("Administrador creat: " + admin.getNom() + " (" + admin.getEmail() + ")");
    }

    private static void crearContestador() {
        System.out.println("\n--- Crear Contestador ---");
        String id = llegirString("ID Usuari: ");
        String nom = llegirString("Nom: ");
        String email = llegirString("Email: ");
        String password = llegirString("Password: ");

        Contestador user = ctrl.crearContestador(id, nom, email, password);
        System.out.println("Contestador creat: " + user.getNom() + " (" + user.getEmail() + ")");
    }

    private static void autenticarUsuari() {
        System.out.println("\n--- Autenticar Usuari ---");
        String email = llegirString("Email: ");
        String password = llegirString("Password: ");

        Usuari user = ctrl.autenticarUsuari(email, password);
        usuariActual = user;
        System.out.println("Login correcte: " + user.getNom() + " (Actiu: " + user.isActiu() + ")");
    }

    private static void tancarSessio() {
        System.out.println("\n--- Tancar Sessió ---");
        String email = llegirString("Email: ");

        ctrl.tancarSessio(email);
        if (usuariActual != null && usuariActual.getEmail().equals(email)) {
            usuariActual = null;
        }
        System.out.println("Sessió tancada correctament.");
    }

    private static void modificarUsuari() {
        System.out.println("\n--- Modificar Usuari ---");
        if (usuariActual == null) {
            System.out.println("ERROR: Cal iniciar sessió com a administrador.");
            return;
        }
        String currentEmail = llegirString("Email actual: ");

        System.out.println("Deixa en blanc els camps que no vulguis modificar.");
        String nouNom = llegirStringOpcional("Nou Nom: ");
        String nouEmail = llegirStringOpcional("Nou Email: ");
        String nouPassword = llegirStringOpcional("Nou Password: ");

        ctrl.modificarUsuari(usuariActual.getEmail(), currentEmail, nouNom, nouEmail, nouPassword, null);
        System.out.println("Usuari modificat correctament.");
    }

    private static void eliminarUsuari() {
        System.out.println("\n--- Eliminar Usuari ---");
        if (usuariActual == null) {
            System.out.println("ERROR: Cal iniciar sessió com a administrador.");
            return;
        }
        String email = llegirString("Email: ");

        ctrl.eliminarUsuari(usuariActual.getEmail(), email);
        System.out.println("Usuari eliminat correctament.");
    }

    private static void consultarUsuaris() {
        System.out.println("\n--- Consultar Usuaris ---");
        if (usuariActual == null) {
            System.out.println("ERROR: Cal iniciar sessió com a administrador.");
            return;
        }
        System.out.println("Filtres (deixa en blanc per ignorar):");
        String rol = llegirStringOpcional("Rol (Administrador/Contestador): ");
        String nom = llegirStringOpcional("Nom (parcial): ");

        List<Usuari> usuaris = ctrl.consultarUsuaris(usuariActual.getEmail(), rol, null, nom);
        System.out.println("Resultats (" + usuaris.size() + "):");
        for (Usuari u : usuaris) {
            String tipus = (u instanceof Administrador) ? "Admin" : "Contestador";
            System.out.println("- [" + tipus + "] " + u.getNom() + " (" + u.getEmail() + ") Actiu: " + u.isActiu());
        }
    }

    private static void executarTestsAutomatics() {
        System.out.println("\n--- Executant Tests Automàtics ---");
        CtrlDomini ctrlTest = new CtrlDomini();
        testCrearUsuaris(ctrlTest);
        testObtenirUsuaris(ctrlTest);
        testModificarUsuari(ctrlTest);
        testLoginLogout(ctrlTest);
        testConsultarUsuaris(ctrlTest);
        testEliminarUsuari(ctrlTest);
    }

    // --- Mètodes d'ajuda per llegir ---

    private static String llegirString(String missatge) {
        System.out.print(missatge);
        return scanner.nextLine();
    }

    private static String llegirStringOpcional(String missatge) {
        System.out.print(missatge);
        String input = scanner.nextLine();
        return input.isEmpty() ? null : input;
    }

    private static int llegirEnter(String missatge) {
        while (true) {
            try {
                System.out.print(missatge);
                return Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Si us plau, introdueix un número vàlid.");
            }
        }
    }

    // --- Tests Automàtics (Codi existent adaptat) ---

    private static void testCrearUsuaris(CtrlDomini ctrl) {
        System.out.println("\n--- Test: Crear Usuaris ---");
        try {
            // Crear Administrador
            Administrador admin = ctrl.crearAdministrador("admin1", "Admin One", "admin1@example.com", "password123",
                    "CODE1");
            if (admin != null && admin.getEmail().equals("admin1@example.com")) {
                System.out.println("OK: Administrador creat correctament.");
            } else {
                System.out.println("ERROR: Administrador no creat.");
            }

            // Crear Contestador
            Contestador user = ctrl.crearContestador("user1", "User One", "user1@example.com", "password123");
            if (user != null && user.getEmail().equals("user1@example.com")) {
                System.out.println("OK: Contestador creat correctament.");
            } else {
                System.out.println("ERROR: Contestador no creat.");
            }

            // Intentar crear duplicat
            try {
                ctrl.crearContestador("user2", "User Two", "user1@example.com", "password123");
                System.out.println("ERROR: S'hauria d'haver llançat excepció per email duplicat.");
            } catch (IllegalArgumentException e) {
                System.out.println("OK: Excepció per duplicat capturada: " + e.getMessage());
            }

        } catch (Exception e) {
            System.out.println("ERROR: Excepció inesperada: " + e.getMessage());
        }
    }

    private static void testObtenirUsuaris(CtrlDomini ctrl) {
        System.out.println("\n--- Test: Obtenir Usuaris ---");
        try {
            Administrador admin = ctrl.obtenirAdministrador("admin1@example.com");
            if (admin != null)
                System.out.println("OK: Obtenir Administrador.");
            else
                System.out.println("ERROR: Administrador no trobat.");

            Contestador user = ctrl.obtenirContestador("user1@example.com");
            if (user != null)
                System.out.println("OK: Obtenir Contestador.");
            else
                System.out.println("ERROR: Contestador no trobat.");

            List<Administrador> admins = ctrl.obtenirTotsAdministradors();
            System.out.println("Info: Total administradors: " + admins.size());

            List<Contestador> users = ctrl.obtenirTotsContestadors();
            System.out.println("Info: Total contestadors: " + users.size());

        } catch (Exception e) {
            System.out.println("ERROR: Excepció inesperada: " + e.getMessage());
        }
    }

    private static void testModificarUsuari(CtrlDomini ctrl) {
        System.out.println("\n--- Test: Modificar Usuari ---");
        try {
            // Modificar Contestador (com a admin1)
            ctrl.modificarUsuari("admin1@example.com", "user1@example.com", "User One Mod", null, "newpass123", null);
            Contestador user = ctrl.obtenirContestador("user1@example.com");
            if (user.getNom().equals("User One Mod") && user.getPassword().equals("newpass123")) {
                System.out.println("OK: Contestador modificat correctament.");
            } else {
                System.out.println("ERROR: Dades no modificades.");
            }

            // Intentar modificar Administrador (ha de fallar)
            try {
                ctrl.modificarUsuari("admin1@example.com", "admin1@example.com", "Admin Mod", null, null, null);
                System.out.println("ERROR: S'hauria d'haver llançat excepció per modificar admin.");
            } catch (IllegalArgumentException e) {
                System.out.println("OK: Excepció per modificar admin capturada: " + e.getMessage());
            }

        } catch (Exception e) {
            System.out.println("ERROR: Excepció inesperada: " + e.getMessage());
        }
    }

    private static void testLoginLogout(CtrlDomini ctrl) {
        System.out.println("\n--- Test: Login / Logout ---");
        try {
            // Login correcte
            Usuari u = ctrl.autenticarUsuari("user1@example.com", "newpass123");
            if (u != null && u.isActiu()) {
                System.out.println("OK: Login correcte.");
            } else {
                System.out.println("ERROR: Login fallit.");
            }

            // Intentar login doble
            try {
                ctrl.autenticarUsuari("user1@example.com", "newpass123");
                System.out.println("ERROR: S'hauria d'haver llançat excepció per doble login.");
            } catch (IllegalArgumentException e) {
                System.out.println("OK: Excepció per doble login capturada: " + e.getMessage());
            }

            // Logout
            ctrl.tancarSessio("user1@example.com");
            u = ctrl.obtenirContestador("user1@example.com"); // Recarregar estat
            if (!u.isActiu()) {
                System.out.println("OK: Logout correcte.");
            } else {
                System.out.println("ERROR: Logout fallit (usuari encara actiu).");
            }

            // Login incorrecte
            try {
                ctrl.autenticarUsuari("user1@example.com", "wrongpass");
                System.out.println("ERROR: S'hauria d'haver llançat excepció per password incorrecte.");
            } catch (IllegalArgumentException e) {
                System.out.println("OK: Excepció per password incorrecte capturada: " + e.getMessage());
            }

        } catch (Exception e) {
            System.out.println("ERROR: Excepció inesperada: " + e.getMessage());
        }
    }

    private static void testConsultarUsuaris(CtrlDomini ctrl) {
        System.out.println("\n--- Test: Consultar Usuaris ---");
        try {
            // Filtrar per nom (com a admin1)
            List<Usuari> resultats = ctrl.consultarUsuaris("admin1@example.com", null, null, "Mod");
            if (resultats.size() == 1 && resultats.get(0).getEmail().equals("user1@example.com")) {
                System.out.println("OK: Filtrat per nom correcte.");
            } else {
                System.out.println("ERROR: Filtrat per nom fallit.");
            }

            // Filtrar per rol
            resultats = ctrl.consultarUsuaris("admin1@example.com", "Administrador", null, null);
            if (resultats.size() >= 1) {
                System.out.println("OK: Filtrat per rol correcte.");
            } else {
                System.out.println("ERROR: Filtrat per rol fallit.");
            }

        } catch (Exception e) {
            System.out.println("ERROR: Excepció inesperada: " + e.getMessage());
        }
    }

    private static void testEliminarUsuari(CtrlDomini ctrl) {
        System.out.println("\n--- Test: Eliminar Usuari ---");
        try {
            // Eliminar Contestador (com a admin1)
            ctrl.eliminarUsuari("admin1@example.com", "user1@example.com");
            if (ctrl.obtenirContestador("user1@example.com") == null) {
                System.out.println("OK: Contestador eliminat correctament.");
            } else {
                System.out.println("ERROR: Contestador encara existeix.");
            }

            // Intentar eliminar Administrador (ha de fallar)
            try {
                ctrl.eliminarUsuari("admin1@example.com", "admin1@example.com");
                System.out.println("ERROR: S'hauria d'haver llançat excepció per eliminar admin.");
            } catch (IllegalArgumentException e) {
                System.out.println("OK: Excepció per eliminar admin capturada: " + e.getMessage());
            }

        } catch (Exception e) {
            System.out.println("ERROR: Excepció inesperada: " + e.getMessage());
        }
    }
}
