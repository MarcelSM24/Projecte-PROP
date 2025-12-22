package gestio.enquestes.domini.controladors;

import gestio.enquestes.domini.models.*;
import java.util.*;

/**
 * Controlador responsable de la gestió de respostes dins de la capa de domini.
 * S'encarrega de coordinar la creació, validació i recuperació de respostes,
 * assegurant la consistència entre els usuaris contestadors i les enquestes.
 *
 * @author Carles Ramon Fortuny
 */
public class CtrlResposta {

    /**
     * Referència al controlador d'enquestes per validar l'existència i l'estat de
     * les enquestes.
     */
    private CtrlEnquesta ctrlEnquesta;

    /**
     * Referència al controlador d'usuaris per gestionar els perfils dels
     * contestadors.
     */
    private CtrlUsuari ctrlUsuari;

    /**
     * Constructor que inicialitza el controlador de respostes amb les dependències
     * necessàries.
     *
     * @param ctrlEnquesta Instància del controlador d'enquestes.
     * @param ctrlUsuari   Instància del controlador d'usuaris.
     */
    public CtrlResposta(CtrlEnquesta ctrlEnquesta, CtrlUsuari ctrlUsuari) {
        this.ctrlEnquesta = ctrlEnquesta;
        this.ctrlUsuari = ctrlUsuari;
    }

    /**
     * Afegeix una resposta a una enquesta.
     *
     * @param codiEnquesta     Codi de l'enquesta
     * @param emailContestador Email del contestador
     * @param respostes        Llista de respostes a les preguntes
     * @return La resposta a l'enquesta creada
     * @throws IllegalArgumentException si l'enquesta o el contestador no existeixen
     */
    public RespostaAEnquesta afegirRespostaAEnquesta(int codiEnquesta, String emailContestador,
            List<RespostaAPregunta> respostes) {
        Enquesta enquesta = ctrlEnquesta.obtenirEnquesta(codiEnquesta);
        if (enquesta == null) {
            throw new IllegalArgumentException("L'enquesta amb codi " + codiEnquesta + " no existeix");
        }

        Contestador contestador = ctrlUsuari.obtenirContestador(emailContestador);
        if (contestador == null) {
            throw new IllegalArgumentException("El contestador amb email '" + emailContestador + "' no existeix");
        }

        RespostaAEnquesta resposta = new RespostaAEnquesta(contestador, enquesta, respostes);
        enquesta.afegirResposta(resposta);
        contestador.afegirResposta(resposta);
        contestador.incrementarEnquestesContestades();

        return resposta;
    }

    /**
     * Afegeix una resposta a una enquesta utilitzant dades estructurades.
     *
     * @param codiEnquesta     Codi de l'enquesta
     * @param emailContestador Email del contestador
     * @param dadesRespostes   Llista de mapes amb la informació de cada resposta.
     * @throws IllegalArgumentException si les dades són invàlides o els tipus no
     *                                  coincideixen.
     */
    public void afegirRespostaAEnquestaAmbDades(int codiEnquesta, String emailContestador,
            List<Map<String, Object>> dadesRespostes) {
        Enquesta enquesta = ctrlEnquesta.obtenirEnquesta(codiEnquesta);
        if (enquesta == null) {
            throw new IllegalArgumentException("L'enquesta amb codi " + codiEnquesta + " no existeix");
        }

        Contestador contestador = ctrlUsuari.obtenirContestador(emailContestador);
        if (contestador == null) {
            throw new IllegalArgumentException("El contestador amb email '" + emailContestador + "' no existeix");
        }

        List<RespostaAPregunta> respostes = new ArrayList<>();
        List<Pregunta> preguntes = enquesta.getPreguntes();

        if (dadesRespostes.size() != preguntes.size()) {
            throw new IllegalArgumentException("El nombre de respostes (" + dadesRespostes.size() +
                    ") no coincideix amb el nombre de preguntes (" + preguntes.size() + ")");
        }

        for (int i = 0; i < preguntes.size(); i++) {
            Map<String, Object> dadesResposta = dadesRespostes.get(i);
            String tipus = (String) dadesResposta.get("tipus");

            RespostaAPregunta resposta = null;

            if ("PreguntaNumerica".equals(tipus)) {
                int valor = (Integer) dadesResposta.get("valor");
                int valorMax = (Integer) dadesResposta.get("valorMax");
                int valorMin = (Integer) dadesResposta.get("valorMin");
                resposta = new RespostaNumerica(valor, valorMax, valorMin);

            } else if ("PreguntaUnicaOrdenada".equals(tipus)) {
                int index = (Integer) dadesResposta.get("index");
                int numOpcions = (Integer) dadesResposta.get("numOpcions");
                resposta = new RespostaUnicaOrdenada(index, numOpcions);

            } else if ("PreguntaUnicaNoOrdenada".equals(tipus)) {
                int index = (Integer) dadesResposta.get("index");
                resposta = new RespostaUnicaNoOrdenada(index);

            } else if ("PreguntaConjuntsNoOrdenada".equals(tipus)) {
                List<Integer> indices = new ArrayList<>();
                Object idxObj = dadesResposta.get("indices");
                if (idxObj instanceof List<?>) {
                    for (Object o : (List<?>) idxObj) {
                        if (o instanceof Number) {
                            indices.add(((Number) o).intValue());
                        }
                    }
                }
                int numOpcions = (Integer) dadesResposta.get("numOpcions");
                resposta = new RespostaConjuntsNoOrdenada(indices, numOpcions);

            } else if ("PreguntaLliure".equals(tipus)) {
                String text = (String) dadesResposta.get("text");
                resposta = new RespostaLliure(text);
            } else {
                throw new IllegalArgumentException("Tipus de pregunta desconegut: " + tipus);
            }

            respostes.add(resposta);
        }

        RespostaAEnquesta resposta = new RespostaAEnquesta(contestador, enquesta, respostes);
        enquesta.afegirResposta(resposta);
        contestador.afegirResposta(resposta);
        contestador.incrementarEnquestesContestades();
    }

