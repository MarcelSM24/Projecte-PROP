package gestio.enquestes.domini.controladors;

import gestio.enquestes.domini.models.*;
import java.util.*;

/**
 * Controlador responsable de la gestió d'enquestes i preguntes.
 * 
 * @author Pol Ormad
 */
public class CtrlEnquesta {

    private Map<Integer, Enquesta> enquestes;
    private CtrlUsuari ctrlUsuari;
    private CtrlCategoria ctrlCategoria;

    /**
     * Constructor que inicialitza el controlador d'enquestes.
     */
    public CtrlEnquesta(CtrlUsuari ctrlUsuari, CtrlCategoria ctrlCategoria) {
        this.enquestes = new HashMap<>();
        this.ctrlUsuari = ctrlUsuari;
        this.ctrlCategoria = ctrlCategoria;
    }

    /**
     * Estableix el map d'enquestes (utilitzat per CtrlDomini per inicialitzar).
     */
    public void setEnquestes(Map<Integer, Enquesta> enquestes) {
        this.enquestes = enquestes;
    }

    /**
     * Obté el map d'enquestes.
     */
    public Map<Integer, Enquesta> getEnquestes() {
        return enquestes;
    }

    /**
     * Crea una nova enquesta.
     *
     * @param titol        Títol de l'enquesta
     * @param descripcio   Descripció de l'enquesta
     * @param nomCategoria Nom de la categoria
     * @param creador      Email del creador (ha de ser un administrador existent)
     * @return El codi de l'enquesta creada
     * @throws IllegalArgumentException si la categoria no existeix o el creador no
     *                                  és un administrador
     */
    public int crearEnquesta(String titol, String descripcio, String nomCategoria, String creador) {
        Categoria categoria = ctrlCategoria.obtenirCategoria(nomCategoria);
        if (categoria == null) {
            throw new IllegalArgumentException("La categoria '" + nomCategoria + "' no existeix");
        }

        Administrador admin = ctrlUsuari.obtenirAdministrador(creador);
        if (admin == null) {
            throw new IllegalArgumentException("El creador '" + creador + "' no és un administrador vàlid");
        }

        Enquesta enquesta = new Enquesta(titol, descripcio, categoria, creador);
        enquestes.put(enquesta.getCodiEnquesta(), enquesta);

        // Actualitzar estadístiques de l'administrador
        admin.afegirEnquesta(enquesta);
        admin.incrementarEnquestesCreades();
        admin.incrementarEnquestesActives();

        return enquesta.getCodiEnquesta();
    }

    /**
     * Obté una enquesta pel seu codi.
     *
     * @param codiEnquesta Codi de l'enquesta
     * @return L'enquesta o null si no existeix
     */
    public Enquesta obtenirEnquesta(int codiEnquesta) {
        return enquestes.get(codiEnquesta);
    }

    /**
     * Obté totes les enquestes.
     *
     * @return Llista immutable de totes les enquestes
     */
    public List<Enquesta> obtenirTotesEnquestes() {
        return Collections.unmodifiableList(new ArrayList<>(enquestes.values()));
    }

    /**
     * Obté les enquestes que un contestador encara no ha respost.
     *
     * @param emailContestador Email del contestador
     * @return Llista d'enquestes no contestades
     * @throws IllegalArgumentException si el contestador no existeix
     */
    public List<Enquesta> obtenirEnquestesNoContestades(String emailContestador) {
        Contestador contestador = ctrlUsuari.obtenirContestador(emailContestador);
        if (contestador == null) {
            throw new IllegalArgumentException("El contestador amb email '" + emailContestador + "' no existeix");
        }

        List<Enquesta> enquestesNoContestades = new ArrayList<>();

        // Iterem sobre totes les enquestes per comprovar si el contestador hi ha
        // participat
        for (Enquesta enquesta : enquestes.values()) {
            boolean jaContestada = false;
            for (RespostaAEnquesta resposta : enquesta.getRespostes()) {
                if (resposta.getContestador().getEmail().equals(emailContestador)) {
                    jaContestada = true;
                    break;
                }
            }

            if (!jaContestada) {
                enquestesNoContestades.add(enquesta);
            }
        }
        return enquestesNoContestades;
    }

