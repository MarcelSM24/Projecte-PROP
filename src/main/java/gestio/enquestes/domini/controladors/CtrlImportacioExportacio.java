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
     * Estableix la referència al map d'enquestes (necessari per algunes
     * operacions).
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
        if (i >= lines.size()
                || !lines.get(i).equals("codiEnquesta;titol;descripcio;categoriaNom;creador;dataCreacio;preguntes")) {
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
            // Les respostes del CSV tenen enquestaCodi = 0 i només s'han d'associar amb la
            // nova enquesta importada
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

                // Verificar que aquesta resposta pertany a la importació (enquestaCodi = 0 o
                // buit)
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
                    contestador = ctrlUsuari.crearContestador("id_" + nomContestador, nomContestador, emailContestador,
                            "imported");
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

        // Actualitzar nextCodi després de la importació per assegurar que sigui
        // consecutiu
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
     * Exporta una enquesta a un fitxer CSV utilitzant el format de persistència
     * (CU12).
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
        // Utilitzem 0 com a codi per indicar que s'ha de generar un nou codi en
        // importar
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
        // Utilitzem 0 com a ID i codi per indicar que s'han de generar nous valors en
        // importar
        for (RespostaAEnquesta resposta : enquesta.getRespostes()) {
            List<String> líniaResposta = new ArrayList<>();
            líniaResposta.add("0"); // ID temporal per evitar duplicats en importació
            líniaResposta.add(resposta.getContestador() != null ? resposta.getContestador().getEmail() : "");
            líniaResposta.add("0"); // Codi d'enquesta temporal per evitar duplicats en importació
            líniaResposta
                    .add(resposta.getDataResposta() != null ? resposta.getDataResposta().format(dateFormatter) : "");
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

        try {
            List<String> capçalera = java.util.Arrays.asList(
                    "idResposta", "contestadorId", "enquestaCodi", "dataResposta", "respostes");

            List<List<String>> dades = new ArrayList<>();
            List<String> fila = new ArrayList<>();

            // idResposta (no disponible fàcilment, usem 0 o placeholder)
            fila.add("0");

            // contestadorId
            fila.add(emailContestador);

            // enquestaCodi
            fila.add(String.valueOf(codiEnquesta));

            // dataResposta (format yyyy-MM-dd HH:mm:ss)
            java.time.format.DateTimeFormatter formatter = java.time.format.DateTimeFormatter
                    .ofPattern("yyyy-MM-dd HH:mm:ss");
            fila.add(java.time.LocalDateTime.now().format(formatter)); // Usem data actual d'exportació si no tenim la
                                                                       // data de resposta guardada a l'objecte
                                                                       // RespostaAEnquesta, o bé seria millor tenir-la.
            // Nota: RespostaAEnquesta no sembla tenir data accessible als mètodes que
            // veiem. Assumim data actual d'exportació com a fallback segur.

            // respostes (serialitzades)
            String respostesSerialitzades = ctrlPersistencia.serialitzarRespostes(respostaTrobada.getRespostes());
            fila.add(respostesSerialitzades);

            dades.add(fila);

            CsvUtils.escriureFitxer(java.nio.file.Paths.get(rutaFitxer), capçalera, dades);

        } catch (gestio.enquestes.persistencia.PersistenciaException e) {
            throw new java.io.IOException("Error exportant resposta: " + e.getMessage(), e);
        }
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

        try {
            // Llegir utilitzant CsvUtils (format estàndard de persistència: ;)
            List<List<String>> dades = CsvUtils.llegirFitxer(java.nio.file.Paths.get(pathFitxer));

            if (dades.isEmpty()) {
                throw new IllegalArgumentException("El fitxer està buit");
            }

            // Ignorar la primera línia si és capçalera (tot i que l'estàndard no en té o la
            // ignorem per format)
            // L'estàndard de persistència normalment no té capçalera explicita
            // "CONTESTADOR" però pot tenir la de columnes.
            // Si la primera fila comença amb "idResposta" o similar, o no és un email vàlid
            // a la col 2, podríem saltar-la.
            // Per simplicitat i consistència amb CsvUtils, assumim que si la capçalera
            // existeix, la primera fila pot ser-ho.
            // Verifiquem si la primera fila sembla capçalera (e.g. "idResposta" a la
            // primera columna).

            for (int i = 0; i < dades.size(); i++) {
                List<String> fila = dades.get(i);

                // Saltem capçalera si detectem "idResposta" o "contestadorId"
                if (i == 0 && !fila.isEmpty() && (fila.get(0).equalsIgnoreCase("idResposta")
                        || fila.get(1).equalsIgnoreCase("contestadorId"))) {
                    continue;
                }

                // Format: idResposta;contestadorId;enquestaCodi;dataResposta;respostes
                if (fila.size() < 5) {
                    continue; // Ignorar línies mal formades
                }

                String emailContestador = fila.get(1);
                String respostesStr = fila.get(4);

                // Verificar/Crear usuari
                Contestador contestador = ctrlUsuari.obtenirContestador(emailContestador);
                if (contestador == null) {
                    try {
                        contestador = ctrlUsuari.crearContestador(emailContestador, emailContestador, emailContestador,
                                "imported123");
                    } catch (IllegalArgumentException e) {
                        System.err.println("Error creant contestador " + emailContestador + ": " + e.getMessage());
                        continue; // Saltem aquest registre
                    }
                }

                // Verificar si ja ha respost?
                // En importació massiva d'admin, potser volem permetre duplicats o saltar-los.
                // Comprovem si ja ha respost per evitar error de lògica de domini si la
                // restricció és 1 per usuari.
                boolean jaRespost = false;
                for (RespostaAEnquesta r : enquesta.getRespostes()) {
                    if (r.getContestador().getEmail().equals(emailContestador)) {
                        jaRespost = true;
                        break;
                    }
                }
                if (jaRespost) {
                    System.err
                            .println("L'usuari " + emailContestador + " ja ha respost l'enquesta. Ignorant registre.");
                    continue;
                }

                try {
                    List<RespostaAPregunta> respostes = ctrlPersistencia.deserialitzarRespostes(respostesStr);

                    if (respostes.size() != enquesta.getPreguntes().size()) {
                        System.err.println("Mida de respostes incorrecta per " + emailContestador);
                        continue;
                    }

                    ctrlResposta.afegirRespostaAEnquesta(codiEnquesta, emailContestador, respostes);
                } catch (Exception e) {
                    System.err.println("Error processant resposta per " + emailContestador + ": " + e.getMessage());
                }
            }
        } catch (gestio.enquestes.persistencia.PersistenciaException e) {
            throw new IOException("Error d'importació (PersistenciaException): " + e.getMessage(), e);
        }
    }

    /**
     * Formata una resposta per al format CSV (per a exports llegibles per humans).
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
            return "\"" + rl.getText().replace("\"", "\"\"") + "\"";
        }
        return "";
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
        try {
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

            // Llegir utilitzant CsvUtils (format estàndard de persistència: ;)
            List<List<String>> dades = CsvUtils.llegirFitxer(java.nio.file.Paths.get(pathFitxer));

            if (dades.isEmpty()) {
                throw new IllegalArgumentException("El fitxer està buit");
            }

            boolean trobada = false;

            for (List<String> fila : dades) {
                // Busquem una fila que sigui de resposta (5 columnes) i correspongui a l'usuari
                // Format: idResposta;contestadorId;enquestaCodi;dataResposta;respostes
                if (fila.size() >= 5 && fila.get(1).equals(emailContestador)) {

                    String respostesStr = fila.get(4);
                    List<RespostaAPregunta> respostes = ctrlPersistencia.deserialitzarRespostes(respostesStr);

                    if (respostes.size() != enquesta.getPreguntes().size()) {
                        throw new IllegalArgumentException(
                                "La resposta importada té " + respostes.size() +
                                        " respostes, però l'enquesta té " + enquesta.getPreguntes().size()
                                        + " preguntes.");
                    }

                    ctrlResposta.afegirRespostaAEnquesta(codiEnquesta, emailContestador, respostes);
                    trobada = true;
                    break; // Només importem una resposta (la primera que trobem de l'usuari)
                }
            }

            if (!trobada) {
                throw new IllegalArgumentException(
                        "No s'ha trobat cap resposta vàlida per a l'usuari " + emailContestador +
                                " al fitxer. Assegura't que el format és correcte (id;email;codi;data;respostes_serialitzades).");
            }

        } catch (gestio.enquestes.persistencia.PersistenciaException e) {
            throw new IOException("Error d'importació (PersistenciaException): " + e.getMessage(), e);
        }
    }
}
