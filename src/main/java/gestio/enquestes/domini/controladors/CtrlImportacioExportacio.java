package gestio.enquestes.domini.controladors;

import gestio.enquestes.domini.models.*;
import gestio.enquestes.domini.models.clustering.Cluster;
import gestio.enquestes.domini.models.clustering.Clustering;
import gestio.enquestes.persistencia.CtrlPersistencia;
import gestio.enquestes.persistencia.CsvUtils;
import java.time.format.DateTimeFormatter;

import java.util.List;
import java.util.Map;
import java.util.ArrayList;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

/**
 * Controlador responsable de la importació i exportació de dades en format CSV.
 * 
 * @author Marcel Sanz Magnusson
 */
public class CtrlImportacioExportacio {

    private CtrlEnquesta ctrlEnquesta;
    private CtrlCategoria ctrlCategoria;
    private CtrlResposta ctrlResposta;
    private CtrlUsuari ctrlUsuari;
    private CtrlClustering ctrlClustering;
    private CtrlPersistencia ctrlPersistencia;
    private Map<Integer, Enquesta> enquestes; // Referència per accés directe quan calgui

    /**
     * Constructor que inicialitza el controlador d'importació/exportació.
     */
    public CtrlImportacioExportacio(CtrlEnquesta ctrlEnquesta, CtrlCategoria ctrlCategoria,
            CtrlResposta ctrlResposta, CtrlUsuari ctrlUsuari, CtrlClustering ctrlClustering,
            CtrlPersistencia ctrlPersistencia) {
        this.ctrlEnquesta = ctrlEnquesta;
        this.ctrlCategoria = ctrlCategoria;
        this.ctrlResposta = ctrlResposta;
        this.ctrlUsuari = ctrlUsuari;
        this.ctrlClustering = ctrlClustering;
        this.ctrlPersistencia = ctrlPersistencia;
    }

    /**
     * Estableix la referència al map d'enquestes (necessari per algunes operacions).
     */
    public void setEnquestes(Map<Integer, Enquesta> enquestes) {
        this.enquestes = enquestes;
    }

