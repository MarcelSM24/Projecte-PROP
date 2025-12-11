package gestio.enquestes.persistencia.enquesta;

import gestio.enquestes.domini.models.*;
import gestio.enquestes.persistencia.CsvUtils;
import gestio.enquestes.persistencia.PathProvider;
import gestio.enquestes.persistencia.PersistenciaException;

import java.util.*;

/**
 * DAO per gestionar la persistència d'enquestes en fitxers CSV.
 * Les preguntes es guarden dins de l'enquesta com a dades serialitzades.
 */
public class EnquestaDAO {

    private static final String NOM_FITXER = "enquestes";
    private static final String[] CAPÇALERA = {
            "codiEnquesta", "titol", "descripcio", "categoriaNom",
            "creador", "estat", "dataCreacio", "dataModificacio",
            "preguntes"
    };

    // Cache en memòria
    private Map<Integer, Enquesta> cache;
    private boolean cacheCarregat;

    public EnquestaDAO() {
        this.cache = new HashMap<>();
        this.cacheCarregat = false;
    }

    /**
     * Carrega totes les enquestes des del fitxer.
     *
     * @return Llista de totes les enquestes.
     * @throws PersistenciaException si hi ha un error de lectura.
     */
    public List<Enquesta> carregarTotes() throws PersistenciaException {
        carregarCacheSiCal();
        return new ArrayList<>(cache.values());
    }

    /**
     * Carrega una enquesta pel seu codi.
     *
     * @param codiEnquesta Codi de l'enquesta.
     * @return Enquesta trobada o null si no existeix.
     * @throws PersistenciaException si hi ha un error de lectura.
     */
    public Enquesta carregarPerCodi(int codiEnquesta) throws PersistenciaException {
        carregarCacheSiCal();
        return cache.get(codiEnquesta);
    }

    /**
     * Guarda una enquesta al fitxer.
     *
     * @param enquesta Enquesta a guardar.
     * @throws PersistenciaException si hi ha un error d'escriptura.
     */
    public void guardar(Enquesta enquesta) throws PersistenciaException {
        carregarCacheSiCal();
        cache.put(enquesta.getCodiEnquesta(), enquesta);
        guardarCache();
    }

    /**
     * Elimina una enquesta del fitxer.
     *
     * @param codiEnquesta Codi de l'enquesta a eliminar.
     * @throws PersistenciaException si hi ha un error d'escriptura.
     */
    public void eliminar(int codiEnquesta) throws PersistenciaException {
        carregarCacheSiCal();
        cache.remove(codiEnquesta);
        guardarCache();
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
     * Carrega totes les enquestes des del fitxer al cache.
     * NOTA: Les preguntes es carreguen però sense la referència a l'enquesta,
     * que s'ha de restaurar després.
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

        // Carregar dades
        for (int i = 1; i < línies.size(); i++) {
            var camps = línies.get(i);
            if (camps.size() >= 5) {
                try {
                    int codiEnquesta = Integer.parseInt(camps.get(0));
                    String titol = camps.get(1);
                    String descripcio = camps.size() > 2 ? camps.get(2) : "";
                    String categoriaNom = camps.size() > 3 ? camps.get(3) : "";
                    String creador = camps.size() > 4 ? camps.get(4) : "";
                    String estatStr = camps.size() > 5 ? camps.get(5) : "ACTIVA";
                    String preguntesStr = camps.size() > 8 ? camps.get(8) : "";

                    // Crear categoria (temporal, s'ha de restaurar després)
                    Categoria categoria = new Categoria(categoriaNom != null ? categoriaNom : "");
                    TipusEstat.valueOf(estatStr); // Validar estat

                    // Crear enquesta
                    Enquesta enquesta = new Enquesta(titol, descripcio, categoria, creador);
                    // Restaurar codi i estat (necessitem accés als camps privats o mètodes setter)
                    // Per ara, assumim que el codi es manté igual

                    // Carregar preguntes
                    if (preguntesStr != null && !preguntesStr.isEmpty()) {
                        List<Pregunta> preguntes = deserialitzarPreguntes(preguntesStr, enquesta);
                        for (Pregunta pregunta : preguntes) {
                            enquesta.afegirPregunta(pregunta);
                        }
                    }

                    cache.put(codiEnquesta, enquesta);
                } catch (Exception e) {
                    throw new PersistenciaException("Error en carregar enquesta: " + e.getMessage(), e);
                }
            }
        }
    }

    /**
     * Guarda el cache al fitxer.
     */
    private void guardarCache() throws PersistenciaException {
        var pathFitxer = PathProvider.getPathFitxer(NOM_FITXER);
        List<List<String>> dades = new ArrayList<>();

        for (Enquesta enquesta : cache.values()) {
            List<String> línia = new ArrayList<>();
            línia.add(String.valueOf(enquesta.getCodiEnquesta()));
            línia.add(enquesta.getTitol() != null ? enquesta.getTitol() : "");
            línia.add(enquesta.getDescripcio() != null ? enquesta.getDescripcio() : "");
            línia.add(enquesta.getCategoria() != null ? enquesta.getCategoria().getNom() : "");
            línia.add(enquesta.getCreador() != null ? enquesta.getCreador() : "");
            línia.add(enquesta.getEstat() != null ? enquesta.getEstat().name() : "ACTIVA");
            // Dates - per ara les guardem com a timestamps o strings
            línia.add(""); // dataCreacio - es pot millorar després
            línia.add(""); // dataModificacio - es pot millorar després
            línia.add(serialitzarPreguntes(enquesta.getPreguntes()));
            dades.add(línia);
        }

        CsvUtils.escriureFitxer(pathFitxer, List.of(CAPÇALERA), dades);
    }

