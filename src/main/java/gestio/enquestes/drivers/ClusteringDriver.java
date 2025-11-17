package gestio.enquestes.drivers;

import gestio.enquestes.domini.controladors.CtrlDomini;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList; 
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Scanner;   
import java.util.stream.Collectors;

/**
 * Driver interactiu per provar les funcionalitats de clustering.
 * 
 * Es pot utilitzar el driver de manera interactiva desde la linia de comandes.
 * 
 * 
 * Per la gestió de l'enquesta, es poden crear, afegir preguntes, afegir respostes de manera interactiva.
 * Ademes tambe hem afegit la funcionalitat d'importar enquestes des d'un fitxer CSV.
 * 
 * En un futur es podran manejar més d'una enquesta alhora. Actualment esta limitat a una sola.
 * 
 * Format CSV esperat:
 * 
 *   Línia 1: Nom, Descripció, categoria, creador
 *   Línies següents (preguntes): TipusPregunta, enunciat, valormax/min o opcions
 *     - NUMERICA: TipusPregunta, enunciat, min-max (ex: "18-80" o "18,80")
 *     - ORDENADA/NO_ORDENADA/MULTIPLE: TipusPregunta, enunciat, opcions separades per ; o , (ex: "Mai;Poc;Normal")
 *     - LLIURE: TipusPregunta, enunciat, (buit)
 *   Línies següents (respostes): nom_contestador, resposta1, resposta2, ...
 *     - Numèrica: valor numèric
 *     - Ordenada/No ordenada: índex (0-based)
 *     - Múltiple: índexs separats per ; o , (ex: "0;2;3" o "0,2,3")
 *     - Lliure: text directe
 * 
 * Per un exemple de fitxer CSV, vegeu el fitxer "enquesta_exemple.csv" a la carpeta "EXE/ClusteringDriver/enquesta_exemple.csv".
 * 
 * @author Marcel Sanz Magnusson
 */
public class ClusteringDriver {

    private static CtrlDomini ctrlDomini; /** Controlador de domini */
    private static Scanner scanner; /** Scanner per llegir les entrades de l'usuari */
    private static Integer codiEnquestaActual; /** Codi de l'enquesta actual */

    /**
     * Mètode principal que inicia el driver de clustering.
     * 
     * @param args Paràmetres de la línia d'ordres (no s'utilitzen)
     */
    public static void main(String[] args) {
        ctrlDomini = new CtrlDomini();
        scanner = new Scanner(System.in);
        codiEnquestaActual = null;

        boolean continuar = true;
        while (continuar) {
            try {
                mostrarMenuPrincipal();
                int opcio = llegirOpcio();
                
                switch (opcio) {
                    case 1:
                        gestionarEnquesta();
                        break;
                    case 2:
                        executarClustering();
                        break;
                    case 3:
                        visualitzarClustering();
                        break;
                    case 4:
                        esborrarClustering();
                        break;
                    case 0:
                        continuar = false;
                        break;
                    default:
                        System.out.println("Opció no vàlida. Torna a intentar.");
                }
            } catch (Exception e) {
                System.err.println("Error: " + e.getMessage());
                e.printStackTrace();
            }
            System.out.println();
        }

        System.out.println("Fins Aviat!");
        scanner.close();
    }

    /**
     * Mostra el menú principal.
     */
    private static void mostrarMenuPrincipal() {
        System.out.println("=== MENÚ PRINCIPAL ===");
        String titol = null;
        if (codiEnquestaActual != null) {
            Map<String, Object> info = ctrlDomini.obtenirInfoEnquesta(codiEnquestaActual);
            if (info != null) {
                titol = (String) info.get("titol");
            }
        }
        System.out.println("Enquesta actual: " + (titol != null ? titol : "Cap"));
        System.out.println();
        System.out.println("1. Gestionar Enquesta");
        System.out.println("2. Executar Clustering");
        System.out.println("3. Visualitzar Clustering");
        System.out.println("4. Esborrar Clustering");
        System.out.println("0. Sortir");
        System.out.print("Escull una opció: ");
    }