    /**
     * Obté les enquestes que un contestador ja ha respost.
     *
     * @param emailContestador Email del contestador
     * @return Llista d'enquestes contestades
     * @throws IllegalArgumentException si el contestador no existeix
     */
    public List<Enquesta> obtenirEnquestesContestades(String emailContestador) {
        Contestador contestador = ctrlUsuari.obtenirContestador(emailContestador);
        if (contestador == null) {
            throw new IllegalArgumentException("El contestador amb email '" + emailContestador + "' no existeix");
        }

        List<Enquesta> enquestesContestades = new ArrayList<>();

        // Iterem sobre totes les enquestes per comprovar si el contestador hi ha
        // participat
        for (Enquesta enquesta : enquestes.values()) {
            for (RespostaAEnquesta resposta : enquesta.getRespostes()) {
                if (resposta.getContestador().getEmail().equals(emailContestador)) {
                    enquestesContestades.add(enquesta);
                    break;
                }
            }
        }
        return enquestesContestades;
    }

    /**
     * Elimina una enquesta.
     *
     * @param codiEnquesta Codi de l'enquesta a eliminar
     * @throws IllegalArgumentException si l'enquesta no existeix o té respostes
     *                                  associades
     */
    public void eliminarEnquesta(int codiEnquesta) {
        Enquesta enquesta = enquestes.get(codiEnquesta);
        if (enquesta == null) {
            throw new IllegalArgumentException("L'enquesta amb codi " + codiEnquesta + " no existeix");
        }

        enquesta.validarEsborratPossible();
        enquestes.remove(codiEnquesta);

        // Actualitzar estadístiques de l'administrador
        Administrador admin = ctrlUsuari.obtenirAdministrador(enquesta.getCreador());
        if (admin != null) {
            admin.decrementarEnquestesActives();
        }
    }

    /**
     * Modifica les metadades d'una enquesta (CU14).
     *
     * @param codiEnquesta    Codi de l'enquesta
     * @param nouTitol        Nou títol (null per no modificar)
     * @param novaDescripcio  Nova descripció (null per no modificar)
     * @param nouNomCategoria Nom de la nova categoria (null per no modificar)
     * @throws IllegalArgumentException si l'enquesta no es pot editar
     */
    public void modificarEnquesta(int codiEnquesta, String nouTitol, String novaDescripcio, String nouNomCategoria) {
        Enquesta enquesta = enquestes.get(codiEnquesta);
        if (enquesta == null) {
            throw new IllegalArgumentException("L'enquesta amb codi " + codiEnquesta + " no existeix");
        }

        if (!enquesta.esEditable()) {
            throw new IllegalArgumentException("L'enquesta no es pot modificar perquè té respostes associades");
        }

        Categoria novaCategoria = null;
        if (nouNomCategoria != null) {
            novaCategoria = ctrlCategoria.obtenirCategoria(nouNomCategoria);
            if (novaCategoria == null) {
                throw new IllegalArgumentException("La categoria '" + nouNomCategoria + "' no existeix");
            }
        }

        enquesta.actualitzarMetadades(nouTitol, novaDescripcio, novaCategoria);
    }

    /**
     * Filtra enquestes per categoria i creador (CU13 - opcional).
     *
     * @param nomCategoria Nom de la categoria (null per no filtrar)
     * @param emailCreador Email del creador (null per no filtrar)
     * @return Llista d'enquestes filtrades
     */
    public List<Enquesta> filtrarEnquestes(String nomCategoria, String emailCreador) {
        List<Enquesta> resultats = new ArrayList<>();

        for (Enquesta enquesta : enquestes.values()) {
            boolean coincideix = true;

            // Filtrar per categoria
            if (nomCategoria != null) {
                if (!enquesta.getCategoria().getNom().equalsIgnoreCase(nomCategoria)) {
                    coincideix = false;
                }
            }

            // Filtrar per creador
            if (emailCreador != null) {
                if (!enquesta.getCreador().equalsIgnoreCase(emailCreador)) {
                    coincideix = false;
                }
            }

            if (coincideix) {
                resultats.add(enquesta);
            }
        }

        return resultats;
    }