    /**
     * Importa una enquesta des d'un fitxer CSV (CU11).
     * Crea l'enquesta amb les preguntes definides al fitxer i, si el fitxer
     * inclou respostes, també les importa.
     *
     * @param rutaFitxer Ruta del fitxer CSV
     * @return Codi de l'enquesta importada
     * @throws java.io.IOException      si hi ha error llegint el fitxer
     * @throws IllegalArgumentException si el format és incorrecte
     */
    public int importarEnquestaCSV(String rutaFitxer) throws java.io.IOException {
        java.nio.file.Path path = java.nio.file.Paths.get(rutaFitxer);
        List<String> lines = java.nio.file.Files.readAllLines(path, java.nio.charset.StandardCharsets.UTF_8);

        if (lines.isEmpty()) {
            throw new IllegalArgumentException("El fitxer CSV està buit");
        }

        int i = 0;
        
        // Llegir capçalera d'enquestes
        if (i >= lines.size() || !lines.get(i).equals("codiEnquesta;titol;descripcio;categoriaNom;creador;dataCreacio;preguntes")) {
            throw new IllegalArgumentException("Format CSV incorrecte: capçalera d'enquestes no trobada");
        }
        i++;

        // Llegir dades de l'enquesta
        if (i >= lines.size()) {
            throw new IllegalArgumentException("Format CSV incorrecte: dades d'enquesta no trobades");
        }
        List<String> campsEnquesta = CsvUtils.parsejarLínia(lines.get(i));
        if (campsEnquesta.size() < 7) {
            throw new IllegalArgumentException("Format CSV incorrecte: dades d'enquesta incompletes");
        }

        // Ignorar el codiEnquesta del CSV (campsEnquesta.get(0)) per evitar duplicats
        // Sempre creem una nova enquesta amb un codi nou
        String titol = campsEnquesta.get(1);
        String descripcio = campsEnquesta.get(2);
        String nomCategoria = campsEnquesta.get(3);
        String emailCreador = campsEnquesta.get(4);
        String preguntesStr = campsEnquesta.get(6);

        // Crear categoria si no existeix
        if (ctrlCategoria.obtenirCategoria(nomCategoria) == null) {
            ctrlCategoria.crearCategoria(emailCreador, nomCategoria, "");
        }

        // Crear l'enquesta (sempre amb un codi nou, ignorant el del CSV)
        int nouCodiEnquesta = ctrlEnquesta.crearEnquesta(titol, descripcio, nomCategoria, emailCreador);
        Enquesta enquesta = ctrlEnquesta.obtenirEnquesta(nouCodiEnquesta);

        // Deserialitzar preguntes utilitzant CtrlPersistencia
        List<Pregunta> preguntes = ctrlPersistencia.deserialitzarPreguntes(preguntesStr, enquesta);
        for (Pregunta pregunta : preguntes) {
            enquesta.afegirPregunta(pregunta);
        }

        i++;

        // Llegir capçalera de respostes (si existeix)
        if (i < lines.size() && lines.get(i).equals("idResposta;contestadorId;enquestaCodi;dataResposta;respostes")) {
            i++;

            // Llegir respostes només del CSV d'importació
            // Les respostes del CSV tenen enquestaCodi = 0 i només s'han d'associar amb la nova enquesta importada
            while (i < lines.size()) {
                String line = lines.get(i).trim();
                if (line.isEmpty()) {
                    i++;
                    continue;
                }

                List<String> campsResposta = CsvUtils.parsejarLínia(line);
                if (campsResposta.size() < 5) {
                    i++;
                    continue;
                }

                // Verificar que aquesta resposta pertany a la importació (enquestaCodi = 0 o buit)
                String enquestaCodiStr = campsResposta.get(2);
                boolean esRespostaImportacio = false;
                if (enquestaCodiStr == null || enquestaCodiStr.isEmpty() || enquestaCodiStr.equals("0")) {
                    esRespostaImportacio = true;
                }

                // Només processar respostes que pertanyen a la importació (enquestaCodi = 0)
                if (!esRespostaImportacio) {
                    i++;
                    continue;
                }

                // Ignorar idResposta (campsResposta.get(0)) - sempre creem nous IDs
                String emailContestador = campsResposta.get(1);
                String respostesStr = campsResposta.get(4);

                // Crear o obtenir contestador
                Contestador contestador = ctrlUsuari.obtenirContestador(emailContestador);
                if (contestador == null) {
                    String nomContestador = emailContestador.split("@")[0];
                    contestador = ctrlUsuari.crearContestador("id_" + nomContestador, nomContestador, emailContestador, "imported");
                }

                // Deserialitzar respostes utilitzant CtrlPersistencia
                List<RespostaAPregunta> respostes = ctrlPersistencia.deserialitzarRespostes(respostesStr);
                
                // Verificar que el nombre de respostes coincideixi amb el nombre de preguntes
                if (respostes.size() != enquesta.getPreguntes().size()) {
                    // Saltar aquesta resposta si no coincideix el nombre de preguntes
                    i++;
                    continue;
                }
                
                // Verificar que el contestador no hagi respost ja aquesta enquesta
                boolean jaContestada = false;
                for (RespostaAEnquesta r : enquesta.getRespostes()) {
                    if (r.getContestador().getEmail().equals(emailContestador)) {
                        jaContestada = true;
                        break;
                    }
                }
                
                // Només afegir la resposta si el contestador no ha respost ja aquesta enquesta
                if (!jaContestada) {
                    ctrlResposta.afegirRespostaAEnquesta(nouCodiEnquesta, emailContestador, respostes);
                }

                i++;
            }
        }

        // Actualitzar nextCodi després de la importació per assegurar que sigui consecutiu
        // Calculem el màxim ID de totes les enquestes (incloent la nova importada)
        if (enquestes != null) {
            int maxCodiEnquesta = 0;
            for (Enquesta e : enquestes.values()) {
                if (e.getCodiEnquesta() > maxCodiEnquesta) {
                    maxCodiEnquesta = e.getCodiEnquesta();
                }
            }
            Enquesta.inicialitzarNextCodi(maxCodiEnquesta);
        }

        return nouCodiEnquesta;
    }

