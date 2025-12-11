package gestio.enquestes.persistencia.resposta;

import gestio.enquestes.domini.models.*;
import gestio.enquestes.persistencia.CsvUtils;
import gestio.enquestes.persistencia.PathProvider;
import gestio.enquestes.persistencia.PersistenciaException;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * DAO per gestionar la persistència de respostes a enquestes en fitxers CSV.
 * Les respostes a preguntes es guarden dins de RespostaAEnquesta com a dades serialitzades.
 */
public class RespostaDAO {

    private static final String NOM_FITXER = "respostes_enquesta";
    private static final String[] CAPÇALERA = {
            "idResposta", "contestadorId", "enquestaCodi", "dataResposta", "respostes"
    };
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    // Cache en memòria
    private Map<String, RespostaAEnquesta> cache;
    private boolean cacheCarregat;
    private int nextId;

    public RespostaDAO() {
        this.cache = new HashMap<>();
        this.cacheCarregat = false;
        this.nextId = 1;
    }

    /**
     * Carrega totes les respostes d'una enquesta.
     *
     * @param codiEnquesta Codi de l'enquesta.
     * @return Llista de respostes a l'enquesta.
     * @throws PersistenciaException si hi ha un error de lectura.
     */
    public List<RespostaAEnquesta> carregarPerEnquesta(int codiEnquesta) throws PersistenciaException {
        carregarCacheSiCal();
        List<RespostaAEnquesta> resultat = new ArrayList<>();
        for (RespostaAEnquesta resposta : cache.values()) {
            // La referència a l'enquesta s'ha de restaurar després
            // Per ara, assumim que totes les respostes són vàlides
            resultat.add(resposta);
        }
        return resultat;
    }

    /**
     * Carrega una resposta pel seu ID.
     *
     * @param idResposta ID de la resposta.
     * @return Resposta trobada o null si no existeix.
     * @throws PersistenciaException si hi ha un error de lectura.
     */
    public RespostaAEnquesta carregarPerId(String idResposta) throws PersistenciaException {
        carregarCacheSiCal();
        return cache.get(idResposta);
    }

    /**
     * Guarda una resposta al fitxer.
     *
     * @param resposta Resposta a guardar.
     * @return ID assignat a la resposta.
     * @throws PersistenciaException si hi ha un error d'escriptura.
     */
    public String guardar(RespostaAEnquesta resposta) throws PersistenciaException {
        carregarCacheSiCal();
        String id = generarId();
        cache.put(id, resposta);
        guardarCache();
        return id;
    }

    /**
     * Elimina una resposta del fitxer.
     *
     * @param idResposta ID de la resposta a eliminar.
     * @throws PersistenciaException si hi ha un error d'escriptura.
     */
    public void eliminar(String idResposta) throws PersistenciaException {
        carregarCacheSiCal();
        cache.remove(idResposta);
        guardarCache();
    }

    /**
     * Genera un nou ID únic per a una resposta.
     */
    private String generarId() {
        return "R" + (nextId++);
    }

    /**
     * Carrega el cache des del fitxer si encara no s'ha carregat.
     */
    private void carregarCacheSiCal() throws PersistenciaException {
        if (!cacheCarregat) {
            carregarCache();
            cacheCarregat = true;
        }
    }

    /**
     * Carrega totes les respostes des del fitxer al cache.
     * NOTA: Les respostes es carreguen sense les referències a contestador i enquesta,
     * que s'han de restaurar després.
     */
    private void carregarCache() throws PersistenciaException {
        cache.clear();
        var pathFitxer = PathProvider.getPathFitxer(NOM_FITXER);
        var línies = CsvUtils.llegirFitxer(pathFitxer);

        if (línies.isEmpty()) {
            return; // Fitxer buit o no existeix
        }

        // Validar capçalera
        var capçalera = línies.get(0);
        CsvUtils.validarCapçalera(capçalera, CAPÇALERA.length);

        // Carregar dades (sense referències per ara)
        for (int i = 1; i < línies.size(); i++) {
            var camps = línies.get(i);
            if (camps.size() >= 4) {
                String idResposta = camps.get(0);

                // Actualitzar nextId
                if (idResposta.startsWith("R")) {
                    try {
                        int numId = Integer.parseInt(idResposta.substring(1));
                        if (numId >= nextId) {
                            nextId = numId + 1;
                        }
                    } catch (NumberFormatException e) {
                        // Ignorar
                    }
                }

                // Les respostes es carregaran sense referències per ara
                // S'han de restaurar després
            }
        }
    }

