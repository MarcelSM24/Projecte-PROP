package gestio.enquestes.drivers;

import gestio.enquestes.domini.controladors.CtrlClustering;
import gestio.enquestes.domini.models.*;
import gestio.enquestes.domini.models.clustering.Cluster;
import gestio.enquestes.domini.models.clustering.Clustering;
import gestio.enquestes.domini.models.clustering.distancies.TipusDistancia;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Driver interactiu per provar totes les funcionalitats de clustering.
 * 
 * <p>Permet:
 * <ul>
 *   <li>Crear enquestes i respostes manualment</li>
 *   <li>Importar enquestes des d'un fitxer CSV</li>
 *   <li>Provar tots els algoritmes i tipus de distància</li>
 *   <li>Gestionar múltiples clusterings</li>
 * </ul>
 * 
 * <p>Format CSV esperat:
 * <pre>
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
 * </pre>
 */
public class ClusteringDriver {

    private static CtrlClustering ctrlClustering;
    private static Scanner scanner;
    private static Enquesta enquestaActual;

    public static void main(String[] args) {
        ctrlClustering = new CtrlClustering();
        scanner = new Scanner(System.in);
        enquestaActual = null;

        // Bucle principal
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

    private static void mostrarMenuPrincipal() {
        System.out.println("=== MENÚ PRINCIPAL ===");
        System.out.println("Enquesta actual: " + (enquestaActual != null ? enquestaActual.getTitol() : "Cap"));
        System.out.println();
        System.out.println("1. Gestionar Enquesta");
        System.out.println("2. Executar Clustering");
        System.out.println("3. Visualitzar Clustering");
        System.out.println("4. Esborrar Clustering");
        System.out.println("0. Sortir");
        System.out.print("Escull una opció: ");
    }

    private static int llegirOpcio() {
        try {
            String linia = scanner.nextLine().trim();
            return Integer.parseInt(linia);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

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

    private static void crearEnquestaInteractiva() {
        System.out.print("Títol de l'enquesta: ");
        String titol = scanner.nextLine().trim();
        
        System.out.print("Descripció: ");
        String descripcio = scanner.nextLine().trim();
        
        System.out.print("Categoria: ");
        String nomCategoria = scanner.nextLine().trim();
        Categoria categoria = new Categoria(nomCategoria);
        
        System.out.print("Creador: ");
        String creador = scanner.nextLine().trim();
        
        enquestaActual = new Enquesta(titol, descripcio, categoria, creador);
        System.out.println("Enquesta creada amb èxit!");
    }

    private static void afegirPreguntaInteractiva() {
        if (enquestaActual == null) {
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
        
        Pregunta pregunta = null;
        
        switch (tipus) {
            case 1:
                System.out.print("Valor mínim: ");
                int min = llegirOpcio();
                System.out.print("Valor màxim: ");
                int max = llegirOpcio();
                pregunta = new PreguntaNumerica(enunciat, enquestaActual, min, max);
                break;
                
            case 2:
                System.out.print("Introdueix les opcions separades per comes: ");
                String opcionsOrd = scanner.nextLine().trim();
                List<String> llistaOrd = Arrays.asList(opcionsOrd.split(","));
                pregunta = new PreguntaUnicaOrdenada(enunciat, enquestaActual, llistaOrd);
                break;
                
            case 3:
                System.out.print("Introdueix les opcions separades per comes: ");
                String opcionsNoOrd = scanner.nextLine().trim();
                List<String> llistaNoOrd = Arrays.asList(opcionsNoOrd.split(","));
                pregunta = new PreguntaUnicaNoOrdenada(enunciat, enquestaActual, llistaNoOrd);
                break;
                
            case 4:
                System.out.print("Introdueix les opcions separades per comes: ");
                String opcionsMult = scanner.nextLine().trim();
                List<String> llistaMult = Arrays.asList(opcionsMult.split(","));
                pregunta = new PreguntaConjuntsNoOrdenada(enunciat, enquestaActual, llistaMult);
                break;
                
            case 5:
                pregunta = new PreguntaLliure(enunciat, enquestaActual);
                break;
                
            default:
                System.out.println("Tipus no vàlid.");
                return;
        }
        
        enquestaActual.afegirPregunta(pregunta);
        System.out.println("Pregunta afegida amb èxit!");
    }

    private static void afegirRespostaInteractiva() {
        if (enquestaActual == null) {
            System.out.println("Primer has de crear una enquesta.");
            return;
        }
        
        if (enquestaActual.getPreguntes().isEmpty()) {
            System.out.println("L'enquesta no té preguntes.");
            return;
        }
        
        System.out.print("Nom del contestador: ");
        String contestador = scanner.nextLine().trim();
        
        List<RespostaAPregunta> respostes = new ArrayList<>();
        List<Pregunta> preguntes = enquestaActual.getPreguntes();
        
        for (int i = 0; i < preguntes.size(); i++) {
            Pregunta p = preguntes.get(i);
            System.out.println("\nPregunta " + (i + 1) + ": " + p.getEnunciatPregunta());
            System.out.println("Tipus: " + p.getTipusPregunta());
            
            RespostaAPregunta resposta = null;
            
            if (p instanceof PreguntaNumerica) {
                PreguntaNumerica pNum = (PreguntaNumerica) p;
                System.out.print("Valor numèric (" + pNum.getValorMin() + "-" + pNum.getValorMax() + "): ");
                int valor = llegirOpcio();
                resposta = new RespostaNumerica(valor, pNum.getValorMax(), pNum.getValorMin());
                
            } else if (p instanceof PreguntaUnicaOrdenada) {
                PreguntaUnicaOrdenada pOrd = (PreguntaUnicaOrdenada) p;
                List<String> opcions = pOrd.getOpcions();
                for (int j = 0; j < opcions.size(); j++) {
                    System.out.println("  " + j + ". " + opcions.get(j));
                }
                System.out.print("Índex de l'opció (0-" + (opcions.size() - 1) + "): ");
                int index = llegirOpcio();
                resposta = new RespostaUnicaOrdenada(index, opcions.size());
                
            } else if (p instanceof PreguntaUnicaNoOrdenada) {
                PreguntaUnicaNoOrdenada pNoOrd = (PreguntaUnicaNoOrdenada) p;
                List<String> opcions = pNoOrd.getOpcions();
                for (int j = 0; j < opcions.size(); j++) {
                    System.out.println("  " + j + ". " + opcions.get(j));
                }
                System.out.print("Índex de l'opció (0-" + (opcions.size() - 1) + "): ");
                int index = llegirOpcio();
                resposta = new RespostaUnicaNoOrdenada(index);
                
            } else if (p instanceof PreguntaConjuntsNoOrdenada) {
                PreguntaConjuntsNoOrdenada pMult = (PreguntaConjuntsNoOrdenada) p;
                List<String> opcions = pMult.getOpcions();
                for (int j = 0; j < opcions.size(); j++) {
                    System.out.println("  " + j + ". " + opcions.get(j));
                }
                System.out.print("Índexs seleccionats separats per comes (ex: 0,2,3): ");
                String seleccions = scanner.nextLine().trim();
                List<Integer> indices = Arrays.stream(seleccions.split(","))
                    .map(String::trim)
                    .map(Integer::parseInt)
                    .collect(Collectors.toList());
                resposta = new RespostaConjuntsNoOrdenada(indices, opcions.size());
                
            } else if (p instanceof PreguntaLliure) {
                System.out.print("Text lliure: ");
                String text = scanner.nextLine().trim();
                resposta = new RespostaLliure(text);
            }
            
            respostes.add(resposta);
        }
        
        Contestador contestadorObj = new Contestador(contestador, contestador, contestador + "@example.com", "password");
        RespostaAEnquesta respostaEnquesta = new RespostaAEnquesta(contestadorObj, enquestaActual, respostes);
        enquestaActual.afegirResposta(respostaEnquesta);
        System.out.println("\nResposta afegida amb èxit!");
    }

    private static void importarCSV() {
        System.out.print("Ruta del fitxer CSV: ");
        String ruta = scanner.nextLine().trim();
        
        try (BufferedReader br = new BufferedReader(new FileReader(ruta))) {
            String linia;
            int numLinia = 0;
            
            // Llegir metadades (primera línia: Nom, Descripció, categoria, creador)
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
            String categoria = metadades[2].trim();
            String creador = metadades[3].trim();
            
            // Crear enquesta
            enquestaActual = new Enquesta(titol, descripcio, new Categoria(categoria), creador);
            
            // Llegir preguntes (format: TipusPregunta, enunciat, valormax/min o opcions)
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
                
                // Si el tercer camp està buit, potser és una línia de resposta (comença amb un nom que no és un tipus de pregunta)
                // Tipus vàlids: NUMERICA, ORDENADA, NO_ORDENADA, MULTIPLE, LLIURE
                if (!tipusPreg.equals("NUMERICA") && !tipusPreg.equals("ORDENADA") && 
                    !tipusPreg.equals("NO_ORDENADA") && !tipusPreg.equals("MULTIPLE") && 
                    !tipusPreg.equals("LLIURE")) {
                    // Això probablement és una línia de resposta, tornar enrere
                    break;
                }
                
                Pregunta pregunta = null;
                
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
                                    // Intentar amb coma
                                    minMax = tercerCamp.split(",");
                                    if (minMax.length == 2) {
                                        min = Integer.parseInt(minMax[0].trim());
                                        max = Integer.parseInt(minMax[1].trim());
                                    }
                                }
                            }
                        }
                        pregunta = new PreguntaNumerica(enunciat, enquestaActual, min, max);
                        break;
                        
                    case "ORDENADA":
                        List<String> opcionsList = new ArrayList<>();
                        if (!tercerCamp.isEmpty()) {
                            // Opcions separades per ; o ,
                            String[] opcions = tercerCamp.contains(";") ? tercerCamp.split(";") : tercerCamp.split(",");
                            for (String op : opcions) {
                                opcionsList.add(op.trim());
                            }
                        }
                        pregunta = new PreguntaUnicaOrdenada(enunciat, enquestaActual, opcionsList);
                        break;
                        
                    case "NO_ORDENADA":
                        List<String> opcionsList2 = new ArrayList<>();
                        if (!tercerCamp.isEmpty()) {
                            String[] opcions = tercerCamp.contains(";") ? tercerCamp.split(";") : tercerCamp.split(",");
                            for (String op : opcions) {
                                opcionsList2.add(op.trim());
                            }
                        }
                        pregunta = new PreguntaUnicaNoOrdenada(enunciat, enquestaActual, opcionsList2);
                        break;
                        
                    case "MULTIPLE":
                        List<String> opcionsList3 = new ArrayList<>();
                        if (!tercerCamp.isEmpty()) {
                            String[] opcions = tercerCamp.contains(";") ? tercerCamp.split(";") : tercerCamp.split(",");
                            for (String op : opcions) {
                                opcionsList3.add(op.trim());
                            }
                        }
                        pregunta = new PreguntaConjuntsNoOrdenada(enunciat, enquestaActual, opcionsList3);
                        break;
                        
                    case "LLIURE":
                        pregunta = new PreguntaLliure(enunciat, enquestaActual);
                        break;
                        
                    default:
                        System.out.println("Advertència: Tipus desconegut '" + tipusPreg + "' a la línia " + numLinia + ". S'ignorarà.");
                        continue;
                }
                
                if (pregunta != null) {
                    enquestaActual.afegirPregunta(pregunta);
                }
            }
            
            // Si hem sortit del bucle perquè hem trobat una línia que no és pregunta,
            // processar-la com a resposta i continuar amb les següents
            int numResposta = 0;
            if (linia != null && !linia.trim().isEmpty()) {
                // Processar la primera línia de resposta
                processarLiniaResposta(linia, numLinia);
                numResposta++;
            }
            
            // Continuar llegint respostes
            while ((linia = br.readLine()) != null) {
                numLinia++;
                if (linia.trim().isEmpty()) continue;
                
                if (processarLiniaResposta(linia, numLinia)) {
                    numResposta++;
                }
            }
            
            System.out.println("Enquesta importada des de CSV amb èxit!");
            System.out.println("  Preguntes: " + enquestaActual.getPreguntes().size());
            System.out.println("  Respostes: " + numResposta);
            
        } catch (IOException e) {
            System.err.println("Error llegint el fitxer: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("Error processant el fitxer: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private static boolean processarLiniaResposta(String linia, int numLinia) {
        if (enquestaActual == null || enquestaActual.getPreguntes().isEmpty()) {
            return false;
        }
        
        String[] respostaArray = linia.split(",");
        int numPreguntes = enquestaActual.getPreguntes().size();
        
        if (respostaArray.length < 1 + numPreguntes) {
            System.out.println("Advertència: La línia " + numLinia + " no té el nombre correcte de valors. S'ignorarà.");
            return false;
        }
        
        String nomContestador = respostaArray[0].trim();
        List<RespostaAPregunta> respostes = new ArrayList<>();
        
        for (int i = 0; i < numPreguntes; i++) {
            String valorStr = (i + 1 < respostaArray.length) ? respostaArray[i + 1].trim() : "";
            Pregunta p = enquestaActual.getPreguntes().get(i);
            RespostaAPregunta resposta = null;
            
            try {
                if (p instanceof PreguntaNumerica) {
                    int valor = valorStr.isEmpty() ? 0 : Integer.parseInt(valorStr);
                    PreguntaNumerica pNum = (PreguntaNumerica) p;
                    resposta = new RespostaNumerica(valor, pNum.getValorMax(), pNum.getValorMin());
                    
                } else if (p instanceof PreguntaUnicaOrdenada) {
                    int index = valorStr.isEmpty() ? 0 : Integer.parseInt(valorStr);
                    PreguntaUnicaOrdenada pOrd = (PreguntaUnicaOrdenada) p;
                    resposta = new RespostaUnicaOrdenada(index, pOrd.getNumOpcions());
                    
                } else if (p instanceof PreguntaUnicaNoOrdenada) {
                    int index = valorStr.isEmpty() ? 0 : Integer.parseInt(valorStr);
                    resposta = new RespostaUnicaNoOrdenada(index);
                    
                } else if (p instanceof PreguntaConjuntsNoOrdenada) {
                    List<Integer> indices = new ArrayList<>();
                    if (!valorStr.isEmpty()) {
                        String[] indicesStr = valorStr.contains(";") ? valorStr.split(";") : valorStr.split(",");
                        for (String idx : indicesStr) {
                            indices.add(Integer.parseInt(idx.trim()));
                        }
                    }
                    PreguntaConjuntsNoOrdenada pMult = (PreguntaConjuntsNoOrdenada) p;
                    resposta = new RespostaConjuntsNoOrdenada(indices, pMult.getNumOpcions());
                    
                } else if (p instanceof PreguntaLliure) {
                    resposta = new RespostaLliure(valorStr);
                }
            } catch (Exception e) {
                System.out.println("Advertència: Error processant resposta " + (i + 1) + " de la línia " + numLinia + ": " + e.getMessage());
                // Crear una resposta per defecte segons el tipus
                if (p instanceof PreguntaNumerica) {
                    PreguntaNumerica pNum = (PreguntaNumerica) p;
                    resposta = new RespostaNumerica(0, pNum.getValorMax(), pNum.getValorMin());
                } else if (p instanceof PreguntaLliure) {
                    resposta = new RespostaLliure("");
                }
            }
            
            if (resposta != null) {
                respostes.add(resposta);
            }
        }
        
        if (respostes.size() == numPreguntes) {
            Contestador contestadorObj = new Contestador(nomContestador, nomContestador, nomContestador + "@example.com", "password");
            RespostaAEnquesta resposta = new RespostaAEnquesta(contestadorObj, enquestaActual, respostes);
            enquestaActual.afegirResposta(resposta);
            return true;
        }
        
        return false;
    }

    private static void mostrarEnquestaActual() {
        if (enquestaActual == null) {
            System.out.println("No hi ha cap enquesta carregada.");
            return;
        }
        
        System.out.println("\n=== ENQUESTA ACTUAL ===");
        System.out.println("Títol: " + enquestaActual.getTitol());
        System.out.println("Descripció: " + enquestaActual.getDescripcio());
        System.out.println("Categoria: " + enquestaActual.getCategoria().getNom());
        System.out.println("Creador: " + enquestaActual.getCreador());
        System.out.println("Nombre de preguntes: " + enquestaActual.getPreguntes().size());
        System.out.println("Nombre de respostes: " + enquestaActual.getNumRespostes());
        System.out.println();
        
        System.out.println("Preguntes:");
        List<Pregunta> preguntes = enquestaActual.getPreguntes();
        for (int i = 0; i < preguntes.size(); i++) {
            Pregunta p = preguntes.get(i);
            System.out.println("  " + (i + 1) + ". " + p.getEnunciatPregunta() + " [" + p.getTipusPregunta() + "]");
        }
        
        if (enquestaActual.getNumRespostes() > 0) {
            System.out.println("\nRespostes:");
            List<RespostaAEnquesta> respostes = enquestaActual.getRespostes();
            for (int i = 0; i < respostes.size(); i++) {
                RespostaAEnquesta r = respostes.get(i);
                System.out.println("  #" + i + " - " + r.getContestador().getNom());
            }
        }
    }

    private static void executarClustering() {
        if (enquestaActual == null) {
            System.out.println("No hi ha cap enquesta carregada. Primer crea o carrega una enquesta.");
            return;
        }
        
        if (enquestaActual.getNumRespostes() == 0) {
            System.out.println("L'enquesta no té respostes. Afegeix respostes abans d'executar clustering.");
            return;
        }
        
        System.out.println("\n=== EXECUTAR CLUSTERING ===");
        
        System.out.print("Nombre de clusters (k): ");
        int k = llegirOpcio();
        if (k <= 0 || k > enquestaActual.getNumRespostes()) {
            System.out.println("k ha de ser entre 1 i " + enquestaActual.getNumRespostes());
            return;
        }
        
        System.out.println("Algoritmes disponibles:");
        System.out.println("1. KMeans amb inicialització random");
        System.out.println("2. KMeans amb inicialització KMeansPlusPlus");
        System.out.println("3. KMeansPlusPlus subòptim");
        System.out.print("Escull algoritme (1-3): ");
        int algoOpcio = llegirOpcio();
        
        String algoritme = null;
        switch (algoOpcio) {
            case 1: algoritme = "kmeans-random"; break;
            case 2: algoritme = "kmeans-plusplus"; break;
            case 3: algoritme = "kmeans-singlepass-plusplus"; break;
            default:
                System.out.println("Opció no vàlida. S'utilitzarà KMeans amb inicialització KMeansPlusPlus.");
                algoritme = "kmeans-plusplus";
        }
        
        System.out.println("Tipus de distància:");
        System.out.println("1. MANHATTAN");
        System.out.println("2. EUCLIDIANA");
        System.out.print("Escull distància (1-2): ");
        int distOpcio = llegirOpcio();
        
        TipusDistancia distancia = (distOpcio == 2) ? TipusDistancia.EUCLIDIANA : TipusDistancia.MANHATTAN;
        
        try {
            String clusteringId = ctrlClustering.executarClustering(enquestaActual, k, algoritme, distancia);
            System.out.println("\nClustering executat amb èxit!");
            System.out.println("ID del clustering: " + clusteringId);
            
            Clustering clustering = ctrlClustering.getClustering(clusteringId);
            if (clustering.getCoeficientSilhouette() != null) {
                System.out.printf(Locale.ROOT, "Coeficient de Silhouette: %.4f%n", 
                    clustering.getCoeficientSilhouette());
            }
        } catch (Exception e) {
            System.err.println("Error executant clustering: " + e.getMessage());
        }
    }

    private static void visualitzarClustering() {
        System.out.println("\n=== VISUALITZAR CLUSTERING ===");
        
        Map<String, Clustering> clusterings = ctrlClustering.getAllClusterings();
        if (clusterings.isEmpty()) {
            System.out.println("No hi ha cap clustering executat.");
            return;
        }
        
        System.out.println("Clusterings disponibles:");
        List<String> ids = new ArrayList<>(clusterings.keySet());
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
        Clustering clustering = clusterings.get(id);
        
        System.out.println("\n=== CLUSTERING: " + id + " ===");
        System.out.println("k: " + clustering.getK());
        System.out.println("Nombre d'individus: " + clustering.getNumIndividus());
        System.out.println("Tipus de distància: " + clustering.getTipusDistancia());
        if (clustering.getCoeficientSilhouette() != null) {
            System.out.printf(Locale.ROOT, "Coeficient de Silhouette: %.4f%n", 
                clustering.getCoeficientSilhouette());
        }
        System.out.println();
        
        List<RespostaAEnquesta> respostes = clustering.getEnquesta().getRespostes();
        
        for (Cluster cluster : clustering.getClusters()) {
            System.out.println("--- Cluster " + cluster.getId() + " ---");
            System.out.println("Mida: " + cluster.getMida());
            
            Integer medoid = cluster.getRepresentantIndex();
            if (medoid != null) {
                System.out.println("Medoide: #" + medoid + " (" + respostes.get(medoid).getContestador().getNom() + ")");
            } else {
                System.out.println("Medoide: <no definit>");
            }
            
            if (cluster.esBuit()) {
                System.out.println("Cluster buit");
            } else {
                System.out.println("Membres:");
                for (int index : cluster.getIndexsIndividus()) {
                    RespostaAEnquesta resposta = respostes.get(index);
                    System.out.println("  #" + index + " -> " + resposta.getContestador().getNom());
                }
            }
            System.out.println();
        }
    }

    private static void esborrarClustering() {
        System.out.println("\n=== ESBORRAR CLUSTERING ===");
        
        Map<String, Clustering> clusterings = ctrlClustering.getAllClusterings();
        if (clusterings.isEmpty()) {
            System.out.println("No hi ha cap clustering executat.");
            return;
        }
        
        System.out.println("Clusterings disponibles:");
        List<String> ids = new ArrayList<>(clusterings.keySet());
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
        boolean esborrat = ctrlClustering.esborrarClustering(id);
        
        if (esborrat) {
            System.out.println("Clustering esborrat amb èxit.");
        } else {
            System.out.println("No s'ha pogut esborrar el clustering.");
        }
    }

}