    /**
     * Serialitza una llista de preguntes a un string.
     */
    private String serialitzarPreguntes(List<Pregunta> preguntes) {
        if (preguntes == null || preguntes.isEmpty()) {
            return "";
        }
        List<String> preguntesSerialitzades = new ArrayList<>();
        for (Pregunta pregunta : preguntes) {
            preguntesSerialitzades.add(serialitzarPregunta(pregunta));
        }
        return CsvUtils.serialitzarLlista(preguntesSerialitzades);
    }

    /**
     * Serialitza una pregunta a un string.
     */
    private String serialitzarPregunta(Pregunta pregunta) {
        List<String> camps = new ArrayList<>();
        camps.add(pregunta.getTipusPregunta());
        camps.add(pregunta.getEnunciatPregunta());

        if (pregunta instanceof PreguntaNumerica) {
            PreguntaNumerica pn = (PreguntaNumerica) pregunta;
            camps.add(String.valueOf(pn.getValorMin()));
            camps.add(String.valueOf(pn.getValorMax()));
            camps.add("");
        } else if (pregunta instanceof PreguntaUnicaOrdenada) {
            PreguntaUnicaOrdenada puo = (PreguntaUnicaOrdenada) pregunta;
            camps.add("");
            camps.add("");
            camps.add(CsvUtils.serialitzarLlista(puo.getOpcions()));
        } else if (pregunta instanceof PreguntaUnicaNoOrdenada) {
            PreguntaUnicaNoOrdenada puno = (PreguntaUnicaNoOrdenada) pregunta;
            camps.add("");
            camps.add("");
            camps.add(CsvUtils.serialitzarLlista(puno.getOpcions()));
        } else if (pregunta instanceof PreguntaConjuntsNoOrdenada) {
            PreguntaConjuntsNoOrdenada pcno = (PreguntaConjuntsNoOrdenada) pregunta;
            camps.add("");
            camps.add("");
            camps.add(CsvUtils.serialitzarLlista(pcno.getOpcions()));
        } else if (pregunta instanceof PreguntaLliure) {
            camps.add("");
            camps.add("");
            camps.add("");
        } else {
            camps.add("");
            camps.add("");
            camps.add("");
        }

        return String.join(":", camps);
    }

    /**
     * Deserialitza una llista de preguntes des d'un string.
     */
    private List<Pregunta> deserialitzarPreguntes(String preguntesStr, Enquesta enquesta) {
        List<Pregunta> preguntes = new ArrayList<>();
        if (preguntesStr == null || preguntesStr.isEmpty()) {
            return preguntes;
        }

        List<String> preguntesSerialitzades = CsvUtils.deserialitzarLlista(preguntesStr);
        for (String preguntaStr : preguntesSerialitzades) {
            Pregunta pregunta = deserialitzarPregunta(preguntaStr, enquesta);
            if (pregunta != null) {
                preguntes.add(pregunta);
            }
        }
        return preguntes;
    }

    /**
     * Deserialitza una pregunta des d'un string.
     */
    private Pregunta deserialitzarPregunta(String preguntaStr, Enquesta enquesta) {
        if (preguntaStr == null || preguntaStr.isEmpty()) {
            return null;
        }

        String[] parts = preguntaStr.split(":", 5);
        if (parts.length < 2) {
            return null;
        }

        String tipus = parts[0];
        String enunciat = parts[1];

        try {
            switch (tipus) {
                case "PreguntaNumerica":
                    if (parts.length >= 4) {
                        int valorMin = Integer.parseInt(parts[2]);
                        int valorMax = Integer.parseInt(parts[3]);
                        return new PreguntaNumerica(enunciat, enquesta, valorMin, valorMax);
                    }
                    break;
                case "PreguntaUnicaOrdenada":
                    if (parts.length >= 4) {
                        List<String> opcions = CsvUtils.deserialitzarLlista(parts[3]);
                        return new PreguntaUnicaOrdenada(enunciat, enquesta, opcions);
                    }
                    break;
                case "PreguntaUnicaNoOrdenada":
                    if (parts.length >= 4) {
                        List<String> opcions = CsvUtils.deserialitzarLlista(parts[3]);
                        return new PreguntaUnicaNoOrdenada(enunciat, enquesta, opcions);
                    }
                    break;
                case "PreguntaConjuntsNoOrdenada":
                    if (parts.length >= 4) {
                        List<String> opcions = CsvUtils.deserialitzarLlista(parts[3]);
                        return new PreguntaConjuntsNoOrdenada(enunciat, enquesta, opcions);
                    }
                    break;
                case "PreguntaLliure":
                    return new PreguntaLliure(enunciat, enquesta);
            }
        } catch (Exception e) {
            // Ignorar errors de parseig
        }
        return null;
    }
}