    /**
     * Exporta una enquesta a un fitxer CSV utilitzant el format de persistència (CU12).
     *
     * @param codiEnquesta Codi de l'enquesta
     * @param rutaFitxer   Ruta del fitxer CSV de sortida
     * @throws java.io.IOException      si hi ha error escrivint el fitxer
     * @throws IllegalArgumentException si l'enquesta no existeix
     */
    public void exportarEnquestaCSV(int codiEnquesta, String rutaFitxer) throws java.io.IOException {
        Enquesta enquesta = ctrlEnquesta.obtenirEnquesta(codiEnquesta);
        if (enquesta == null) {
            throw new IllegalArgumentException("L'enquesta amb codi " + codiEnquesta + " no existeix");
        }

        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        List<String> lines = new ArrayList<>();

        // Capçalera d'enquestes
        lines.add("codiEnquesta;titol;descripcio;categoriaNom;creador;dataCreacio;preguntes");

        // Dades de l'enquesta (format de persistència)
        // Utilitzem 0 com a codi per indicar que s'ha de generar un nou codi en importar
        List<String> líniaEnquesta = new ArrayList<>();
        líniaEnquesta.add("0"); // Codi temporal per evitar duplicats en importació
        líniaEnquesta.add(enquesta.getTitol() != null ? enquesta.getTitol() : "");
        líniaEnquesta.add(enquesta.getDescripcio() != null ? enquesta.getDescripcio() : "");
        líniaEnquesta.add(enquesta.getCategoria() != null ? enquesta.getCategoria().getNom() : "");
        líniaEnquesta.add(enquesta.getCreador() != null ? enquesta.getCreador() : "");
        líniaEnquesta.add(enquesta.getDataCreacio() != null ? String.valueOf(enquesta.getDataCreacio().getTime()) : "");
        líniaEnquesta.add(ctrlPersistencia.serialitzarPreguntes(enquesta.getPreguntes()));
        lines.add(String.join(";", líniaEnquesta.stream()
                .map(CsvUtils::escapar)
                .collect(java.util.stream.Collectors.toList())));

        // Capçalera de respostes
        lines.add("idResposta;contestadorId;enquestaCodi;dataResposta;respostes");

        // Dades de les respostes (format de persistència)
        // Utilitzem 0 com a ID i codi per indicar que s'han de generar nous valors en importar
        for (RespostaAEnquesta resposta : enquesta.getRespostes()) {
            List<String> líniaResposta = new ArrayList<>();
            líniaResposta.add("0"); // ID temporal per evitar duplicats en importació
            líniaResposta.add(resposta.getContestador() != null ? resposta.getContestador().getEmail() : "");
            líniaResposta.add("0"); // Codi d'enquesta temporal per evitar duplicats en importació
            líniaResposta.add(resposta.getDataResposta() != null ? 
                    resposta.getDataResposta().format(dateFormatter) : "");
            líniaResposta.add(ctrlPersistencia.serialitzarRespostes(resposta.getRespostes()));
            lines.add(String.join(";", líniaResposta.stream()
                    .map(CsvUtils::escapar)
                    .collect(java.util.stream.Collectors.toList())));
        }

        java.nio.file.Path path = java.nio.file.Paths.get(rutaFitxer);
        java.nio.file.Files.write(path, lines, java.nio.charset.StandardCharsets.UTF_8);
    }

    /**
     * Exporta els resultats d'una enquesta a CSV (CU17 - opcional).
     *
     * @param codiEnquesta Codi de l'enquesta
     * @param rutaFitxer   Ruta del fitxer CSV de sortida
     * @throws java.io.IOException      si hi ha error escrivint el fitxer
     * @throws IllegalArgumentException si l'enquesta no té respostes
     */
    public void exportarResultats(int codiEnquesta, String rutaFitxer) throws java.io.IOException {
        Enquesta enquesta = ctrlEnquesta.obtenirEnquesta(codiEnquesta);
        if (enquesta == null) {
            throw new IllegalArgumentException("L'enquesta amb codi " + codiEnquesta + " no existeix");
        }

        if (enquesta.getNumRespostes() == 0) {
            throw new IllegalArgumentException("L'enquesta no té respostes");
        }

        List<String> lines = new ArrayList<>();

        // Capçalera: Contestador + preguntes
        StringBuilder header = new StringBuilder("Contestador");
        for (int i = 0; i < enquesta.getPreguntes().size(); i++) {
            header.append(",Pregunta ").append(i + 1);
        }
        lines.add(header.toString());

        // Dades de respostes
        for (RespostaAEnquesta resposta : enquesta.getRespostes()) {
            StringBuilder sb = new StringBuilder();
            sb.append(resposta.getContestador().getNom());

            List<RespostaAPregunta> respostesUsuari = resposta.getRespostes();
            List<Pregunta> preguntes = enquesta.getPreguntes();

            for (int i = 0; i < respostesUsuari.size(); i++) {
                sb.append(",");
                if (i < preguntes.size()) {
                    sb.append(formatRespostaCSV(respostesUsuari.get(i), preguntes.get(i)));
                } else {
                    sb.append("");
                }
            }
            lines.add(sb.toString());
        }

        java.nio.file.Path path = java.nio.file.Paths.get(rutaFitxer);
        java.nio.file.Files.write(path, lines);
    }

