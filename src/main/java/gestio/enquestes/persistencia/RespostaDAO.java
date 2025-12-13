package gestio.enquestes.persistencia;

import gestio.enquestes.domini.models.RespostaAEnquesta;
import gestio.enquestes.domini.models.Contestador;
import gestio.enquestes.domini.models.Categoria;
import gestio.enquestes.domini.models.Enquesta;
import gestio.enquestes.domini.models.PreguntaLliure;
import gestio.enquestes.domini.models.RespostaAPregunta;
import gestio.enquestes.domini.models.RespostaNumerica;
import gestio.enquestes.domini.models.RespostaLliure;
import gestio.enquestes.domini.models.RespostaUnicaOrdenada;
import gestio.enquestes.domini.models.RespostaUnicaNoOrdenada;
import gestio.enquestes.domini.models.RespostaConjuntsNoOrdenada;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO per gestionar la persistència de respostes a enquestes en fitxers CSV.
 * Les respostes a preguntes es guarden dins de RespostaAEnquesta com a dades
 * serialitzades.
 */
public class RespostaDAO extends AbstractDAO<RespostaAEnquesta, String> {

    private static final String NOM_FITXER = "respostes_enquesta";
    private static final String[] CAPÇALERA = {
            "idResposta", "contestadorId", "enquestaCodi", "dataResposta", "respostes"
    };
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private int nextId;

    public RespostaDAO() {
        super();
        this.nextId = 1;
    }

    @Override
    protected String getNomFitxer() {
        return NOM_FITXER;
    }

    @Override
    protected String[] getCapçalera() {
        return CAPÇALERA;
    }

    @Override
    protected String obtenirId(RespostaAEnquesta resposta) {
        return resposta.getId();
    }

    @Override
    protected RespostaAEnquesta parsejarLínia(List<String> camps) {
        if (camps.size() >= 4) {
            String idResposta = camps.get(0);
            String contestadorId = camps.get(1);
            String enquestaCodiStr = camps.size() > 2 ? camps.get(2) : "";
            // String dataRespostaStr = camps.size() > 3 ? camps.get(3) : "";
            // TODO: parsejar dataResposta si es necessita al futur
            String respostesStr = camps.size() > 4 ? camps.get(4) : "";

            // Actualitzar nextId
            actualitzarNextId(idResposta);

            // Crear resposta amb placeholders
            // contestadorId ara conté el email del contestador
            String contestadorEmail = contestadorId != null && !contestadorId.isEmpty()
                    ? contestadorId
                    : "desconegut@placeholder";
            Contestador placeholderContestador = new Contestador(
                    "placeholder",
                    "placeholder",
                    contestadorEmail,
                    "placeholder1");

            List<RespostaAPregunta> respostes = deserialitzarRespostes(respostesStr);

            // Parsejar codi enquesta
            int codiEnquesta = -1;
            try {
                if (enquestaCodiStr != null && !enquestaCodiStr.isEmpty()) {
                    codiEnquesta = Integer.parseInt(enquestaCodiStr);
                }
            } catch (NumberFormatException e) {
                // Ignorar
            }

            // Crear enquesta placeholder
            Categoria catPlaceholder = new Categoria("placeholder");
            Enquesta enquestaPlaceholder = new Enquesta(codiEnquesta, "placeholder", "", catPlaceholder, "sistema",
                    new java.util.Date());
            // Afegir preguntes placeholder
            for (int j = 0; j < respostes.size(); j++) {
                enquestaPlaceholder.afegirPregunta(new PreguntaLliure("placeholder", enquestaPlaceholder));
            }

            RespostaAEnquesta resposta = new RespostaAEnquesta(placeholderContestador, enquestaPlaceholder, respostes);
            resposta.setId(idResposta);

            return resposta;
        }
        return null;
    }

    @Override
    protected List<String> serialitzarEntitat(RespostaAEnquesta resposta) {
        List<String> línia = new ArrayList<>();
        línia.add(resposta.getId());
        línia.add(resposta.getContestador() != null ? resposta.getContestador().getEmail() : "");
        // Utilitzar el codi de l'enquesta associada
        línia.add(resposta.getEnquesta() != null ? String.valueOf(resposta.getEnquesta().getCodiEnquesta()) : "");
        línia.add(resposta.getDataResposta() != null ? resposta.getDataResposta().format(DATE_FORMATTER) : "");
        línia.add(serialitzarRespostes(resposta.getRespostes()));
        return línia;
    }

    private void actualitzarNextId(String idResposta) {
        if (idResposta != null && idResposta.startsWith("R")) {
            try {
                int numId = Integer.parseInt(idResposta.substring(1));
                if (numId >= nextId) {
                    nextId = numId + 1;
                }
            } catch (NumberFormatException e) {
                // Ignorar
            }
        }
    }

    /**
     * Carrega totes les respostes d'una enquesta.
     */
    public List<RespostaAEnquesta> carregarPerEnquesta(int codiEnquesta) throws PersistenciaException {
        carregarCacheSiCal();
        List<RespostaAEnquesta> resultat = new ArrayList<>();
        for (RespostaAEnquesta resposta : cache.values()) {
            if (resposta.getEnquesta() != null && resposta.getEnquesta().getCodiEnquesta() == codiEnquesta) {
                resultat.add(resposta);
            }
        }
        return resultat;
    }