    /**
     * Crea una resposta numèrica.
     *
     * @param valor Valor numèric
     * @param max   Valor màxim
     * @param min   Valor mínim
     * @return La resposta creada
     */
    public RespostaAPregunta crearRespostaNumerica(int valor, int max, int min) {
        return new RespostaNumerica(valor, max, min);
    }

    /**
     * Crea una resposta única ordenada.
     *
     * @param index      Índex de l'opció seleccionada
     * @param numOpcions Nombre d'opcions
     * @return La resposta creada
     */
    public RespostaAPregunta crearRespostaUnicaOrdenada(int index, int numOpcions) {
        return new RespostaUnicaOrdenada(index, numOpcions);
    }

    /**
     * Crea una resposta única no ordenada.
     *
     * @param index Índex de l'opció seleccionada
     * @return La resposta creada
     */
    public RespostaAPregunta crearRespostaUnicaNoOrdenada(int index) {
        return new RespostaUnicaNoOrdenada(index);
    }

    /**
     * Crea una resposta de conjunts no ordenada.
     *
     * @param indices    Llista d'índexs seleccionats
     * @param numOpcions Nombre d'opcions
     * @return La resposta creada
     */
    public RespostaAPregunta crearRespostaConjuntsNoOrdenada(List<Integer> indices, int numOpcions) {
        return new RespostaConjuntsNoOrdenada(indices, numOpcions);
    }

    /**
     * Crea una resposta de text lliure.
     *
     * @param text Text de la resposta
     * @return La resposta creada
     */
    public RespostaAPregunta crearRespostaLliure(String text) {
        return new RespostaLliure(text);
    }

    /**
     * Obté informació sobre les respostes d'una enquesta.
     *
     * @param codiEnquesta Codi de l'enquesta
     * @return Llista de mapes amb informació de cada resposta
     * @throws IllegalArgumentException si l'enquesta no existeix
     */
    public List<Map<String, Object>> obtenirInfoRespostes(int codiEnquesta) {
        Enquesta enquesta = ctrlEnquesta.obtenirEnquesta(codiEnquesta);
        if (enquesta == null) {
            throw new IllegalArgumentException("L'enquesta amb codi " + codiEnquesta + " no existeix");
        }

        List<Map<String, Object>> infoRespostes = new ArrayList<>();
        for (RespostaAEnquesta resposta : enquesta.getRespostes()) {
            Map<String, Object> info = new HashMap<>();
            info.put("nomContestador", resposta.getContestador().getNom());
            info.put("emailContestador", resposta.getContestador().getEmail());
            info.put("dataResposta", resposta.getDataResposta());
            infoRespostes.add(info);
        }
        return infoRespostes;
    }