    /**
     * Exporta la resposta d'un contestador a una enquesta a CSV (CU23).
     *
     * @param codiEnquesta     Codi de l'enquesta
     * @param emailContestador Email del contestador
     * @param rutaFitxer       Ruta del fitxer CSV de sortida
     * @throws java.io.IOException      si hi ha error escrivint el fitxer
     * @throws IllegalArgumentException si l'enquesta o contestador no existeixen o
     *                                  no hi ha resposta
     */
    public void exportarRespostaContestadorCSV(int codiEnquesta, String emailContestador, String rutaFitxer)
            throws java.io.IOException {
        Enquesta enquesta = ctrlEnquesta.obtenirEnquesta(codiEnquesta);
        if (enquesta == null) {
            throw new IllegalArgumentException("L'enquesta amb codi " + codiEnquesta + " no existeix");
        }

        Contestador contestador = ctrlUsuari.obtenirContestador(emailContestador);
        if (contestador == null) {
            throw new IllegalArgumentException("El contestador amb email '" + emailContestador + "' no existeix");
        }

        RespostaAEnquesta respostaTrobada = null;
        for (RespostaAEnquesta r : enquesta.getRespostes()) {
            if (r.getContestador().getEmail().equals(emailContestador)) {
                respostaTrobada = r;
                break;
            }
        }

        if (respostaTrobada == null) {
            throw new IllegalArgumentException(
                    "L'usuari '" + emailContestador + "' no ha respost l'enquesta amb codi " + codiEnquesta);
        }

        List<String> lines = new ArrayList<>();

        // Capçalera: Enunciats de les preguntes
        StringBuilder header = new StringBuilder("Contestador");
        for (Pregunta pregunta : enquesta.getPreguntes()) {
            header.append(",\"").append(pregunta.getEnunciatPregunta()).append("\"");
        }
        lines.add(header.toString());

        // Dades de la resposta
        StringBuilder sb = new StringBuilder();
        sb.append(contestador.getNom());

        List<RespostaAPregunta> respostesUsuari = respostaTrobada.getRespostes();
        List<Pregunta> preguntes = enquesta.getPreguntes();

        for (int i = 0; i < respostesUsuari.size(); i++) {
            sb.append(",");
            if (i < preguntes.size()) {
                sb.append(formatRespostaCSV(respostesUsuari.get(i), preguntes.get(i)));
            } else {
                sb.append("");
            }
        }
        lines.add(sb.toString());

        java.nio.file.Path path = java.nio.file.Paths.get(rutaFitxer);
        java.nio.file.Files.write(path, lines);
    }

    /**
     * Exporta un clustering a un fitxer CSV (CU30).
     * 
     * Format del fitxer:
     * - Secció 1: Configuració (k, algorisme, distància, mètriques)
     * - Secció 2: Centroides de cada cluster
     * - Secció 3: Membres de cada cluster
     *
     * @param idClustering ID del clustering a exportar
     * @param rutaFitxer   Ruta del fitxer CSV de sortida
     * @throws java.io.IOException      si hi ha error escrivint el fitxer
     * @throws IllegalArgumentException si el clustering no existeix
     */
    public void exportarClusteringCSV(String idClustering, String rutaFitxer) throws java.io.IOException {
        Clustering clustering = ctrlClustering.getClustering(idClustering);
        if (clustering == null) {
            throw new IllegalArgumentException("El clustering amb ID '" + idClustering + "' no existeix");
        }

        List<String> lines = new ArrayList<>();
        Enquesta enquesta = clustering.getEnquesta();

        lines.add("ID," + idClustering);
        lines.add("Nombre de clusters (k)," + clustering.getK());
        lines.add("Tipus de distància," + clustering.getTipusDistancia().toString());
        lines.add("Nombre d'individus," + clustering.getNumIndividus());

        // Mètriques
        Double silhouette = clustering.getCoeficientSilhouette();
        if (silhouette != null) {
            lines.add("Coeficient de Silhouette," + String.format("%.4f", silhouette));
        } else {
            lines.add("Coeficient de Silhouette,No calculat");
        }

        lines.add(""); // Línia buida separadora

        // Capçalera amb els enunciats de les preguntes
        StringBuilder headerCentroides = new StringBuilder("Cluster ID");
        for (Pregunta pregunta : enquesta.getPreguntes()) {
            headerCentroides.append(",\"").append(pregunta.getEnunciatPregunta()).append("\"");
        }
        lines.add(headerCentroides.toString());

        // Dades dels centroides
        for (Cluster cluster : clustering.getClusters()) {
            StringBuilder sb = new StringBuilder();
            sb.append(cluster.getId());

            // Calcular el centroide heterogeni
            List<RespostaAPregunta> centroide = clustering.calcularCentroideHeterogeni(cluster);
            List<Pregunta> preguntes = enquesta.getPreguntes();

            for (int i = 0; i < centroide.size(); i++) {
                sb.append(",");
                if (i < preguntes.size()) {
                    sb.append(formatRespostaCSV(centroide.get(i), preguntes.get(i)));
                }
            }
            lines.add(sb.toString());
        }

        lines.add(""); // Línia buida separadora

        lines.add("Cluster ID,Mida,Índex Individu,Nom Contestador");

        List<RespostaAEnquesta> respostes = enquesta.getRespostes();
        for (Cluster cluster : clustering.getClusters()) {
            for (Integer indexIndividu : cluster.getIndexsIndividus()) {
                StringBuilder sb = new StringBuilder();
                sb.append(cluster.getId()).append(",");
                sb.append(cluster.getMida()).append(",");
                sb.append(indexIndividu).append(",");

                // Obtenir el nom del contestador
                if (indexIndividu < respostes.size()) {
                    String nomContestador = respostes.get(indexIndividu).getContestador().getNom();
                    sb.append("\"").append(nomContestador).append("\"");
                } else {
                    sb.append("Desconegut");
                }

                lines.add(sb.toString());
            }
        }

        // Escriure al fitxer
        java.nio.file.Path path = java.nio.file.Paths.get(rutaFitxer);
        java.nio.file.Files.write(path, lines);
    }