    /**
     * Clona una enquesta existent (CU15).
     *
     * @param codiEnquesta Codi de l'enquesta a clonar
     * @return Codi de la nova enquesta clonada
     * @throws IllegalArgumentException si l'enquesta no existeix
     */
    public int clonarEnquesta(int codiEnquesta) {
        Enquesta enquesta = enquestes.get(codiEnquesta);
        if (enquesta == null) {
            throw new IllegalArgumentException("L'enquesta amb codi " + codiEnquesta + " no existeix");
        }

        // Crear nova enquesta amb el mateix títol + " (Còpia)"
        String nouTitol = enquesta.getTitol() + " (Còpia)";
        Enquesta copia = new Enquesta(nouTitol, enquesta.getDescripcio(),
                enquesta.getCategoria(), enquesta.getCreador());

        // Copiar totes les preguntes
        for (Pregunta pregunta : enquesta.getPreguntes()) {
            Pregunta novaPregunta = clonarPregunta(pregunta, copia);
            copia.afegirPregunta(novaPregunta);
        }

        // Afegir al map d'enquestes
        enquestes.put(copia.getCodiEnquesta(), copia);

        // Actualitzar estadístiques de l'administrador
        Administrador admin = ctrlUsuari.obtenirAdministrador(copia.getCreador());
        if (admin != null) {
            admin.afegirEnquesta(copia);
            admin.incrementarEnquestesCreades();
            admin.incrementarEnquestesActives();
        }

        return copia.getCodiEnquesta();
    }

    /**
     * Auxiliar per clonar una pregunta.
     *
     * @param pregunta Pregunta original
     * @param enquesta Enquesta de destí
     * @return Nova pregunta clonada
     */
    private Pregunta clonarPregunta(Pregunta pregunta, Enquesta enquesta) {
        if (pregunta instanceof PreguntaNumerica) {
            PreguntaNumerica pn = (PreguntaNumerica) pregunta;
            return new PreguntaNumerica(pn.getEnunciatPregunta(), enquesta,
                    pn.getValorMin(), pn.getValorMax());
        } else if (pregunta instanceof PreguntaUnicaOrdenada) {
            PreguntaUnicaOrdenada puo = (PreguntaUnicaOrdenada) pregunta;
            return new PreguntaUnicaOrdenada(puo.getEnunciatPregunta(), enquesta,
                    new ArrayList<>(puo.getOpcions()));
        } else if (pregunta instanceof PreguntaUnicaNoOrdenada) {
            PreguntaUnicaNoOrdenada puno = (PreguntaUnicaNoOrdenada) pregunta;
            return new PreguntaUnicaNoOrdenada(puno.getEnunciatPregunta(), enquesta,
                    new ArrayList<>(puno.getOpcions()));
        } else if (pregunta instanceof PreguntaConjuntsNoOrdenada) {
            PreguntaConjuntsNoOrdenada pcno = (PreguntaConjuntsNoOrdenada) pregunta;
            return new PreguntaConjuntsNoOrdenada(pcno.getEnunciatPregunta(), enquesta,
                    new ArrayList<>(pcno.getOpcions()));
        } else if (pregunta instanceof PreguntaLliure) {
            PreguntaLliure pl = (PreguntaLliure) pregunta;
            return new PreguntaLliure(pl.getEnunciatPregunta(), enquesta);
        } else {
            throw new IllegalArgumentException("Tipus de pregunta desconegut");
        }
    }

    /**
     * Afegeix una pregunta numèrica a una enquesta.
     *
     * @param codiEnquesta Codi de l'enquesta
     * @param enunciat     Enunciat de la pregunta
     * @param min          Valor mínim
     * @param max          Valor màxim
     * @throws IllegalArgumentException si l'enquesta no existeix
     */
    public void afegirPreguntaNumerica(int codiEnquesta, String enunciat, int min, int max) {
        Enquesta enquesta = enquestes.get(codiEnquesta);
        if (enquesta == null) {
            throw new IllegalArgumentException("L'enquesta amb codi " + codiEnquesta + " no existeix");
        }
        Pregunta pregunta = new PreguntaNumerica(enunciat, enquesta, min, max);
        enquesta.afegirPregunta(pregunta);
    }

    /**
     * Afegeix una pregunta única ordenada a una enquesta.
     *
     * @param codiEnquesta Codi de l'enquesta
     * @param enunciat     Enunciat de la pregunta
     * @param opcions      Llista d'opcions
     * @throws IllegalArgumentException si l'enquesta no existeix
     */
    public void afegirPreguntaUnicaOrdenada(int codiEnquesta, String enunciat, List<String> opcions) {
        Enquesta enquesta = enquestes.get(codiEnquesta);
        if (enquesta == null) {
            throw new IllegalArgumentException("L'enquesta amb codi " + codiEnquesta + " no existeix");
        }
        Pregunta pregunta = new PreguntaUnicaOrdenada(enunciat, enquesta, opcions);
        enquesta.afegirPregunta(pregunta);
    }