    /**
     * Obté les respostes d'un usuari concret per a una enquesta (CU20).
     *
     * @param codiEnquesta     Codi de l'enquesta
     * @param emailContestador Email del contestador
     * @return Llista de mapes amb la informació de cada pregunta i la seva resposta
     * @throws IllegalArgumentException si l'enquesta o el contestador no
     *                                  existeixen,
     *                                  o si l'usuari no ha respost l'enquesta
     */
    public List<Map<String, Object>> obtenirRespostaUsuari(int codiEnquesta, String emailContestador) {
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

        List<Map<String, Object>> resultat = new ArrayList<>();
        List<Pregunta> preguntes = enquesta.getPreguntes();
        List<RespostaAPregunta> respostes = respostaTrobada.getRespostes();

        for (int i = 0; i < preguntes.size(); i++) {
            Map<String, Object> item = new HashMap<>();
            Pregunta p = preguntes.get(i);
            RespostaAPregunta r = respostes.get(i);

            item.put("enunciat", p.getEnunciatPregunta());
            item.put("tipus", p.getTipusPregunta());

            Object valor = r.getValorDeResposta();
            if (p instanceof PreguntaUnicaOrdenada && r instanceof RespostaUnicaOrdenada) {
                PreguntaUnicaOrdenada puo = (PreguntaUnicaOrdenada) p;
                RespostaUnicaOrdenada ruo = (RespostaUnicaOrdenada) r;
                int idx = ruo.getIndex();
                if (idx >= 1 && idx <= puo.getOpcions().size()) {
                    valor = puo.getOpcions().get(idx - 1);
                }
            } else if (p instanceof PreguntaUnicaNoOrdenada && r instanceof RespostaUnicaNoOrdenada) {
                PreguntaUnicaNoOrdenada puno = (PreguntaUnicaNoOrdenada) p;
                RespostaUnicaNoOrdenada runo = (RespostaUnicaNoOrdenada) r;
                int idx = runo.getIndex();
                if (idx >= 1 && idx <= puno.getOpcions().size()) {
                    valor = puno.getOpcions().get(idx - 1);
                }
            } else if (p instanceof PreguntaConjuntsNoOrdenada && r instanceof RespostaConjuntsNoOrdenada) {
                PreguntaConjuntsNoOrdenada pcno = (PreguntaConjuntsNoOrdenada) p;
                RespostaConjuntsNoOrdenada rcno = (RespostaConjuntsNoOrdenada) r;
                List<Integer> indices = rcno.getIndices();
                List<String> opcionsSeleccionades = new ArrayList<>();
                List<String> opcionsDisponibles = pcno.getOpcions();
                for (int idx : indices) {
                    if (idx >= 1 && idx <= opcionsDisponibles.size()) {
                        opcionsSeleccionades.add(opcionsDisponibles.get(idx - 1));
                    } else {
                        opcionsSeleccionades.add(String.valueOf(idx));
                    }
                }
                valor = String.join(", ", opcionsSeleccionades);
            }

            item.put("valor", valor);

            if (p instanceof PreguntaNumerica) {
                PreguntaNumerica pn = (PreguntaNumerica) p;
                item.put("min", pn.getValorMin());
                item.put("max", pn.getValorMax());
            } else if (p instanceof PreguntaUnicaOrdenada) {
                PreguntaUnicaOrdenada puo = (PreguntaUnicaOrdenada) p;
                item.put("opcions", new ArrayList<>(puo.getOpcions()));
            } else if (p instanceof PreguntaUnicaNoOrdenada) {
                PreguntaUnicaNoOrdenada puno = (PreguntaUnicaNoOrdenada) p;
                item.put("opcions", new ArrayList<>(puno.getOpcions()));
            } else if (p instanceof PreguntaConjuntsNoOrdenada) {
                PreguntaConjuntsNoOrdenada pcno = (PreguntaConjuntsNoOrdenada) p;
                item.put("opcions", new ArrayList<>(pcno.getOpcions()));
            }

            resultat.add(item);
        }

        return resultat;
    }

    /**
     * Importa respostes a una enquesta des d'una llista de dades en brut.
     * Gestiona la creació d'usuaris placeholder i evita duplicats.
     *
     * @param codiEnquesta Codi de l'enquesta
     * @param dades        Llista de parells (email, respostes)
     * @param errors       Array d'enters per comptar errors: [0] = format, [1] =
     *                     duplicat
     */
    public void importarRespostesRaw(int codiEnquesta, List<Map.Entry<String, List<RespostaAPregunta>>> dades,
            int[] errors) {
        Enquesta enquesta = ctrlEnquesta.obtenirEnquesta(codiEnquesta);
        if (enquesta == null)
            throw new IllegalArgumentException("Enquesta " + codiEnquesta + " no existeix");

        for (Map.Entry<String, List<RespostaAPregunta>> entry : dades) {
            String email = entry.getKey();
            List<RespostaAPregunta> resps = entry.getValue();

            Contestador cont = ctrlUsuari.obtenirContestador(email);
            if (cont == null) {
                try {
                    cont = ctrlUsuari.crearContestador("id_" + email.split("@")[0], email.split("@")[0], email,
                            "imported123");
                } catch (Exception e) {
                    System.err.println("Error creant usuari importat " + email + ": " + e.getMessage());
                    continue;
                }
            }

            boolean exists = false;
            for (RespostaAEnquesta r : enquesta.getRespostes()) {
                if (r.getContestador().getEmail().equals(email)) {
                    exists = true;
                    break;
                }
            }
            if (exists) {
                if (errors != null && errors.length > 1) {
                    errors[1]++;
                }

                continue;
            }

            if (resps.size() != enquesta.getPreguntes().size()) {
                if (errors != null && errors.length > 0) {
                    errors[0]++;
                }

                continue;
            }

            try {
                afegirRespostaAEnquesta(codiEnquesta, email, resps);
            } catch (Exception e) {

                if (errors != null && errors.length > 0) {
                    errors[0]++;
                }
            }
        }
    }
}