    /**
     * Importa respostes a una enquesta existent des d'un fitxer CSV (CU19).
     * NOMÉS PER ADMINISTRADORS: Permet importar múltiples respostes.
     * 
     * Suporta dos formats:
     * 1. Format amb capçalera CONTESTADOR
     * 2. Format sense capçalera (només respostes)
     *
     * @param codiEnquesta Codi de l'enquesta
     * @param pathFitxer   Ruta del fitxer CSV
     * @throws IOException              si hi ha error de lectura
     * @throws IllegalArgumentException si l'enquesta no existeix o el format és
     *                                  incorrecte
     */
    public void importarRespostesCSV(int codiEnquesta, String pathFitxer) throws IOException {
        Enquesta enquesta = ctrlEnquesta.obtenirEnquesta(codiEnquesta);
        if (enquesta == null) {
            throw new IllegalArgumentException("L'enquesta amb codi " + codiEnquesta + " no existeix");
        }

        try (BufferedReader br = new BufferedReader(new FileReader(pathFitxer))) {
            String primeraLinia = br.readLine();
            if (primeraLinia == null)
                throw new IllegalArgumentException("El fitxer està buit");

            String csvSplit = ",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)";

            // Si la primera línia comença per "CONTESTADOR", és capçalera i l'ignorem
            // (null).
            // Si no, és una línia de dades vàlida que hem de processar primer.
            String liniaInicial = primeraLinia.trim().startsWith("CONTESTADOR") ? null : primeraLinia;

            processarLecturaRespostes(enquesta, liniaInicial, br, csvSplit);
        }
    }