    /**
     * Afegeix una pregunta única no ordenada a una enquesta.
     *
     * @param codiEnquesta Codi de l'enquesta
     * @param enunciat     Enunciat de la pregunta
     * @param opcions      Llista d'opcions
     * @throws IllegalArgumentException si l'enquesta no existeix
     */
    public void afegirPreguntaUnicaNoOrdenada(int codiEnquesta, String enunciat, List<String> opcions) {
        Enquesta enquesta = enquestes.get(codiEnquesta);
        if (enquesta == null) {
            throw new IllegalArgumentException("L'enquesta amb codi " + codiEnquesta + " no existeix");
        }
        Pregunta pregunta = new PreguntaUnicaNoOrdenada(enunciat, enquesta, opcions);
        enquesta.afegirPregunta(pregunta);
    }

    /**
     * Afegeix una pregunta de conjunts no ordenada a una enquesta.
     *
     * @param codiEnquesta Codi de l'enquesta
     * @param enunciat     Enunciat de la pregunta
     * @param opcions      Llista d'opcions
     * @throws IllegalArgumentException si l'enquesta no existeix
     */
    public void afegirPreguntaConjuntsNoOrdenada(int codiEnquesta, String enunciat, List<String> opcions) {
        Enquesta enquesta = enquestes.get(codiEnquesta);
        if (enquesta == null) {
            throw new IllegalArgumentException("L'enquesta amb codi " + codiEnquesta + " no existeix");
        }
        Pregunta pregunta = new PreguntaConjuntsNoOrdenada(enunciat, enquesta, opcions);
        enquesta.afegirPregunta(pregunta);
    }

    /**
     * Afegeix una pregunta de text lliure a una enquesta.
     *
     * @param codiEnquesta Codi de l'enquesta
     * @param enunciat     Enunciat de la pregunta
     * @throws IllegalArgumentException si l'enquesta no existeix
     */
    public void afegirPreguntaLliure(int codiEnquesta, String enunciat) {
        Enquesta enquesta = enquestes.get(codiEnquesta);
        if (enquesta == null) {
            throw new IllegalArgumentException("L'enquesta amb codi " + codiEnquesta + " no existeix");
        }
        Pregunta pregunta = new PreguntaLliure(enunciat, enquesta);
        enquesta.afegirPregunta(pregunta);
    }

    /**
     * Elimina una pregunta d'una enquesta.
     *
     * @param codiEnquesta Codi de l'enquesta
     * @param index        Índex de la pregunta a eliminar (0-indexed)
     * @throws IllegalArgumentException si l'enquesta no existeix o no es pot editar
     */
    public void eliminarPregunta(int codiEnquesta, int index) {
        Enquesta enquesta = enquestes.get(codiEnquesta);
        if (enquesta == null) {
            throw new IllegalArgumentException("L'enquesta amb codi " + codiEnquesta + " no existeix");
        }
        if (!enquesta.esEditable()) {
            throw new IllegalArgumentException("No es poden eliminar preguntes d'una enquesta amb respostes");
        }
        enquesta.eliminarPregunta(index);
    }

    /**
     * Modifica una pregunta numèrica existent.
     *
     * @param codiEnquesta Codi de l'enquesta
     * @param index        Índex de la pregunta a modificar
     * @param enunciat     Nou enunciat
     * @param min          Nou valor mínim
     * @param max          Nou valor màxim
     * @throws IllegalArgumentException si l'enquesta no existeix o no és editable
     */
    public void modificarPreguntaNumerica(int codiEnquesta, int index, String enunciat, int min, int max) {
        Enquesta enquesta = enquestes.get(codiEnquesta);
        if (enquesta == null)
            throw new IllegalArgumentException("Enquesta no trobada");
        if (!enquesta.esEditable())
            throw new IllegalArgumentException("Enquesta no editable");

        Pregunta nova = new PreguntaNumerica(enunciat, enquesta, min, max);
        enquesta.actualitzarPregunta(index, nova);
    }