    /**
     * Llegeix una opció de l'usuari.
     * 
     * @return L'opció llegida
     */
    private static int llegirOpcio() {
        try {
            String linia = scanner.nextLine().trim();
            return Integer.parseInt(linia);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    /**
     * Gestiona l'enquesta.
     */
    private static void gestionarEnquesta() {
        System.out.println("\n=== GESTIÓ D'ENQUESTA ===");
        System.out.println("1. Crear nova enquesta");
        System.out.println("2. Afegir pregunta");
        System.out.println("3. Afegir resposta");
        System.out.println("4. Importar enquesta des de CSV");
        System.out.println("5. Veure enquesta actual");
        System.out.println("6. Tornar");
        System.out.print("Opció: ");
        int opcio = llegirOpcio();
        
        switch (opcio) {
            case 1:
                crearEnquestaInteractiva();
                break;
            case 2:
                afegirPreguntaInteractiva();
                break;
            case 3:
                afegirRespostaInteractiva();
                break;
            case 4:
                importarCSV();
                break;
            case 5:
                mostrarEnquestaActual();
                break;
        }
    }

    /**
     * Crea una enquesta de manera interactiva.
     */
    private static void crearEnquestaInteractiva() {
        System.out.print("Títol de l'enquesta: ");
        String titol = scanner.nextLine().trim();
        
        System.out.print("Descripció: ");
        String descripcio = scanner.nextLine().trim();
        
        System.out.print("Categoria: ");
        String nomCategoria = scanner.nextLine().trim();
        
        System.out.print("Creador (email de l'administrador): ");
        String emailCreador = scanner.nextLine().trim();
        
        try {
            // Crear categoria si no existeix
            if (ctrlDomini.obtenirCategoria(nomCategoria) == null) {
                ctrlDomini.crearCategoria(nomCategoria);
            }
            
            // Crear administrador si no existeix
            if (ctrlDomini.obtenirAdministrador(emailCreador) == null) {
                ctrlDomini.crearAdministrador(
                    emailCreador, 
                    emailCreador.split("@")[0], 
                    emailCreador, 
                    "password", 
                    "admin"
                );
            }
            
            codiEnquestaActual = ctrlDomini.crearEnquesta(titol, descripcio, nomCategoria, emailCreador);
            System.out.println("Enquesta creada amb èxit! Codi: " + codiEnquestaActual);
        } catch (Exception e) {
            System.err.println("Error creant l'enquesta: " + e.getMessage());
        }
    }

    /**
     * Afegeix una pregunta de manera interactiva.
     */
    private static void afegirPreguntaInteractiva() {
        if (codiEnquestaActual == null) {
            System.out.println("Primer has de crear una enquesta.");
            return;
        }
        
        System.out.println("Tipus de pregunta:");
        System.out.println("1. Numèrica");
        System.out.println("2. Única Ordenada (ex: escala Likert)");
        System.out.println("3. Única No Ordenada (ex: opcions múltiples)");
        System.out.println("4. Conjunts No Ordenada (múltiples seleccions)");
        System.out.println("5. Text Lliure");
        System.out.print("Opció: ");
        int tipus = llegirOpcio();
        
        System.out.print("Enunciat de la pregunta: ");
        String enunciat = scanner.nextLine().trim();
        
        try {
            switch (tipus) {
                case 1:
                    System.out.print("Valor mínim: ");
                    int min = llegirOpcio();
                    System.out.print("Valor màxim: ");
                    int max = llegirOpcio();
                    ctrlDomini.afegirPreguntaNumerica(codiEnquestaActual, enunciat, min, max);
                    break;
                    
                case 2:
                    System.out.print("Introdueix les opcions separades per comes: ");
                    String opcionsOrd = scanner.nextLine().trim();
                    List<String> llistaOrd = Arrays.asList(opcionsOrd.split(","));
                    ctrlDomini.afegirPreguntaUnicaOrdenada(codiEnquestaActual, enunciat, llistaOrd);
                    break;
                    
                case 3:
                    System.out.print("Introdueix les opcions separades per comes: ");
                    String opcionsNoOrd = scanner.nextLine().trim();
                    List<String> llistaNoOrd = Arrays.asList(opcionsNoOrd.split(","));
                    ctrlDomini.afegirPreguntaUnicaNoOrdenada(codiEnquestaActual, enunciat, llistaNoOrd);
                    break;
                    
                case 4:
                    System.out.print("Introdueix les opcions separades per comes: ");
                    String opcionsMult = scanner.nextLine().trim();
                    List<String> llistaMult = Arrays.asList(opcionsMult.split(","));
                    ctrlDomini.afegirPreguntaConjuntsNoOrdenada(codiEnquestaActual, enunciat, llistaMult);
                    break;
                    
                case 5:
                    ctrlDomini.afegirPreguntaLliure(codiEnquestaActual, enunciat);
                    break;
                    
                default:
                    System.out.println("Tipus no vàlid.");
                    return;
            }
            System.out.println("Pregunta afegida amb èxit!");
        } catch (Exception e) {
            System.err.println("Error afegint la pregunta: " + e.getMessage());
        }
    }

    /**
     * Afegeix una resposta de manera interactiva.
     */
    private static void afegirRespostaInteractiva() {
        if (codiEnquestaActual == null) {
            System.out.println("Primer has de crear una enquesta.");
            return;
        }
        
        List<Map<String, Object>> infoPreguntes = ctrlDomini.obtenirInfoPreguntes(codiEnquestaActual);
        if (infoPreguntes.isEmpty()) {
            System.out.println("L'enquesta no té preguntes.");
            return;
        }
        
        System.out.print("Email del contestador: ");
        String emailContestador = scanner.nextLine().trim();
        
        // Crear contestador si no existeix
        if (ctrlDomini.obtenirContestador(emailContestador) == null) {
            String nom = emailContestador.split("@")[0];
            ctrlDomini.crearContestador(nom, nom, emailContestador, "password");
        }
        
        List<Map<String, Object>> dadesRespostes = new ArrayList<>();
        
        for (int i = 0; i < infoPreguntes.size(); i++) {
            Map<String, Object> infoPregunta = infoPreguntes.get(i);
            String enunciat = (String) infoPregunta.get("enunciat");
            String tipus = (String) infoPregunta.get("tipus");
            
            System.out.println("\nPregunta " + (i + 1) + ": " + enunciat);
            System.out.println("Tipus: " + tipus);
            
            Map<String, Object> dadesResposta = new HashMap<>();
            dadesResposta.put("tipus", tipus);
            
            if ("PreguntaNumerica".equals(tipus)) {
                int valorMin = (Integer) infoPregunta.get("valorMin");
                int valorMax = (Integer) infoPregunta.get("valorMax");
                System.out.print("Valor numèric (" + valorMin + "-" + valorMax + "): ");
                int valor = llegirOpcio();
                dadesResposta.put("valor", valor);
                dadesResposta.put("valorMax", valorMax);
                dadesResposta.put("valorMin", valorMin);
                
            } else if ("PreguntaUnicaOrdenada".equals(tipus)) {
                List<String> opcions = (List<String>) infoPregunta.get("opcions");
                for (int j = 0; j < opcions.size(); j++) {
                    System.out.println("  " + j + ". " + opcions.get(j));
                }
                System.out.print("Índex de l'opció (0-" + (opcions.size() - 1) + "): ");
                int index = llegirOpcio();
                int numOpcions = (Integer) infoPregunta.get("numOpcions");
                dadesResposta.put("index", index);
                dadesResposta.put("numOpcions", numOpcions);
                
            } else if ("PreguntaUnicaNoOrdenada".equals(tipus)) {
                List<String> opcions = (List<String>) infoPregunta.get("opcions");
                for (int j = 0; j < opcions.size(); j++) {
                    System.out.println("  " + j + ". " + opcions.get(j));
                }
                System.out.print("Índex de l'opció (0-" + (opcions.size() - 1) + "): ");
                int index = llegirOpcio();
                dadesResposta.put("index", index);
                
            } else if ("PreguntaConjuntsNoOrdenada".equals(tipus)) {
                List<String> opcions = (List<String>) infoPregunta.get("opcions");
                for (int j = 0; j < opcions.size(); j++) {
                    System.out.println("  " + j + ". " + opcions.get(j));
                }
                System.out.print("Índexs seleccionats separats per comes (ex: 0,2,3): ");
                String seleccions = scanner.nextLine().trim();
                List<Integer> indices = Arrays.stream(seleccions.split(","))
                    .map(String::trim)
                    .map(Integer::parseInt)
                    .collect(Collectors.toList());
                int numOpcions = (Integer) infoPregunta.get("numOpcions");
                dadesResposta.put("indices", indices);
                dadesResposta.put("numOpcions", numOpcions);
                
            } else if ("PreguntaLliure".equals(tipus)) {
                System.out.print("Text lliure: ");
                String text = scanner.nextLine().trim();
                dadesResposta.put("text", text);
            }
            
            dadesRespostes.add(dadesResposta);
        }
        
        try {
            ctrlDomini.afegirRespostaAEnquestaAmbDades(codiEnquestaActual, emailContestador, dadesRespostes);
            System.out.println("\nResposta afegida amb èxit!");
        } catch (Exception e) {
            System.err.println("Error afegint la resposta: " + e.getMessage());
        }
    }

    /**
     * Importa una enquesta des d'un fitxer CSV.
     */
    private static void importarCSV() {
        System.out.print("Ruta del fitxer CSV: ");
        String ruta = scanner.nextLine().trim();
        
        try (BufferedReader br = new BufferedReader(new FileReader(ruta))) {
            String linia;
            int numLinia = 0;
            
            linia = br.readLine();
            if (linia == null || linia.trim().isEmpty()) {
                System.out.println("Error: El fitxer està buit.");
                return;
            }
            numLinia++;
            String[] metadades = linia.split(",");
            if (metadades.length < 4) {
                System.out.println("Error: Format de metadades incorrecte. Format esperat: Nom, Descripció, categoria, creador");
                return;
            }
            String titol = metadades[0].trim();
            String descripcio = metadades[1].trim();
            String nomCategoria = metadades[2].trim();
            String emailCreador = metadades[3].trim();
            
            // Crear categoria si no existeix
            if (ctrlDomini.obtenirCategoria(nomCategoria) == null) {
                ctrlDomini.crearCategoria(nomCategoria);
            }
            
            // Crear administrador si no existeix
            if (ctrlDomini.obtenirAdministrador(emailCreador) == null) {
                String nom = emailCreador.split("@")[0];
                ctrlDomini.crearAdministrador(nom, nom, emailCreador, "password", "admin");
            }
            
            codiEnquestaActual = ctrlDomini.crearEnquesta(titol, descripcio, nomCategoria, emailCreador);
            
            while ((linia = br.readLine()) != null) {
                numLinia++;
                if (linia.trim().isEmpty()) continue;
                
                String[] parts = linia.split(",");
                if (parts.length < 2) {
                    System.out.println("Advertència: Línia " + numLinia + " no té el format correcte. S'ignorarà.");
                    continue;
                }
                
                String tipusPreg = parts[0].trim().toUpperCase();
                String enunciat = parts[1].trim();
                String tercerCamp = (parts.length > 2) ? parts[2].trim() : "";
                
                if (!tipusPreg.equals("NUMERICA") && !tipusPreg.equals("ORDENADA") && 
                    !tipusPreg.equals("NO_ORDENADA") && !tipusPreg.equals("MULTIPLE") && 
                    !tipusPreg.equals("LLIURE")) {
                    break;
                }
                
                try {
                    switch (tipusPreg) {
                        case "NUMERICA":
                            int min = 0, max = 100;
                            if (!tercerCamp.isEmpty()) {
                                String[] minMax = tercerCamp.split("-");
                                if (minMax.length == 2) {
                                    try {
                                        min = Integer.parseInt(minMax[0].trim());
                                        max = Integer.parseInt(minMax[1].trim());
                                    } catch (NumberFormatException e) {
                                        minMax = tercerCamp.split(",");
                                        if (minMax.length == 2) {
                                            min = Integer.parseInt(minMax[0].trim());
                                            max = Integer.parseInt(minMax[1].trim());
                                        }
                                    }
                                }
                            }
                            ctrlDomini.afegirPreguntaNumerica(codiEnquestaActual, enunciat, min, max);
                            break;
                            
                        case "ORDENADA":
                            List<String> opcionsList = new ArrayList<>();
                            if (!tercerCamp.isEmpty()) {
                                String[] opcions = tercerCamp.contains(";") ? tercerCamp.split(";") : tercerCamp.split(",");
                                for (String op : opcions) {
                                    opcionsList.add(op.trim());
                                }
                            }
                            ctrlDomini.afegirPreguntaUnicaOrdenada(codiEnquestaActual, enunciat, opcionsList);
                            break;
                            
                        case "NO_ORDENADA":
                            List<String> opcionsList2 = new ArrayList<>();
                            if (!tercerCamp.isEmpty()) {
                                String[] opcions = tercerCamp.contains(";") ? tercerCamp.split(";") : tercerCamp.split(",");
                                for (String op : opcions) {
                                    opcionsList2.add(op.trim());
                                }
                            }
                            ctrlDomini.afegirPreguntaUnicaNoOrdenada(codiEnquestaActual, enunciat, opcionsList2);
                            break;
                            
                        case "MULTIPLE":
                            List<String> opcionsList3 = new ArrayList<>();
                            if (!tercerCamp.isEmpty()) {
                                String[] opcions = tercerCamp.contains(";") ? tercerCamp.split(";") : tercerCamp.split(",");
                                for (String op : opcions) {
                                    opcionsList3.add(op.trim());
                                }
                            }
                            ctrlDomini.afegirPreguntaConjuntsNoOrdenada(codiEnquestaActual, enunciat, opcionsList3);
                            break;
                            
                        case "LLIURE":
                            ctrlDomini.afegirPreguntaLliure(codiEnquestaActual, enunciat);
                            break;
                            
                        default:
                            System.out.println("Advertència: Tipus desconegut '" + tipusPreg + "' a la línia " + numLinia + ". S'ignorarà.");
                            continue;
                    }
                } catch (Exception e) {
                    System.out.println("Advertència: Error afegint pregunta a la línia " + numLinia + ": " + e.getMessage());
                }
            }
            
            int numResposta = 0;
            if (linia != null && !linia.trim().isEmpty()) {
                processarLiniaResposta(linia, numLinia);
                numResposta++;
            }
            
            while ((linia = br.readLine()) != null) {
                numLinia++;
                if (linia.trim().isEmpty()) continue;
                
                if (processarLiniaResposta(linia, numLinia)) {
                    numResposta++;
                }
            }
            
            List<Map<String, Object>> infoPreguntes = ctrlDomini.obtenirInfoPreguntes(codiEnquestaActual);
            
            System.out.println("Enquesta importada des de CSV amb èxit!");
            System.out.println("  Preguntes: " + infoPreguntes.size());
            System.out.println("  Respostes: " + numResposta);
            
        } catch (IOException e) {
            System.err.println("Error llegint el fitxer: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("Error processant el fitxer: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Processa una línia de respostes.
     * 
     * @param linia Línia de respostes
     * @param numLinia Número de línia
     * @return true si la línea es processada correctament, false en cas contrari
     */
    private static boolean processarLiniaResposta(String linia, int numLinia) {
        if (codiEnquestaActual == null) {
            return false;
        }
        
        List<Map<String, Object>> infoPreguntes = ctrlDomini.obtenirInfoPreguntes(codiEnquestaActual);
        if (infoPreguntes.isEmpty()) {
            return false;
        }
        
        String[] respostaArray = linia.split(",");
        int numPreguntes = infoPreguntes.size();
        
        if (respostaArray.length < 1 + numPreguntes) {
            System.out.println("Advertència: La línia " + numLinia + " no té el nombre correcte de valors. S'ignorarà.");
            return false;
        }
        
        String nomContestador = respostaArray[0].trim();
        List<Map<String, Object>> dadesRespostes = new ArrayList<>();
        
        for (int i = 0; i < numPreguntes; i++) {
            String valorStr = (i + 1 < respostaArray.length) ? respostaArray[i + 1].trim() : "";
            Map<String, Object> infoPregunta = infoPreguntes.get(i);
            String tipus = (String) infoPregunta.get("tipus");
            
            Map<String, Object> dadesResposta = new HashMap<>();
            dadesResposta.put("tipus", tipus);
            
            try {
                if ("PreguntaNumerica".equals(tipus)) {
                    int valor = valorStr.isEmpty() ? 0 : Integer.parseInt(valorStr);
                    int valorMax = (Integer) infoPregunta.get("valorMax");
                    int valorMin = (Integer) infoPregunta.get("valorMin");
                    dadesResposta.put("valor", valor);
                    dadesResposta.put("valorMax", valorMax);
                    dadesResposta.put("valorMin", valorMin);
                    
                } else if ("PreguntaUnicaOrdenada".equals(tipus)) {
                    int index = valorStr.isEmpty() ? 0 : Integer.parseInt(valorStr);
                    int numOpcions = (Integer) infoPregunta.get("numOpcions");
                    dadesResposta.put("index", index);
                    dadesResposta.put("numOpcions", numOpcions);
                    
                } else if ("PreguntaUnicaNoOrdenada".equals(tipus)) {
                    int index = valorStr.isEmpty() ? 0 : Integer.parseInt(valorStr);
                    dadesResposta.put("index", index);
                    
                } else if ("PreguntaConjuntsNoOrdenada".equals(tipus)) {
                    List<Integer> indices = new ArrayList<>();
                    if (!valorStr.isEmpty()) {
                        String[] indicesStr = valorStr.contains(";") ? valorStr.split(";") : valorStr.split(",");
                        for (String idx : indicesStr) {
                            indices.add(Integer.parseInt(idx.trim()));
                        }
                    }
                    int numOpcions = (Integer) infoPregunta.get("numOpcions");
                    dadesResposta.put("indices", indices);
                    dadesResposta.put("numOpcions", numOpcions);
                    
                } else if ("PreguntaLliure".equals(tipus)) {
                    dadesResposta.put("text", valorStr);
                }
            } catch (Exception e) {
                System.out.println("Advertència: Error processant resposta " + (i + 1) + " de la línia " + numLinia + ": " + e.getMessage());
                if ("PreguntaNumerica".equals(tipus)) {
                    int valorMax = (Integer) infoPregunta.get("valorMax");
                    int valorMin = (Integer) infoPregunta.get("valorMin");
                    dadesResposta.put("valor", 0);
                    dadesResposta.put("valorMax", valorMax);
                    dadesResposta.put("valorMin", valorMin);
                } else if ("PreguntaLliure".equals(tipus)) {
                    dadesResposta.put("text", "");
                }
            }
            
            dadesRespostes.add(dadesResposta);
        }
        
        if (dadesRespostes.size() == numPreguntes) {
            String emailContestador = nomContestador + "@example.com";
            
            // Crear contestador si no existeix
            if (ctrlDomini.obtenirContestador(emailContestador) == null) {
                ctrlDomini.crearContestador(nomContestador, nomContestador, emailContestador, "password");
            }
            
            try {
                ctrlDomini.afegirRespostaAEnquestaAmbDades(codiEnquestaActual, emailContestador, dadesRespostes);
                return true;
            } catch (Exception e) {
                System.out.println("Advertència: Error afegint resposta de la línia " + numLinia + ": " + e.getMessage());
                return false;
            }
        }
        
        return false;
    }

    /**
     * Mostra l'enquesta actual.
     */
    private static void mostrarEnquestaActual() {
        if (codiEnquestaActual == null) {
            System.out.println("No hi ha cap enquesta carregada.");
            return;
        }
        
        Map<String, Object> infoEnquesta = ctrlDomini.obtenirInfoEnquesta(codiEnquestaActual);
        if (infoEnquesta == null) {
            System.out.println("L'enquesta ja no existeix.");
            return;
        }
        
        System.out.println("\n=== ENQUESTA ACTUAL ===");
        System.out.println("Títol: " + infoEnquesta.get("titol"));
        System.out.println("Descripció: " + infoEnquesta.get("descripcio"));
        System.out.println("Categoria: " + infoEnquesta.get("categoria"));
        System.out.println("Creador: " + infoEnquesta.get("creador"));
        System.out.println("Nombre de preguntes: " + infoEnquesta.get("numPreguntes"));
        System.out.println("Nombre de respostes: " + infoEnquesta.get("numRespostes"));
        System.out.println();
        
        System.out.println("Preguntes:");
        List<Map<String, Object>> infoPreguntes = ctrlDomini.obtenirInfoPreguntes(codiEnquestaActual);
        for (int i = 0; i < infoPreguntes.size(); i++) {
            Map<String, Object> infoPregunta = infoPreguntes.get(i);
            System.out.println("  " + (i + 1) + ". " + infoPregunta.get("enunciat") + " [" + infoPregunta.get("tipus") + "]");
        }
        
        if ((Integer) infoEnquesta.get("numRespostes") > 0) {
            System.out.println("\nRespostes:");
            List<Map<String, Object>> infoRespostes = ctrlDomini.obtenirInfoRespostes(codiEnquestaActual);
            for (int i = 0; i < infoRespostes.size(); i++) {
                Map<String, Object> infoResposta = infoRespostes.get(i);
                System.out.println("  #" + i + " - " + infoResposta.get("nomContestador"));
            }
        }
    }

    /**
     * Executa el clustering.
     */
    private static void executarClustering() {
        if (codiEnquestaActual == null) {
            System.out.println("No hi ha cap enquesta carregada. Primer crea o carrega una enquesta.");
            return;
        }
        
        Map<String, Object> infoEnquesta = ctrlDomini.obtenirInfoEnquesta(codiEnquestaActual);
        if (infoEnquesta == null) {
            System.out.println("L'enquesta ja no existeix.");
            return;
        }
        
        int numRespostes = (Integer) infoEnquesta.get("numRespostes");
        if (numRespostes == 0) {
            System.out.println("L'enquesta no té respostes. Afegeix respostes abans d'executar clustering.");
            return;
        }
        
        System.out.println("\n=== EXECUTAR CLUSTERING ===");
        
        System.out.print("Nombre de clusters (k): ");
        int k = llegirOpcio();
        if (k <= 0 || k > numRespostes) {
            System.out.println("k ha de ser entre 1 i " + numRespostes);
            return;
        }
        
        System.out.println("Algoritmes disponibles:");
        System.out.println("K-Means (centroides calculats):");
        System.out.println("  1. KMeans amb inicialització Random");
        System.out.println("  2. KMeans amb inicialització KMeansPlusPlus");
        System.out.println("K-Medoids (medoids reals):");
        System.out.println("  3. KMedoids amb inicialització Random");
        System.out.println("  4. KMedoids amb inicialització KMeansPlusPlus");
        System.out.println("Altres:");
        System.out.println("  5. KMeansPlusPlus subòptim (una passada)");
        System.out.print("Escull algoritme (1-5): ");
        int algoOpcio = llegirOpcio();
        
        String algoritme = null;
        switch (algoOpcio) {
            case 1: algoritme = "kmeans-random"; break;
            case 2: algoritme = "kmeans-plusplus"; break;
            case 3: algoritme = "kmedoids-random"; break;
            case 4: algoritme = "kmedoids-plusplus"; break;
            case 5: algoritme = "kmeansplusplus-suboptim"; break;
            default:
                System.out.println("Opció no vàlida. S'utilitzarà KMeans amb inicialització KMeansPlusPlus.");
                algoritme = "kmeans-plusplus";
        }
        
        System.out.println("Tipus de distància:");
        System.out.println("1. MANHATTAN");
        System.out.println("2. EUCLIDIANA");
        System.out.print("Escull distància (1-2): ");
        int distOpcio = llegirOpcio();
        
        String tipusDistancia = (distOpcio == 2) ? "EUCLIDIANA" : "MANHATTAN";
        
        try {
            String clusteringId = ctrlDomini.executarClustering(codiEnquestaActual, k, algoritme, tipusDistancia);
            System.out.println("\nClustering executat amb èxit!");
            System.out.println("ID del clustering: " + clusteringId);
            
            Map<String, Object> infoClustering = ctrlDomini.obtenirInfoClustering(clusteringId);
            if (infoClustering != null && infoClustering.get("coeficientSilhouette") != null) {
                Double silhouette = (Double) infoClustering.get("coeficientSilhouette");
                System.out.printf(Locale.ROOT, "Coeficient de Silhouette: %.4f%n", silhouette);
            }
        } catch (Exception e) {
            System.err.println("Error executant clustering: " + e.getMessage());
        }
    }

    /**
     * Visualitza el clustering.
     */
    private static void visualitzarClustering() {
        System.out.println("\n=== VISUALITZAR CLUSTERING ===");
        
        List<String> ids = ctrlDomini.obtenirIdsClusterings();
        if (ids.isEmpty()) {
            System.out.println("No hi ha cap clustering executat.");
            return;
        }
        
        System.out.println("Clusterings disponibles:");
        for (int i = 0; i < ids.size(); i++) {
            System.out.println("  " + (i + 1) + ". " + ids.get(i));
        }
        
        System.out.print("Escull clustering (1-" + ids.size() + "): ");
        int opcio = llegirOpcio();
        if (opcio < 1 || opcio > ids.size()) {
            System.out.println("Opció no vàlida.");
            return;
        }
        
        String id = ids.get(opcio - 1);
        Map<String, Object> infoClustering = ctrlDomini.obtenirInfoClustering(id);
        if (infoClustering == null) {
            System.out.println("Clustering no trobat.");
            return;
        }
        
        System.out.println("\n=== CLUSTERING: " + id + " ===");
        System.out.println("k: " + infoClustering.get("k"));
        System.out.println("Nombre d'individus: " + infoClustering.get("numIndividus"));
        System.out.println("Tipus de distància: " + infoClustering.get("tipusDistancia"));
        if (infoClustering.get("coeficientSilhouette") != null) {
            Double silhouette = (Double) infoClustering.get("coeficientSilhouette");
            System.out.printf(Locale.ROOT, "Coeficient de Silhouette: %.4f%n", silhouette);
        }
        System.out.println();
        
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> infoRespostes = (List<Map<String, Object>>) infoClustering.get("respostes");
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> infoClusters = (List<Map<String, Object>>) infoClustering.get("clusters");
        
        for (Map<String, Object> infoCluster : infoClusters) {
            System.out.println("--- Cluster " + infoCluster.get("id") + " ---");
            System.out.println("Mida: " + infoCluster.get("mida"));
            
            Integer medoid = (Integer) infoCluster.get("representantIndex");
            if (medoid != null && medoid < infoRespostes.size()) {
                String nomContestador = (String) infoRespostes.get(medoid).get("nomContestador");
                System.out.println("Medoide: #" + medoid + " (" + nomContestador + ")");
            } else {
                System.out.println("Medoide: <no definit>");
            }
            
            if ((Boolean) infoCluster.get("esBuit")) {
                System.out.println("Cluster buit");
            } else {
                System.out.println("Membres:");
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> membres = (List<Map<String, Object>>) infoCluster.get("membres");
                for (Map<String, Object> membre : membres) {
                    int index = (Integer) membre.get("index");
                    String nomContestador = (String) membre.get("nomContestador");
                    System.out.println("  #" + index + " -> " + nomContestador);
                }
            }
            System.out.println();
        }
    }

    /**
     * Esborra el clustering.
     */
    private static void esborrarClustering() {
        System.out.println("\n=== ESBORRAR CLUSTERING ===");
        
        List<String> ids = ctrlDomini.obtenirIdsClusterings();
        if (ids.isEmpty()) {
            System.out.println("No hi ha cap clustering executat.");
            return;
        }
        
        System.out.println("Clusterings disponibles:");
        for (int i = 0; i < ids.size(); i++) {
            System.out.println("  " + (i + 1) + ". " + ids.get(i));
        }
        
        System.out.print("Escull clustering a esborrar (1-" + ids.size() + "): ");
        int opcio = llegirOpcio();
        if (opcio < 1 || opcio > ids.size()) {
            System.out.println("Opció no vàlida.");
            return;
        }
        
        String id = ids.get(opcio - 1);
        boolean esborrat = ctrlDomini.esborrarClustering(id);
        
        if (esborrat) {
            System.out.println("Clustering esborrat amb èxit.");
        } else {
            System.out.println("No s'ha pogut esborrar el clustering.");
        }
    }

}