    /**
     * Importa la resposta d'un contestador des d'un fitxer CSV.
     * NOMÉS PER CONTESTADORS: Permet importar només UNA resposta (la pròpia).
     * 
     * Format del fitxer: Una sola línia amb les respostes separades per comes.
     * Exemple: 4, vermell, futbol, lectura;música, comentari
     * 
     * @param codiEnquesta     Codi de l'enquesta
     * @param emailContestador Email del contestador que importa la resposta
     * @param pathFitxer       Ruta del fitxer CSV
     * @throws IOException              si hi ha error de lectura
     * @throws IllegalArgumentException si l'enquesta no existeix, el contestador no
     *                                  existeix,
     *                                  ja ha respost, o el format és incorrecte
     */
    public void importarMevaRespostaCSV(int codiEnquesta, String emailContestador, String pathFitxer)
            throws IOException {
        Enquesta enquesta = ctrlEnquesta.obtenirEnquesta(codiEnquesta);
        if (enquesta == null) {
            throw new IllegalArgumentException("L'enquesta amb codi " + codiEnquesta + " no existeix");
        }

        Contestador contestador = ctrlUsuari.obtenirContestador(emailContestador);
        if (contestador == null) {
            throw new IllegalArgumentException("El contestador '" + emailContestador + "' no existeix");
        }

        // Verificar que no hagi respost prèviament
        for (RespostaAEnquesta resposta : enquesta.getRespostes()) {
            if (resposta.getContestador().getEmail().equals(emailContestador)) {
                throw new IllegalArgumentException(
                        "Ja has respost aquesta enquesta. No pots importar una altra resposta.");
            }
        }

        try (BufferedReader br = new BufferedReader(new FileReader(pathFitxer))) {
            String linia = br.readLine();
            if (linia == null || linia.trim().isEmpty()) {
                throw new IllegalArgumentException("El fitxer està buit");
            }

            // Saltar capçalera si existeix
            if (linia.trim().startsWith("CONTESTADOR")) {
                linia = br.readLine();
                if (linia == null || linia.trim().isEmpty()) {
                    throw new IllegalArgumentException("El fitxer no conté respostes");
                }
            }

            // Processar només la primera línia de respostes
            String csvSplit = ",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)";
            String[] parts = linia.split(csvSplit);

            // Processar les respostes (sense email, ja que és el contestador actual)
            List<Pregunta> preguntes = enquesta.getPreguntes();
            List<RespostaAPregunta> respostes = new ArrayList<>();

            for (int i = 0; i < preguntes.size(); i++) {
                if (i >= parts.length) {
                    throw new IllegalArgumentException(
                            "Falten respostes. S'esperaven " + preguntes.size() + " respostes.");
                }

                Pregunta p = preguntes.get(i);
                String valorRaw = netejarCsv(parts[i]);

                RespostaAPregunta r = null;
                try {
                    if (p instanceof PreguntaNumerica) {
                        PreguntaNumerica pn = (PreguntaNumerica) p;
                        int val = Integer.parseInt(valorRaw);
                        r = new RespostaNumerica(val, pn.getValorMax(), pn.getValorMin());
                    } else if (p instanceof PreguntaLliure) {
                        r = new RespostaLliure(valorRaw);
                    } else if (p instanceof PreguntaUnicaOrdenada) {
                        PreguntaUnicaOrdenada puo = (PreguntaUnicaOrdenada) p;
                        int idx = trobarIndexOpcio(valorRaw, puo.getOpcions());
                        r = new RespostaUnicaOrdenada(idx, puo.getNumOpcions());
                    } else if (p instanceof PreguntaUnicaNoOrdenada) {
                        PreguntaUnicaNoOrdenada puno = (PreguntaUnicaNoOrdenada) p;
                        int idx = trobarIndexOpcio(valorRaw, puno.getOpcions());
                        r = new RespostaUnicaNoOrdenada(idx);
                    } else if (p instanceof PreguntaConjuntsNoOrdenada) {
                        PreguntaConjuntsNoOrdenada pcno = (PreguntaConjuntsNoOrdenada) p;
                        List<Integer> indices = new ArrayList<>();
                        if (!valorRaw.isEmpty()) {
                            String[] opcionsSeleccionades = valorRaw.split("[;,]");
                            for (String opcio : opcionsSeleccionades) {
                                if (!opcio.trim().isEmpty()) {
                                    int idx = trobarIndexOpcio(opcio.trim(), pcno.getOpcions());
                                    indices.add(idx);
                                }
                            }
                        }
                        r = new RespostaConjuntsNoOrdenada(indices, pcno.getNumOpcions());
                    }
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException(
                            "Format numèric incorrecte a la pregunta " + (i + 1) + ": " + valorRaw);
                } catch (IllegalArgumentException e) {
                    throw new IllegalArgumentException(
                            "Error a la pregunta " + (i + 1) + ": " + e.getMessage());
                }
                respostes.add(r);
            }

            // Verificar que no hi ha més línies de respostes ABANS de guardar
            String seguentLinia = br.readLine();
            if (seguentLinia != null && !seguentLinia.trim().isEmpty()) {
                throw new IllegalArgumentException(
                        "El fitxer conté més d'una línia de respostes. " +
                                "Com a contestador, només pots importar la teva pròpia resposta (una sola línia).");
            }

            // Afegir la resposta a l'enquesta només si tot és correcte
            ctrlResposta.afegirRespostaAEnquesta(codiEnquesta, emailContestador, respostes);
        }
    }