    /**
     * Modifica una pregunta única ordenada existent.
     *
     * @param codiEnquesta Codi de l'enquesta
     * @param index        Índex de la pregunta a modificar
     * @param enunciat     Nou enunciat
     * @param opcions      Nova llista d'opcions
     * @throws IllegalArgumentException si l'enquesta no existeix o no és editable
     */
    public void modificarPreguntaUnicaOrdenada(int codiEnquesta, int index, String enunciat, List<String> opcions) {
        Enquesta enquesta = enquestes.get(codiEnquesta);
        if (enquesta == null)
            throw new IllegalArgumentException("Enquesta no trobada");
        if (!enquesta.esEditable())
            throw new IllegalArgumentException("Enquesta no editable");

        Pregunta nova = new PreguntaUnicaOrdenada(enunciat, enquesta, opcions);
        enquesta.actualitzarPregunta(index, nova);
    }

    /**
     * Modifica una pregunta única no ordenada existent.
     *
     * @param codiEnquesta Codi de l'enquesta
     * @param index        Índex de la pregunta a modificar
     * @param enunciat     Nou enunciat
     * @param opcions      Nova llista d'opcions
     * @throws IllegalArgumentException si l'enquesta no existeix o no és editable
     */
    public void modificarPreguntaUnicaNoOrdenada(int codiEnquesta, int index, String enunciat, List<String> opcions) {
        Enquesta enquesta = enquestes.get(codiEnquesta);
        if (enquesta == null)
            throw new IllegalArgumentException("Enquesta no trobada");
        if (!enquesta.esEditable())
            throw new IllegalArgumentException("Enquesta no editable");

        Pregunta nova = new PreguntaUnicaNoOrdenada(enunciat, enquesta, opcions);
        enquesta.actualitzarPregunta(index, nova);
    }

    /**
     * Modifica una pregunta de conjunts no ordenada existent.
     *
     * @param codiEnquesta Codi de l'enquesta
     * @param index        Índex de la pregunta a modificar
     * @param enunciat     Nou enunciat
     * @param opcions      Nova llista d'opcions
     * @throws IllegalArgumentException si l'enquesta no existeix o no és editable
     */
    public void modificarPreguntaConjuntsNoOrdenada(int codiEnquesta, int index, String enunciat,
            List<String> opcions) {
        Enquesta enquesta = enquestes.get(codiEnquesta);
        if (enquesta == null)
            throw new IllegalArgumentException("Enquesta no trobada");
        if (!enquesta.esEditable())
            throw new IllegalArgumentException("Enquesta no editable");

        Pregunta nova = new PreguntaConjuntsNoOrdenada(enunciat, enquesta, opcions);
        enquesta.actualitzarPregunta(index, nova);
    }

    /**
     * Modifica una pregunta lliure existent.
     *
     * @param codiEnquesta Codi de l'enquesta
     * @param index        Índex de la pregunta a modificar
     * @param enunciat     Nou enunciat
     * @throws IllegalArgumentException si l'enquesta no existeix o no és editable
     */
    public void modificarPreguntaLliure(int codiEnquesta, int index, String enunciat) {
        Enquesta enquesta = enquestes.get(codiEnquesta);
        if (enquesta == null)
            throw new IllegalArgumentException("Enquesta no trobada");
        if (!enquesta.esEditable())
            throw new IllegalArgumentException("Enquesta no editable");

        Pregunta nova = new PreguntaLliure(enunciat, enquesta);
        enquesta.actualitzarPregunta(index, nova);
    }