    /**
     * Guarda una resposta a una enquesta.
     */
    public String guardar(RespostaAEnquesta resposta, int codiEnquesta) throws PersistenciaException {
        carregarCacheSiCal();

        // Verificar si ja existeix
        String emailContestador = resposta.getContestador() != null ? resposta.getContestador().getEmail() : null;
        String respostesSerialitzades = serialitzarRespostes(resposta.getRespostes());

        for (RespostaAEnquesta r : cache.values()) {
            if (r.getEnquesta().getCodiEnquesta() == codiEnquesta &&
                    r.getContestador() != null && r.getContestador().getEmail().equals(emailContestador) &&
                    serialitzarRespostes(r.getRespostes()).equals(respostesSerialitzades)) {
                return r.getId();
            }
        }

        // Generar ID i guardar
        String id = generarId();
        resposta.setId(id);

        // Si cal, assegurar que l'enquesta de la resposta té el codi correcte (tot i
        // que ja hauria de tenir-lo)
        // Nota: no modifiquem l'enquesta de la resposta, confiem que el domini ho ha
        // fet bé

        super.guardar(resposta);
        return id;
    }

    private String generarId() {
        return "R" + (nextId++);
    }

    // Mètodes de serialització (es mantenen igual)

    public String serialitzarRespostes(List<RespostaAPregunta> respostes) {
        if (respostes == null || respostes.isEmpty()) {
            return "";
        }
        List<String> respostesSerialitzades = new ArrayList<>();
        for (RespostaAPregunta resposta : respostes) {
            respostesSerialitzades.add(serialitzarResposta(resposta));
        }
        return CsvUtils.serialitzarLlista(respostesSerialitzades);
    }

    public String serialitzarResposta(RespostaAPregunta resposta) {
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
        } else if (resposta instanceof RespostaUnicaNoOrdenada) {
            RespostaUnicaNoOrdenada runo = (RespostaUnicaNoOrdenada) resposta;
            camps.add("RespostaUnicaNoOrdenada");
            camps.add(String.valueOf(runo.getOpcioEscollida()));
        } else if (resposta instanceof RespostaConjuntsNoOrdenada) {
            RespostaConjuntsNoOrdenada rcno = (RespostaConjuntsNoOrdenada) resposta;
            camps.add("RespostaConjuntsNoOrdenada");
            List<String> indicesStr = new ArrayList<>();
            for (Integer idx : rcno.getOpcionsEscollides()) {
                indicesStr.add(String.valueOf(idx));
            }
            camps.add(CsvUtils.serialitzarLlista(indicesStr));
            camps.add(String.valueOf(rcno.getNumOpcions()));
        } else if (resposta instanceof RespostaLliure) {
            RespostaLliure rl = (RespostaLliure) resposta;
            camps.add("RespostaLliure");
            camps.add(rl.getContingut() != null ? rl.getContingut() : "");
        }

        return String.join(":", camps);
    }

    public List<RespostaAPregunta> deserialitzarRespostes(String respostesStr) {
        List<RespostaAPregunta> respostes = new ArrayList<>();
        if (respostesStr == null || respostesStr.isEmpty()) {
            return respostes;
        }
        List<String> parts = CsvUtils.deserialitzarLlista(respostesStr);
        for (String part : parts) {
            RespostaAPregunta r = deserialitzarResposta(part);
            if (r != null) {
                respostes.add(r);
            }
        }
        return respostes;
    }

    public RespostaAPregunta deserialitzarResposta(String respostaStr) {
        if (respostaStr == null || respostaStr.isEmpty()) {
            return null;
        }
        String[] camps = respostaStr.split(":", -1);
        String tipus = camps[0];
        try {
            switch (tipus) {
                case "RespostaNumerica": {
                    if (camps.length >= 4) {
                        int valor = Integer.parseInt(camps[1]);
                        int max = Integer.parseInt(camps[2]);
                        int min = Integer.parseInt(camps[3]);
                        return new RespostaNumerica(valor, max, min);
                    }
                    break;
                }
                case "RespostaUnicaOrdenada": {
                    if (camps.length >= 3) {
                        int index = Integer.parseInt(camps[1]);
                        int numOpcions = Integer.parseInt(camps[2]);
                        return new RespostaUnicaOrdenada(index, numOpcions);
                    }
                    break;
                }
                case "RespostaUnicaNoOrdenada": {
                    if (camps.length >= 2) {
                        int index = Integer.parseInt(camps[1]);
                        return new RespostaUnicaNoOrdenada(index);
                    }
                    break;
                }
                case "RespostaConjuntsNoOrdenada": {
                    if (camps.length >= 3) {
                        List<String> idxStrings = CsvUtils.deserialitzarLlista(camps[1]);
                        List<Integer> idxs = new ArrayList<>();
                        for (String s : idxStrings) {
                            if (!s.isBlank())
                                idxs.add(Integer.parseInt(s));
                        }
                        int numOpcions = Integer.parseInt(camps[2]);
                        return new RespostaConjuntsNoOrdenada(idxs, numOpcions);
                    }
                    break;
                }
                case "RespostaLliure": {
                    String text = camps.length > 1 ? camps[1] : "";
                    return new RespostaLliure(text);
                }
                default:
                    return null;
            }
        } catch (Exception e) {
            return null;
        }
        return null;
    }
}