    /**
     * Mètode unificat per processar la lectura de respostes des d'un
     * BufferedReader.
     * Gestiona tant si hi ha una primera línia de dades pendent com si s'ha de
     * llegir tot del stream.
     *
     * @param enquesta            Enquesta on afegir les respostes
     * @param primeraLiniaDeDades Primera línia ja llegida (null si era capçalera o
     *                            no existeix)
     * @param br                  BufferedReader per llegir la resta
     * @param csvSplit            Regex per separar camps
     */
    private void processarLecturaRespostes(Enquesta enquesta, String primeraLiniaDeDades, BufferedReader br,
            String csvSplit)
            throws IOException {
        // Generar un usuari "per defecte" per a aquest lot d'importació
        // Servirà per agrupar totes les respostes anònimes (sense email) d'aquest
        // fitxer
        long batchId = System.currentTimeMillis();
        String defaultEmail = "anonim_" + batchId + "@imported.com";

        // Assegurar que l'usuari per defecte existeix (es crearà si no existeix)
        try {
            if (ctrlUsuari.obtenirContestador(defaultEmail) == null) {
                ctrlUsuari.crearContestador(defaultEmail, "anonim", defaultEmail, "12345678");
            }
        } catch (Exception e) {
            // Si falla la creació, intentem un nom alternatiu o continuem (potser ja
            // existeix)
            System.err.println("Avís: No s'ha pogut crear l'usuari per defecte: " + e.getMessage());
        }

        // 1. Processar la primera línia si són dades vàlides
        if (primeraLiniaDeDades != null && !primeraLiniaDeDades.trim().isEmpty()) {
            String[] parts = primeraLiniaDeDades.split(csvSplit);
            parsejarIAfegirResposta(enquesta, parts, defaultEmail);
        }

        // 2. Processar la resta del fitxer
        String linia;
        while ((linia = br.readLine()) != null) {
            if (linia.trim().isEmpty())
                continue;

            String[] parts = linia.split(csvSplit);
            parsejarIAfegirResposta(enquesta, parts, defaultEmail);
        }
    }

    /**
     * Neteja un camp CSV eliminant cometes i escapant caràcters especials.
     */
    private String netejarCsv(String camp) {
        String net = camp.trim();
        if (net.startsWith("\"") && net.endsWith("\"")) {
            return net.substring(1, net.length() - 1).replace("\"\"", "\"");
        }
        return net;
    }

    /**
     * Parseja i afegeix una resposta des d'una línia CSV.
     */
    private void parsejarIAfegirResposta(Enquesta enquesta, String[] parts, String defaultEmail) {
        String primerCamp = netejarCsv(parts[0]);
        String idContestador;
        int offsetRespostes;

        // Detectar si el primer camp és un email o una resposta
        if (primerCamp.contains("@")) {
            // És un email
            idContestador = primerCamp;
            offsetRespostes = 1;
        } else {
            // No és un email, utilitzem l'email per defecte del lot
            idContestador = defaultEmail;
            offsetRespostes = 0; // Les respostes comencen des del primer camp
        }

        Contestador contestador = ctrlUsuari.obtenirContestador(idContestador);

        if (contestador == null) {
            try {
                // Si l'usuari específic (el de l'email de la línia) no existeix, el creem
                // Nota: L'usuari defaultEmail ja l'hem creat abans, així que aquí entrarem
                // només si és un email específic nou.
                contestador = ctrlUsuari.crearContestador(idContestador, idContestador, idContestador, "imported123");
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("Error creant contestador " + idContestador + ": " + e.getMessage());
            }
        }

        List<Pregunta> preguntes = enquesta.getPreguntes();

        List<RespostaAPregunta> respostes = new ArrayList<>();
        for (int i = 0; i < preguntes.size(); i++) {
            if (i + offsetRespostes >= parts.length) {
                throw new IllegalArgumentException("Falten respostes per a l'usuari " + idContestador);
            }

            Pregunta p = preguntes.get(i);
            String valorRaw = netejarCsv(parts[i + offsetRespostes]);

            RespostaAPregunta r = null;
            try {
                if (p instanceof PreguntaNumerica) {
                    PreguntaNumerica pn = (PreguntaNumerica) p;
                    int val = Integer.parseInt(valorRaw);
                    r = new RespostaNumerica(val, pn.getValorMax(), pn.getValorMin());
                } else if (p instanceof PreguntaLliure) {
                    r = new RespostaLliure(valorRaw);
                } else if (p instanceof PreguntaUnicaOrdenada) {
                    PreguntaUnicaOrdenada puo = (PreguntaUnicaOrdenada) p;
                    int idx = trobarIndexOpcio(valorRaw, puo.getOpcions());
                    r = new RespostaUnicaOrdenada(idx, puo.getNumOpcions());
                } else if (p instanceof PreguntaUnicaNoOrdenada) {
                    PreguntaUnicaNoOrdenada puno = (PreguntaUnicaNoOrdenada) p;
                    int idx = trobarIndexOpcio(valorRaw, puno.getOpcions());
                    r = new RespostaUnicaNoOrdenada(idx);
                } else if (p instanceof PreguntaConjuntsNoOrdenada) {
                    PreguntaConjuntsNoOrdenada pcno = (PreguntaConjuntsNoOrdenada) p;
                    List<Integer> indices = new ArrayList<>();
                    if (!valorRaw.isEmpty()) {
                        String[] opcionsSeleccionades = valorRaw.split("[;,]");
                        for (String opcio : opcionsSeleccionades) {
                            if (!opcio.trim().isEmpty()) {
                                int idx = trobarIndexOpcio(opcio.trim(), pcno.getOpcions());
                                indices.add(idx);
                            }
                        }
                    }
                    r = new RespostaConjuntsNoOrdenada(indices, pcno.getNumOpcions());
                }
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException(
                        "Format numèric incorrecte a la resposta de " + idContestador + ": " + valorRaw);
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException(
                        "Error a la resposta de " + idContestador + ", pregunta " + (i + 1) + ": " + e.getMessage());
            }
            respostes.add(r);
        }

        ctrlResposta.afegirRespostaAEnquesta(enquesta.getCodiEnquesta(), idContestador, respostes);
    }