    /**
     * Obté informació sobre les preguntes d'una enquesta.
     *
     * @param codiEnquesta Codi de l'enquesta
     * @return Llista de mapes amb informació de cada pregunta
     * @throws IllegalArgumentException si l'enquesta no existeix
     */
    public List<Map<String, Object>> obtenirInfoPreguntes(int codiEnquesta) {
        Enquesta enquesta = enquestes.get(codiEnquesta);
        if (enquesta == null) {
            throw new IllegalArgumentException("L'enquesta amb codi " + codiEnquesta + " no existeix");
        }

        List<Map<String, Object>> infoPreguntes = new ArrayList<>();
        for (Pregunta pregunta : enquesta.getPreguntes()) {
            Map<String, Object> info = new HashMap<>();
            info.put("enunciat", pregunta.getEnunciatPregunta());
            info.put("tipus", pregunta.getTipusPregunta());

            if (pregunta instanceof PreguntaNumerica) {
                PreguntaNumerica pNum = (PreguntaNumerica) pregunta;
                info.put("valorMin", pNum.getValorMin());
                info.put("valorMax", pNum.getValorMax());
            } else if (pregunta instanceof PreguntaUnicaOrdenada) {
                PreguntaUnicaOrdenada pOrd = (PreguntaUnicaOrdenada) pregunta;
                info.put("opcions", new ArrayList<>(pOrd.getOpcions()));
                info.put("numOpcions", pOrd.getNumOpcions());
            } else if (pregunta instanceof PreguntaUnicaNoOrdenada) {
                PreguntaUnicaNoOrdenada pNoOrd = (PreguntaUnicaNoOrdenada) pregunta;
                info.put("opcions", new ArrayList<>(pNoOrd.getOpcions()));
                info.put("numOpcions", pNoOrd.getNumOpcions());
            } else if (pregunta instanceof PreguntaConjuntsNoOrdenada) {
                PreguntaConjuntsNoOrdenada pMult = (PreguntaConjuntsNoOrdenada) pregunta;
                info.put("opcions", new ArrayList<>(pMult.getOpcions()));
                info.put("numOpcions", pMult.getNumOpcions());
            }

            infoPreguntes.add(info);
        }

        return infoPreguntes;
    }

    /**
     * Obté informació bàsica d'una enquesta.
     *
     * @param codiEnquesta Codi de l'enquesta
     * @return Map amb informació de l'enquesta o null si no existeix
     */
    public Map<String, Object> obtenirInfoEnquesta(int codiEnquesta) {
        Enquesta enquesta = enquestes.get(codiEnquesta);
        if (enquesta == null) {
            return null;
        }

        Map<String, Object> info = new HashMap<>();
        info.put("codi", enquesta.getCodiEnquesta());
        info.put("titol", enquesta.getTitol());
        info.put("descripcio", enquesta.getDescripcio());
        info.put("categoria", enquesta.getCategoria().getNom());
        info.put("creador", enquesta.getCreador());
        info.put("numPreguntes", enquesta.getPreguntes().size());
        info.put("numRespostes", enquesta.getNumRespostes());
        return info;
    }

    /**
     * Importa una enquesta des d'un objecte Enquesta (DTO).
     * S'encarrega de crear la categoria si no existeix, crear l'enquesta i afegir
     * les preguntes.
     * 
     * @param imported L'objecte Enquesta amb les dades a importar
     * @return El codi de la nova enquesta
     */
    public int importarEnquesta(Enquesta imported) {
        // 1. Crear categoria si falta
        if (ctrlCategoria.obtenirCategoria(imported.getCategoria().getNom()) == null) {
            ctrlCategoria.crearCategoria(imported.getCreador(), imported.getCategoria().getNom(), "");
        }

        // 2. Crear Enquesta
        int nouCodi = crearEnquesta(imported.getTitol(), imported.getDescripcio(),
                imported.getCategoria().getNom(), imported.getCreador());

        // 3. Recrear preguntes (utilitzant mètodes públics per assegurar integritat)
        for (Pregunta p : imported.getPreguntes()) {
            if (p instanceof PreguntaNumerica) {
                afegirPreguntaNumerica(nouCodi, p.getEnunciatPregunta(), ((PreguntaNumerica) p).getValorMin(),
                        ((PreguntaNumerica) p).getValorMax());
            } else if (p instanceof PreguntaUnicaOrdenada) {
                afegirPreguntaUnicaOrdenada(nouCodi, p.getEnunciatPregunta(), ((PreguntaUnicaOrdenada) p).getOpcions());
            } else if (p instanceof PreguntaUnicaNoOrdenada) {
                afegirPreguntaUnicaNoOrdenada(nouCodi, p.getEnunciatPregunta(),
                        ((PreguntaUnicaNoOrdenada) p).getOpcions());
            } else if (p instanceof PreguntaConjuntsNoOrdenada) {
                afegirPreguntaConjuntsNoOrdenada(nouCodi, p.getEnunciatPregunta(),
                        ((PreguntaConjuntsNoOrdenada) p).getOpcions());
            } else if (p instanceof PreguntaLliure) {
                afegirPreguntaLliure(nouCodi, p.getEnunciatPregunta());
            }
        }
        return nouCodi;
    }
}