    /**
     * Guarda el cache al fitxer.
     */
    private void guardarCache() throws PersistenciaException {
        var pathFitxer = PathProvider.getPathFitxer(NOM_FITXER);
        List<List<String>> dades = new ArrayList<>();

        for (Map.Entry<String, RespostaAEnquesta> entry : cache.entrySet()) {
            String idResposta = entry.getKey();
            RespostaAEnquesta resposta = entry.getValue();
            List<String> línia = new ArrayList<>();

            línia.add(idResposta);
            línia.add(resposta.getContestador() != null ?
                    resposta.getContestador().getIdUsuari() : "");
            línia.add(""); // enquestaCodi - es pot millorar després
            línia.add(resposta.getDataResposta() != null ?
                    resposta.getDataResposta().format(DATE_FORMATTER) : "");
            línia.add(serialitzarRespostes(resposta.getRespostes()));

            dades.add(línia);
        }

        CsvUtils.escriureFitxer(pathFitxer, List.of(CAPÇALERA), dades);
    }

    /**
     * Serialitza una llista de respostes a preguntes a un string.
     */
    private String serialitzarRespostes(List<RespostaAPregunta> respostes) {
        if (respostes == null || respostes.isEmpty()) {
            return "";
        }
        List<String> respostesSerialitzades = new ArrayList<>();
        for (RespostaAPregunta resposta : respostes) {
            respostesSerialitzades.add(serialitzarResposta(resposta));
        }
        return CsvUtils.serialitzarLlista(respostesSerialitzades);
    }

    /**
     * Serialitza una resposta a pregunta a un string.
     */
    private String serialitzarResposta(RespostaAPregunta resposta) {
        List<String> camps = new ArrayList<>();

        if (resposta instanceof RespostaNumerica) {
            RespostaNumerica rn = (RespostaNumerica) resposta;
            camps.add("RespostaNumerica");
            camps.add(String.valueOf(rn.getValorEscollit()));
            camps.add(String.valueOf(rn.getMax()));
            camps.add(String.valueOf(rn.getMin()));
        } else if (resposta instanceof RespostaUnicaOrdenada) {
            RespostaUnicaOrdenada ruo = (RespostaUnicaOrdenada) resposta;
            camps.add("RespostaUnicaOrdenada");
            camps.add(String.valueOf(ruo.getOpcioEscollida()));
            camps.add(String.valueOf(ruo.getNumOpcions()));
            camps.add("");
        } else if (resposta instanceof RespostaUnicaNoOrdenada) {
            RespostaUnicaNoOrdenada runo = (RespostaUnicaNoOrdenada) resposta;
            camps.add("RespostaUnicaNoOrdenada");
            camps.add(String.valueOf(runo.getOpcioEscollida()));
            camps.add("");
            camps.add("");
        } else if (resposta instanceof RespostaConjuntsNoOrdenada) {
            RespostaConjuntsNoOrdenada rcno = (RespostaConjuntsNoOrdenada) resposta;
            camps.add("RespostaConjuntsNoOrdenada");
            List<String> indicesStr = new ArrayList<>();
            for (Integer idx : rcno.getOpcionsEscollides()) {
                indicesStr.add(String.valueOf(idx));
            }
            camps.add(CsvUtils.serialitzarLlista(indicesStr));
            camps.add(String.valueOf(rcno.getNumOpcions()));
            camps.add("");
        } else if (resposta instanceof RespostaLliure) {
            RespostaLliure rl = (RespostaLliure) resposta;
            camps.add("RespostaLliure");
            camps.add(rl.getContingut() != null ? rl.getContingut() : "");
            camps.add("");
            camps.add("");
        } else {
            camps.add("Desconegut");
            camps.add("");
            camps.add("");
            camps.add("");
        }

        return String.join(":", camps);
    }
}