    /**
     * Troba l'índex d'una opció dins d'una llista d'opcions.
     * Accepta:
     * - Números directes (1, 2, 3...)
     * - Text de l'opció ("verd", "blau", "vermell"...)
     * 
     * @param valor   El valor a buscar
     * @param opcions La llista d'opcions
     * @return L'índex de l'opció (1-indexed)
     */
    private int trobarIndexOpcio(String valor, List<String> opcions) {
        // Intentar parsejar com a número primer
        try {
            int idx = Integer.parseInt(valor);
            if (idx >= 1 && idx <= opcions.size()) {
                return idx;
            }
            throw new IllegalArgumentException(
                    "Índex fora de rang: " + idx + ". Opcions disponibles: 1-" + opcions.size());
        } catch (NumberFormatException e) {
            // No és un número, buscar com a text
        }

        // Buscar el text dins de les opcions (case-insensitive)
        for (int i = 0; i < opcions.size(); i++) {
            if (opcions.get(i).equalsIgnoreCase(valor)) {
                return i + 1; // Les opcions comencen en 1
            }
        }

        // Si no es troba, mostrar error amb les opcions disponibles
        throw new IllegalArgumentException(
                "Opció no vàlida: '" + valor + "'. Opcions disponibles: " + String.join(", ", opcions));
    }

    /**
     * Formata una resposta per al format CSV.
     */
    private String formatRespostaCSV(RespostaAPregunta resposta, Pregunta pregunta) {
        if (resposta instanceof RespostaNumerica) {
            RespostaNumerica rn = (RespostaNumerica) resposta;
            return String.valueOf(rn.getValor());
        } else if (resposta instanceof RespostaUnicaOrdenada) {
            RespostaUnicaOrdenada ruo = (RespostaUnicaOrdenada) resposta;
            if (pregunta instanceof PreguntaUnicaOrdenada) {
                List<String> opcions = ((PreguntaUnicaOrdenada) pregunta).getOpcions();
                int idx = ruo.getIndex();
                if (idx >= 1 && idx <= opcions.size()) {
                    return opcions.get(idx - 1);
                }
            }
            return String.valueOf(ruo.getIndex());
        } else if (resposta instanceof RespostaUnicaNoOrdenada) {
            RespostaUnicaNoOrdenada runo = (RespostaUnicaNoOrdenada) resposta;
            if (pregunta instanceof PreguntaUnicaNoOrdenada) {
                List<String> opcions = ((PreguntaUnicaNoOrdenada) pregunta).getOpcions();
                int idx = runo.getIndex();
                if (idx >= 1 && idx <= opcions.size()) {
                    return opcions.get(idx - 1);
                }
            }
            return String.valueOf(runo.getIndex());
        } else if (resposta instanceof RespostaConjuntsNoOrdenada) {
            RespostaConjuntsNoOrdenada rcno = (RespostaConjuntsNoOrdenada) resposta;
            List<Integer> indices = rcno.getIndices();
            List<String> opcions = null;
            if (pregunta instanceof PreguntaConjuntsNoOrdenada) {
                opcions = ((PreguntaConjuntsNoOrdenada) pregunta).getOpcions();
            }

            StringBuilder sb = new StringBuilder();
            sb.append("\"");
            for (int i = 0; i < indices.size(); i++) {
                if (i > 0)
                    sb.append(", ");
                int idx = indices.get(i);
                if (opcions != null && idx >= 1 && idx <= opcions.size()) {
                    sb.append(opcions.get(idx - 1));
                } else {
                    sb.append(idx);
                }
            }
            sb.append("\"");
            return sb.toString();
        } else if (resposta instanceof RespostaLliure) {
            RespostaLliure rl = (RespostaLliure) resposta;
            return rl.getText();
        }
        return "";
    }
}
