package gestio.enquestes.domini.controladors;

import gestio.enquestes.domini.models.*;
import gestio.enquestes.domini.models.clustering.Cluster;
import gestio.enquestes.domini.models.clustering.Clustering;
import gestio.enquestes.domini.models.clustering.distancies.TipusDistancia;
import gestio.enquestes.persistencia.CtrlPersistencia;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Collections;
import java.util.ArrayList;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

/**
 * Controlador principal del domini que coordina tots els models de dades
 * i el controlador de clustering.
 * 
 * Aquest controlador actua com a punt d'entrada central per a totes les
 * operacions del sistema, gestionant enquestes, categories, usuaris, respostes
 * i delegant les operacions de clustering al CtrlClustering.
 * 
 * @author Marcel Sanz Magnusson
 */
public class CtrlDomini {

    // Controladors
    private CtrlClustering ctrlClustering;
    /** Controlador de clustering */
    private CtrlUsuari ctrlUsuari;
    /** Controlador d'usuaris */
    private CtrlPersistencia ctrlPersistencia;
    /** Controlador de persistència */

    // Models de dades
    private Map<Integer, Enquesta> enquestes;
    /** Map d'enquestes */
    private Map<String, Categoria> categories;

    /** Map de categories */

    /**
     * Constructor que inicialitza el controlador de domini i carrega les dades persistides.
     * La persistència és obligatòria: si hi ha errors, es llança una excepció.
     *
     * @throws RuntimeException si no es pot inicialitzar la persistència
     */
    public CtrlDomini() {
        try {
            this.ctrlPersistencia = new CtrlPersistencia();
        } catch (Exception e) {
            // La persistència és obligatòria, no podem continuar sense ella
            throw new RuntimeException("Error crític: No s'ha pogut inicialitzar la persistència. " +
                    "L'aplicació no pot funcionar sense persistència de dades.", e);
        }
        
        this.ctrlClustering = new CtrlClustering();
        this.ctrlUsuari = new CtrlUsuari();
        this.enquestes = new HashMap<>();
        this.categories = new HashMap<>();
        
        // Carregar dades persistides
        carregarDades();
    }
    
    /**
     * Carrega totes les dades des de la persistència.
     * La persistència és obligatòria, per tant sempre ha d'estar disponible.
     *
     * @throws RuntimeException si hi ha errors carregant les dades
     */
    private void carregarDades() {
        try {
            // Carregar categories
            List<Categoria> categoriesCarregades = ctrlPersistencia.carregarCategories();
            for (Categoria categoria : categoriesCarregades) {
                categories.put(categoria.getNom().toLowerCase(), categoria);
            }
            
            // Carregar usuaris (utilitzem els mètodes de creació, però només si no existeixen)
            List<Usuari> usuarisCarregats = ctrlPersistencia.carregarUsuaris();
            for (Usuari usuariCarregat : usuarisCarregats) {
                // Crear o recuperar l'usuari dins de ctrlUsuari
                if (!ctrlUsuari.existeixUsuari(usuariCarregat.getEmail())) {
                    if (usuariCarregat instanceof Administrador) {
                        Administrador adminCarregat = (Administrador) usuariCarregat;
                        try {
                            Administrador creat = ctrlUsuari.crearAdministrador(
                                adminCarregat.getIdUsuari(), adminCarregat.getNom(), adminCarregat.getEmail(),
                                adminCarregat.getPassword(), adminCarregat.getCodiAdmin());
                            creat.setActiu(adminCarregat.isActiu());
                        } catch (IllegalArgumentException e) {
                            // Usuari ja existeix, ignorar
                        }
                    } else if (usuariCarregat instanceof Contestador) {
                        Contestador contCarregat = (Contestador) usuariCarregat;
                        try {
                            Contestador creat = ctrlUsuari.crearContestador(
                                contCarregat.getIdUsuari(), contCarregat.getNom(), contCarregat.getEmail(),
                                contCarregat.getPassword());
                            creat.setActiu(contCarregat.isActiu());
                        } catch (IllegalArgumentException e) {
                            // Usuari ja existeix, ignorar
                        }
                    }
                } else {
                    // Ja existeix: recuperar i sincronitzar estat actiu
                    Usuari existent = ctrlUsuari.obtenirAdministrador(usuariCarregat.getEmail());
                    if (existent == null) existent = ctrlUsuari.obtenirContestador(usuariCarregat.getEmail());
                    if (existent != null) {
                        existent.setActiu(usuariCarregat.isActiu());
                    }
                }
            }
            
            // Carregar enquestes
            List<Enquesta> enquestesCarregades = ctrlPersistencia.carregarEnquestes();
            for (Enquesta enquesta : enquestesCarregades) {
                enquestes.put(enquesta.getCodiEnquesta(), enquesta);
                
                // Les preguntes ja tenen la referència a l'enquesta quan es carreguen
                
                // Carregar i restaurar respostes
                List<RespostaAEnquesta> respostes = ctrlPersistencia.carregarRespostes(enquesta.getCodiEnquesta());
                for (RespostaAEnquesta resposta : respostes) {
                    // Restaurar referències
                    Contestador contestador = ctrlUsuari.obtenirContestador(
                        resposta.getContestador().getIdUsuari());
                    if (contestador != null) {
                        resposta = new RespostaAEnquesta(contestador, enquesta, resposta.getRespostes());
                        enquesta.afegirResposta(resposta);
                        contestador.afegirResposta(resposta);
                    }
                }
            }
            
            // Carregar clusterings (es carreguen quan es necessiten, no al inici)
            // Els clusterings es generen dinàmicament i es guarden després de crear-los
            
        } catch (Exception e) {
            throw new RuntimeException("Error crític carregant dades de persistència: " + e.getMessage(), e);
        }
    }
    
    /**
     * Guarda totes les dades a la persistència.
     * La persistència és obligatòria, per tant sempre ha d'estar disponible.
     *
     * @throws RuntimeException si hi ha errors guardant les dades
     */
    private void guardarDades() {
        try {
            // Guardar categories
            for (Categoria categoria : categories.values()) {
                ctrlPersistencia.guardarCategoria(categoria);
            }
            
            // Guardar usuaris
            for (Administrador admin : ctrlUsuari.obtenirTotsAdministradors()) {
                ctrlPersistencia.guardarUsuari(admin);
            }
            for (Contestador contestador : ctrlUsuari.obtenirTotsContestadors()) {
                ctrlPersistencia.guardarUsuari(contestador);
            }
            
            // Guardar enquestes
            for (Enquesta enquesta : enquestes.values()) {
                ctrlPersistencia.guardarEnquesta(enquesta);
                
                // Guardar respostes
                for (RespostaAEnquesta resposta : enquesta.getRespostes()) {
                    ctrlPersistencia.guardarResposta(resposta);
                }
            }
            
            // Guardar clusterings
            for (Clustering clustering : ctrlClustering.getAllClusterings().values()) {
                ctrlPersistencia.guardarClustering(clustering);
            }
            
        } catch (Exception e) {
            throw new RuntimeException("Error crític guardant dades a persistència: " + e.getMessage(), e);
        }
    }

    // ==================== GESTIÓ D'ENQUESTES ====================

    /**
     * Crea una nova enquesta.
     *
     * @param titol        Títol de l'enquesta
     * @param descripcio   Descripció de l'enquesta
     * @param nomCategoria Nom de la categoria
     * @param creador      Nom del creador (ha de ser un administrador existent)
     * @return El codi de l'enquesta creada
     * @throws IllegalArgumentException si la categoria no existeix o el creador no
     *                                  és un administrador
     */
    public int crearEnquesta(String titol, String descripcio, String nomCategoria, String creador) {
        Categoria categoria = obtenirCategoria(nomCategoria);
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

        // Guardar a persistència
        guardarDades();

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

        // Guardar a persistència
        guardarDades();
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
            novaCategoria = obtenirCategoria(nouNomCategoria);
            if (novaCategoria == null) {
                throw new IllegalArgumentException("La categoria '" + nouNomCategoria + "' no existeix");
            }
        }

        enquesta.actualitzarMetadades(nouTitol, novaDescripcio, novaCategoria);
        
        // Guardar a persistència
        guardarDades();
    }

    /**
     * Filtra enquestes per categoria, estat i creador (CU13 - opcional).
     *
     * @param nomCategoria Nom de la categoria (null per no filtrar)
     * @param estat        Estat de l'enquesta (null per no filtrar)
     * @param emailCreador Email del creador (null per no filtrar)
     * @return Llista d'enquestes filtrades
     */
    public List<Enquesta> filtrarEnquestes(String nomCategoria, TipusEstat estat, String emailCreador) {
        List<Enquesta> resultats = new ArrayList<>();

        for (Enquesta enquesta : enquestes.values()) {
            boolean coincideix = true;

            // Filtrar per categoria
            if (nomCategoria != null) {
                if (!enquesta.getCategoria().getNom().equalsIgnoreCase(nomCategoria)) {
                    coincideix = false;
                }
            }

            // Filtrar per estat
            if (estat != null) {
                if (enquesta.getEstat() != estat) {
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

        // Guardar a persistència
        guardarDades();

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
        
        // Guardar a persistència
        guardarDades();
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
        
        // Guardar a persistència
        guardarDades();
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
        
        // Guardar a persistència
        guardarDades();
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
        
        // Guardar a persistència
        guardarDades();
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
        
        // Guardar a persistència
        guardarDades();
    }

    // ==================== GESTIÓ DE CATEGORIES ====================

    /**
     * Crea una nova categoria.
     *
     * @param requestorEmail Email de l'usuari que fa la petició
     * @param nom            Nom de la categoria
     * @param descripcio     Descripció de la categoria (opcional)
     * @return La categoria creada
     * @throws IllegalArgumentException si la categoria ja existeix o l'usuari no
     *                                  és administrador
     */
    public Categoria crearCategoria(String requestorEmail, String nom, String descripcio) {
        // Verificar que l'usuari sigui administrador
        if (!ctrlUsuari.obtenirTotsAdministradors().stream()
                .anyMatch(a -> a.getEmail().equals(requestorEmail))) {
            throw new IllegalArgumentException("Accés denegat: Només els administradors poden crear categories");
        }

        if (categories.containsKey(nom.toLowerCase())) {
            throw new IllegalArgumentException("La categoria '" + nom + "' ja existeix");
        }

        Categoria categoria = new Categoria(nom, descripcio);
        categories.put(nom.toLowerCase(), categoria);
        
        // Guardar a persistència
        guardarDades();
        
        return categoria;
    }

    /**
     * Crea una categoria només amb el nom.
     *
     * @param requestorEmail Email de l'usuari que fa la petició
     * @param nom            Nom de la categoria
     * @return La categoria creada
     */
    public Categoria crearCategoria(String requestorEmail, String nom) {
        return crearCategoria(requestorEmail, nom, "");
    }

    /**
     * Obté una categoria pel seu nom.
     *
     * @param nom Nom de la categoria
     * @return La categoria o null si no existeix
     */
    public Categoria obtenirCategoria(String nom) {
        return categories.get(nom.toLowerCase());
    }

    /**
     * Obté totes les categories.
     *
     * @return Llista immutable de totes les categories
     */
    public List<Categoria> obtenirTotesCategories() {
        return Collections.unmodifiableList(new ArrayList<>(categories.values()));
    }

    /**
     * Actualitza una categoria existent (CU08).
     *
     * @param requestorEmail Email de l'usuari que fa la petició
     * @param nomActual      Nom actual de la categoria
     * @param nouNom         Nou nom de la categoria
     * @param novaDescripcio Nova descripció
     * @throws IllegalArgumentException si la categoria no existeix, el nou nom ja
     *                                  existeix o l'usuari no és administrador
     */
    public void actualitzarCategoria(String requestorEmail, String nomActual, String nouNom, String novaDescripcio) {
        // Verificar que l'usuari sigui administrador
        if (!ctrlUsuari.obtenirTotsAdministradors().stream()
                .anyMatch(a -> a.getEmail().equals(requestorEmail))) {
            throw new IllegalArgumentException("Accés denegat: Només els administradors poden modificar categories");
        }

        Categoria categoria = obtenirCategoria(nomActual);
        if (categoria == null) {
            throw new IllegalArgumentException("La categoria '" + nomActual + "' no existeix");
        }

        // Si el nou nom és diferent, validar que no existeixi ja
        if (!nomActual.equalsIgnoreCase(nouNom)) {
            if (categories.containsKey(nouNom.toLowerCase())) {
                throw new IllegalArgumentException("Ja existeix una categoria amb el nom '" + nouNom + "'");
            }
            // Eliminar amb la clau antiga i afegir amb la nova
            categories.remove(nomActual.toLowerCase());
            categoria.setNom(nouNom);
            categories.put(nouNom.toLowerCase(), categoria);
        }

        // Actualitzar descripció
        if (novaDescripcio != null) {
            categoria.setDescripcio(novaDescripcio);
        }
        
        // Guardar a persistència
        guardarDades();
    }

    /**
     * Modifica una categoria (sobrecarrega que només actualitza la descripció).
     *
     * @param requestorEmail Email de l'usuari que fa la petició
     * @param nom            Nom de la categoria
     * @param novaDescripcio Nova descripció
     * @throws IllegalArgumentException si la categoria no existeix o l'usuari no
     *                                  és administrador
     */
    public void modificarCategoria(String requestorEmail, String nom, String novaDescripcio) {
        // Verificar que l'usuari sigui administrador
        if (!ctrlUsuari.obtenirTotsAdministradors().stream()
                .anyMatch(a -> a.getEmail().equals(requestorEmail))) {
            throw new IllegalArgumentException("Accés denegat: Només els administradors poden modificar categories");
        }

        Categoria categoria = obtenirCategoria(nom);
        if (categoria == null) {
            throw new IllegalArgumentException("La categoria '" + nom + "' no existeix");
        }
        categoria.setDescripcio(novaDescripcio);
        
        // Guardar a persistència
        guardarDades();
    }

    /**
     * Modifica una categoria (sobrecarrega completa - per compatibilitat amb
     * tests).
     *
     * @param requestorEmail Email de l'usuari que fa la petició
     * @param nomActual      Nom actual de la categoria
     * @param nouNom         Nou nom de la categoria
     * @param novaDescripcio Nova descripció
     * @throws IllegalArgumentException si la categoria no existeix, el nou nom ja
     *                                  existeix o l'usuari no és administrador
     */
    public void modificarCategoria(String requestorEmail, String nomActual, String nouNom, String novaDescripcio) {
        actualitzarCategoria(requestorEmail, nomActual, nouNom, novaDescripcio);
    }

    /**
     * Elimina una categoria (CU09).
     *
     * @param requestorEmail Email de l'usuari que fa la petició
     * @param nom            Nom de la categoria a eliminar
     * @throws IllegalArgumentException si la categoria no existeix, té enquestes
     *                                  associades o l'usuari no és administrador
     */
    public void eliminarCategoria(String requestorEmail, String nom) {
        // Verificar que l'usuari sigui administrador
        if (!ctrlUsuari.obtenirTotsAdministradors().stream()
                .anyMatch(a -> a.getEmail().equals(requestorEmail))) {
            throw new IllegalArgumentException("Accés denegat: Només els administradors poden eliminar categories");
        }

        Categoria categoria = obtenirCategoria(nom);
        if (categoria == null) {
            throw new IllegalArgumentException("La categoria '" + nom + "' no existeix");
        }

        // Verificar que no hi hagi enquestes associades
        for (Enquesta enquesta : enquestes.values()) {
            if (enquesta.getCategoria().equals(categoria)) {
                throw new IllegalArgumentException("No es pot eliminar la categoria '" + nom +
                        "' perquè té enquestes associades");
            }
        }

        categories.remove(nom.toLowerCase());
        
        // Guardar a persistència
        guardarDades();
    }

    // ==================== GESTIÓ D'USUARIS ====================

    /**
     * Crea un nou administrador.
     *
     * @param idUsuari  ID de l'usuari
     * @param nom       Nom de l'usuari
     * @param email     Email de l'usuari
     * @param password  Contrasenya de l'usuari
     * @param codiAdmin Codi d'administrador
     * @return L'administrador creat
     * @throws IllegalArgumentException si ja existeix un usuari amb aquest email
     */
    public Administrador crearAdministrador(String idUsuari, String nom, String email, String password,
            String codiAdmin) {
        Administrador admin = ctrlUsuari.crearAdministrador(idUsuari, nom, email, password, codiAdmin);
        
        // Guardar a persistència
        guardarDades();
        
        return admin;
    }

    /**
     * Obté un administrador pel seu email.
     *
     * @param email Email de l'administrador
     * @return L'administrador o null si no existeix
     */
    public Administrador obtenirAdministrador(String email) {
        return ctrlUsuari.obtenirAdministrador(email);
    }

    /**
     * Crea un nou contestador.
     *
     * @param idUsuari ID de l'usuari
     * @param nom      Nom de l'usuari
     * @param email    Email de l'usuari
     * @param password Contrasenya de l'usuari
     * @return El contestador creat
     * @throws IllegalArgumentException si ja existeix un usuari amb aquest email
     */
    public Contestador crearContestador(String idUsuari, String nom, String email, String password) {
        Contestador contestador = ctrlUsuari.crearContestador(idUsuari, nom, email, password);
        
        // Guardar a persistència
        guardarDades();
        
        return contestador;
    }

    /**
     * Obté un contestador pel seu email.
     *
     * @param email Email del contestador
     * @return El contestador o null si no existeix
     */
    public Contestador obtenirContestador(String email) {
        return ctrlUsuari.obtenirContestador(email);
    }

    /**
     * Obté tots els administradors.
     *
     * @return Llista immutable de tots els administradors
     */
    public List<Administrador> obtenirTotsAdministradors() {
        return ctrlUsuari.obtenirTotsAdministradors();
    }

    /**
     * Obté tots els contestadors.
     *
     * @return Llista immutable de tots els contestadors
     */
    public List<Contestador> obtenirTotsContestadors() {
        return ctrlUsuari.obtenirTotsContestadors();
    }

    /**
     * Consulta usuaris aplicant filtres opcionals.
     *
     * @param rol   Rol de l'usuari ("Administrador", "Contestador" o null per a
     *              tots)
     * @param estat Estat de l'usuari (true per actiu, false per inactiu, null per a
     *              tots)
     * @param nom   Nom de l'usuari (coincidència parcial, case-insensitive, o null
     *              per a no filtrar)
     * @return Llista d'usuaris que compleixen els criteris
     */
    public List<Usuari> consultarUsuaris(String requestorEmail, String rol, Boolean estat, String nom) {
        return ctrlUsuari.consultarUsuaris(requestorEmail, rol, estat, nom);
    }

    /**
     * Modifica les dades d'un contestador existent.
     *
     * @param currentEmail Email actual de l'usuari a modificar
     * @param nouNom       Nou nom (o null per no modificar)
     * @param nouEmail     Nou email (o null per no modificar)
     * @param nouPassword  Nova contrasenya (o null per no modificar)
     * @param nouActiu     Nou estat (o null per no modificar)
     * @throws IllegalArgumentException si l'usuari no existeix, no és un
     *                                  contestador,
     *                                  el nou email ja està en ús o les dades són
     *                                  invàlides
     */
    public void modificarUsuari(String requestorEmail, String currentEmail, String nouNom, String nouEmail,
            String nouPassword,
            Boolean nouActiu) {
        ctrlUsuari.modificarUsuari(requestorEmail, currentEmail, nouNom, nouEmail, nouPassword, nouActiu);
        
        // Guardar a persistència
        guardarDades();
    }

    /**
     * Elimina un usuari del sistema.
     * Només es poden eliminar contestadors.
     *
     * @param email Email de l'usuari a eliminar
     * @throws IllegalArgumentException si l'usuari no existeix o és un
     *                                  administrador
     */
    public void eliminarUsuari(String requestorEmail, String email) {
        ctrlUsuari.eliminarUsuari(requestorEmail, email);
        
        // Guardar a persistència
        guardarDades();
    }

    /**
     * Autentica un usuari amb email i contrasenya.
     *
     * @param email    Email de l'usuari
     * @param password Contrasenya de l'usuari
     * @return L'usuari autenticat
     * @throws IllegalArgumentException si les credencials són incorrectes o el
     *                                  compte està inactiu
     */
    public Usuari autenticarUsuari(String email, String password) {
        return ctrlUsuari.autenticarUsuari(email, password);
    }

    /**
     * Tanca la sessió d'un usuari.
     *
     * @param email Email de l'usuari
     * @throws IllegalArgumentException si l'usuari no existeix o no està connectat
     */
    public void tancarSessio(String email) {
        ctrlUsuari.tancarSessio(email);
    }

    // ==================== GESTIÓ DE RESPOSTES ====================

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
        Enquesta enquesta = enquestes.get(codiEnquesta);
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

        // Guardar a persistència
        guardarDades();

        return resposta;
    }

    /**
     * Afegeix una resposta a una enquesta utilitzant dades estructurades.
     *
     * @param codiEnquesta     Codi de l'enquesta
     * @param emailContestador Email del contestador
     * @param dadesRespostes   Llista de mapes amb les dades de cada resposta
     *                         Cada mapa ha de contenir:
     *                         - "tipus": String amb el tipus de pregunta
     *                         ("PreguntaNumerica", "PreguntaUnicaOrdenada", etc.)
     *                         - Per PreguntaNumerica: "valor" (int), "valorMax"
     *                         (int), "valorMin" (int)
     *                         - Per PreguntaUnicaOrdenada: "index" (int),
     *                         "numOpcions" (int)
     *                         - Per PreguntaUnicaNoOrdenada: "index" (int)
     *                         - Per PreguntaConjuntsNoOrdenada: "indices"
     *                         (List<Integer>), "numOpcions" (int)
     *                         - Per PreguntaLliure: "text" (String)
     * @throws IllegalArgumentException si l'enquesta o el contestador no
     *                                  existeixen, o si les dades són invàlides
     */
    public void afegirRespostaAEnquestaAmbDades(int codiEnquesta, String emailContestador,
            List<Map<String, Object>> dadesRespostes) {
        Enquesta enquesta = enquestes.get(codiEnquesta);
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
        
        // Guardar a persistència
        guardarDades();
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
     * Obté informació sobre les respostes d'una enquesta.
     *
     * @param codiEnquesta Codi de l'enquesta
     * @return Llista de mapes amb informació de cada resposta
     * @throws IllegalArgumentException si l'enquesta no existeix
     */
    public List<Map<String, Object>> obtenirInfoRespostes(int codiEnquesta) {
        Enquesta enquesta = enquestes.get(codiEnquesta);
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
        Enquesta enquesta = enquestes.get(codiEnquesta);
        if (enquesta == null) {
            throw new IllegalArgumentException("L'enquesta amb codi " + codiEnquesta + " no existeix");
        }

        Contestador contestador = ctrlUsuari.obtenirContestador(emailContestador);
        if (contestador == null) {
            throw new IllegalArgumentException("El contestador amb email '" + emailContestador + "' no existeix");
        }

        // Buscar la resposta del contestador a aquesta enquesta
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

        // Construir el resultat
        List<Map<String, Object>> resultat = new ArrayList<>();
        List<Pregunta> preguntes = enquesta.getPreguntes();
        List<RespostaAPregunta> respostes = respostaTrobada.getRespostes();

        for (int i = 0; i < preguntes.size(); i++) {
            Map<String, Object> item = new HashMap<>();
            Pregunta p = preguntes.get(i);
            RespostaAPregunta r = respostes.get(i);

            item.put("enunciat", p.getEnunciatPregunta());
            item.put("tipus", p.getTipusPregunta());
            item.put("valor", r.getValorDeResposta());

            // Afegim informació extra segons el tipus de pregunta per facilitar la
            // visualització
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
     * Obté informació sobre un clustering.
     *
     * @param idClustering ID del clustering
     * @return Map amb informació del clustering o null si no existeix
     */
    public Map<String, Object> obtenirInfoClustering(String idClustering) {
        Clustering clustering = ctrlClustering.getClustering(idClustering);
        if (clustering == null) {
            return null;
        }

        Map<String, Object> info = new HashMap<>();
        info.put("id", idClustering);
        info.put("k", clustering.getK());
        info.put("numIndividus", clustering.getNumIndividus());
        info.put("tipusDistancia", clustering.getTipusDistancia().toString());
        info.put("coeficientSilhouette", clustering.getCoeficientSilhouette());

        // Informació dels clusters
        List<Map<String, Object>> infoClusters = new ArrayList<>();
        List<RespostaAEnquesta> respostes = clustering.getEnquesta().getRespostes();
        for (Cluster cluster : clustering.getClusters()) {
            Map<String, Object> infoCluster = new HashMap<>();
            infoCluster.put("id", cluster.getId());
            infoCluster.put("mida", cluster.getMida());
            infoCluster.put("esBuit", cluster.esBuit());
            infoCluster.put("representantIndex", cluster.getRepresentantIndex());

            // Informació dels membres
            List<Map<String, Object>> membres = new ArrayList<>();
            for (int index : cluster.getIndexsIndividus()) {
                Map<String, Object> membre = new HashMap<>();
                membre.put("index", index);
                if (index < respostes.size()) {
                    membre.put("nomContestador", respostes.get(index).getContestador().getNom());
                }
                membres.add(membre);
            }
            infoCluster.put("membres", membres);
            infoClusters.add(infoCluster);
        }
        info.put("clusters", infoClusters);

        // Informació de les respostes per als índexs
        List<Map<String, Object>> infoRespostes = new ArrayList<>();
        for (int i = 0; i < respostes.size(); i++) {
            Map<String, Object> infoResposta = new HashMap<>();
            infoResposta.put("index", i);
            infoResposta.put("nomContestador", respostes.get(i).getContestador().getNom());
            infoRespostes.add(infoResposta);
        }
        info.put("respostes", infoRespostes);

        return info;
    }

    /**
     * Obté la llista d'IDs de tots els clusterings.
     *
     * @return Llista d'IDs de clusterings
     */
    public List<String> obtenirIdsClusterings() {
        return new ArrayList<>(ctrlClustering.getAllClusterings().keySet());
    }

    // ==================== GESTIÓ DE CLUSTERING ====================

    /**
     * Executa clustering sobre una enquesta.
     *
     * @param codiEnquesta   Codi de l'enquesta a clusteritzar
     * @param k              Nombre de clusters
     * @param nomAlgoritme   Nom de l'algoritme de clustering
     * @param tipusDistancia Tipus de distància global
     * @return ID del clustering creat
     * @throws IllegalArgumentException si l'enquesta no existeix o no té respostes
     */
    public String executarClustering(int codiEnquesta, int k, String nomAlgoritme, TipusDistancia tipusDistancia) {
        Enquesta enquesta = enquestes.get(codiEnquesta);
        if (enquesta == null) {
            throw new IllegalArgumentException("L'enquesta amb codi " + codiEnquesta + " no existeix");
        }

        if (enquesta.getNumRespostes() == 0) {
            throw new IllegalArgumentException("L'enquesta no té respostes. No es pot executar clustering.");
        }

        String idClustering = ctrlClustering.executarClustering(enquesta, k, nomAlgoritme, tipusDistancia);
        
        // Guardar clustering a persistència
        try {
            Clustering clustering = ctrlClustering.getClustering(idClustering);
            if (clustering != null) {
                ctrlPersistencia.guardarClustering(clustering);
            }
        } catch (Exception e) {
            throw new RuntimeException("Error guardant clustering a persistència: " + e.getMessage(), e);
        }
        
        return idClustering;
    }

    /**
     * Executa clustering utilitzant la distància Manhattan per defecte.
     *
     * @param codiEnquesta Codi de l'enquesta a clusteritzar
     * @param k            Nombre de clusters
     * @param nomAlgoritme Nom de l'algoritme de clustering
     * @return ID del clustering creat
     */
    public String executarClustering(int codiEnquesta, int k, String nomAlgoritme) {
        return executarClustering(codiEnquesta, k, nomAlgoritme, TipusDistancia.MANHATTAN);
    }

    /**
     * Executa clustering sobre una enquesta utilitzant un String per especificar el
     * tipus de distància.
     *
     * @param codiEnquesta      Codi de l'enquesta a clusteritzar
     * @param k                 Nombre de clusters
     * @param nomAlgoritme      Nom de l'algoritme de clustering
     * @param tipusDistanciaStr Tipus de distància com a String ("MANHATTAN" o
     *                          "EUCLIDIANA")
     * @return ID del clustering creat
     * @throws IllegalArgumentException si l'enquesta no existeix, no té respostes,
     *                                  o el tipus de distància és invàlid
     */
    public String executarClustering(int codiEnquesta, int k, String nomAlgoritme, String tipusDistanciaStr) {
        TipusDistancia tipusDistancia;
        if ("EUCLIDIANA".equalsIgnoreCase(tipusDistanciaStr)) {
            tipusDistancia = TipusDistancia.EUCLIDIANA;
        } else if ("MANHATTAN".equalsIgnoreCase(tipusDistanciaStr)) {
            tipusDistancia = TipusDistancia.MANHATTAN;
        } else {
            throw new IllegalArgumentException(
                    "Tipus de distància invàlid: " + tipusDistanciaStr + ". Valors vàlids: MANHATTAN, EUCLIDIANA");
        }
        return executarClustering(codiEnquesta, k, nomAlgoritme, tipusDistancia);
    }

    /**
     * Avalua un clustering existent amb el Coeficient de Silhouette.
     *
     * @param idClustering ID del clustering
     * @return Coeficient de Silhouette
     */
    public double avaluarClustering(String idClustering) {
        return ctrlClustering.avaluarClustering(idClustering);
    }

    /**
     * Obté un clustering pel seu ID.
     *
     * @param idClustering ID del clustering
     * @return El clustering o null si no existeix
     */
    public Clustering obtenirClustering(String idClustering) {
        return ctrlClustering.getClustering(idClustering);
    }

    /**
     * Obté tots els clusterings.
     *
     * @return Map immutable amb tots els clusterings
     */
    public Map<String, Clustering> obtenirTotsClusterings() {
        return ctrlClustering.getAllClusterings();
    }

    /**
     * Esborra un clustering.
     *
     * @param idClustering ID del clustering a esborrar
     * @return true si s'ha esborrat correctament, false si no existeix
     */
    public boolean esborrarClustering(String idClustering) {
        return ctrlClustering.esborrarClustering(idClustering);
    }

    /**
     * Configura si s'ha d'avaluar automàticament el clustering després
     * d'executar-lo.
     *
     * @param avaluarAutomaticament true per avaluar automàticament, false altrament
     */
    public void setAvaluarAutomaticament(boolean avaluarAutomaticament) {
        ctrlClustering.setAvaluarAutomaticament(avaluarAutomaticament);
    }

    /**
     * Obté si s'avalua automàticament el clustering.
     *
     * @return true si s'avalua automàticament, false altrament
     */
    public boolean isAvaluarAutomaticament() {
        return ctrlClustering.isAvaluarAutomaticament();
    }

    // ==================== GETTERS DELS CONTROLADORS ====================

    /**
     * Obté el controlador de clustering.
     *
     * @return El controlador de clustering
     */
    public CtrlClustering getCtrlClustering() {
        return ctrlClustering;
    }

    // ==================== IMPORTACIÓ/EXPORTACIÓ CSV ====================

    /**
     * Importa una enquesta des d'un fitxer CSV (CU11).
     *
     * @param rutaFitxer Ruta del fitxer CSV
     * @return Codi de l'enquesta importada
     * @throws java.io.IOException      si hi ha error llegint el fitxer
     * @throws IllegalArgumentException si el format és incorrecte
     */
    public int importarEnquestaCSV(String rutaFitxer) throws java.io.IOException {
        java.nio.file.Path path = java.nio.file.Paths.get(rutaFitxer);
        List<String> lines = java.nio.file.Files.readAllLines(path);

        if (lines.isEmpty()) {
            throw new IllegalArgumentException("El fitxer CSV està buit");
        }

        // Línia 1: Nom, Descripció, categoria, creador
        String[] header = lines.get(0).split(",", 4);
        if (header.length < 4) {
            throw new IllegalArgumentException("Format CSV incorrecte a la capçalera");
        }

        String nom = header[0].trim();
        String descripcio = header[1].trim();
        String nomCategoria = header[2].trim();
        String emailCreador = header[3].trim();

        // Crear l'enquesta
        int codiEnquesta = crearEnquesta(nom, descripcio, nomCategoria, emailCreador);
        Enquesta enquesta = obtenirEnquesta(codiEnquesta);

        // Processar preguntes i respostes
        int i = 1;
        while (i < lines.size()) {
            String line = lines.get(i).trim();
            if (line.isEmpty()) {
                i++;
                continue;
            }

            // Verificar si és una línia de pregunta o resposta
            String[] parts = line.split(",", 3);
            if (parts.length < 2) {
                i++;
                continue;
            }

            // Si el primer camp és un tipus de pregunta, és una línia de pregunta
            String primerCamp = parts[0].trim();
            if (esTipusPregunta(primerCamp)) {
                parsePreguntaCSV(line, enquesta);
            } else {
                // És una línia de resposta
                break;
            }
            i++;
        }

        // Processar respostes
        while (i < lines.size()) {
            String line = lines.get(i).trim();
            if (!line.isEmpty()) {
                parseRespostaCSV(line, enquesta);
            }
            i++;
        }

        return codiEnquesta;
    }

    /**
     * Verifica si un string és un tipus de pregunta vàlid.
     */
    private boolean esTipusPregunta(String tipus) {
        return tipus.equals("NUMERICA") || tipus.equals("ORDENADA") ||
                tipus.equals("NO_ORDENADA") || tipus.equals("MULTIPLE") ||
                tipus.equals("LLIURE");
    }

    /**
     * Parseig d'una línia de pregunta del CSV.
     */
    private void parsePreguntaCSV(String line, Enquesta enquesta) {
        String[] parts = line.split(",", 3);
        String tipus = parts[0].trim();
        String enunciat = parts[1].trim();
        String opcions = parts.length > 2 ? parts[2].trim() : "";

        switch (tipus) {
            case "NUMERICA":
                // Format: min-max o min,max
                String[] range = opcions.contains("-") ? opcions.split("-") : opcions.split(",");
                int min = Integer.parseInt(range[0].trim());
                int max = Integer.parseInt(range[1].trim());
                afegirPreguntaNumerica(enquesta.getCodiEnquesta(), enunciat, min, max);
                break;
            case "ORDENADA":
                // Format: opcio1;opcio2;opcio3
                List<String> opcsOrdenades = parseOpcions(opcions);
                afegirPreguntaUnicaOrdenada(enquesta.getCodiEnquesta(), enunciat, opcsOrdenades);
                break;
            case "NO_ORDENADA":
                // Format: opcio1;opcio2;opcio3
                List<String> opcsNoOrdenades = parseOpcions(opcions);
                afegirPreguntaUnicaNoOrdenada(enquesta.getCodiEnquesta(), enunciat, opcsNoOrdenades);
                break;
            case "MULTIPLE":
                // Format: opcio1;opcio2;opcio3
                List<String> opcsMultiples = parseOpcions(opcions);
                afegirPreguntaConjuntsNoOrdenada(enquesta.getCodiEnquesta(), enunciat, opcsMultiples);
                break;
            case "LLIURE":
                afegirPreguntaLliure(enquesta.getCodiEnquesta(), enunciat);
                break;
        }
    }

    /**
     * Parseig d'opcions separades per ; o ,
     */
    private List<String> parseOpcions(String opcions) {
        String[] parts = opcions.contains(";") ? opcions.split(";") : opcions.split(",");
        List<String> result = new ArrayList<>();
        for (String part : parts) {
            result.add(part.trim());
        }
        return result;
    }

    /**
     * Parseig d'una línia de resposta del CSV.
     */
    private void parseRespostaCSV(String line, Enquesta enquesta) {
        String[] parts = line.split(",");
        if (parts.length < 1)
            return;

        String nomContestador = parts[0].trim();

        // Crear o obtenir contestador
        String emailContestador = nomContestador.toLowerCase().replace(" ", "") + "@imported.com";
        if (obtenirContestador(emailContestador) == null) {
            crearContestador("id_" + nomContestador, nomContestador, emailContestador, "imported");
        }

        List<RespostaAPregunta> respostes = new ArrayList<>();
        List<Pregunta> preguntes = enquesta.getPreguntes();

        for (int i = 0; i < preguntes.size() && (i + 1) < parts.length; i++) {
            String valorResposta = parts[i + 1].trim();
            Pregunta pregunta = preguntes.get(i);

            if (pregunta instanceof PreguntaNumerica) {
                PreguntaNumerica pn = (PreguntaNumerica) pregunta;
                int valor = Integer.parseInt(valorResposta);
                respostes.add(new RespostaNumerica(valor, pn.getValorMax(), pn.getValorMin()));
            } else if (pregunta instanceof PreguntaUnicaOrdenada) {
                PreguntaUnicaOrdenada puo = (PreguntaUnicaOrdenada) pregunta;
                int index = Integer.parseInt(valorResposta);
                respostes.add(new RespostaUnicaOrdenada(index, puo.getNumOpcions()));
            } else if (pregunta instanceof PreguntaUnicaNoOrdenada) {
                int index = Integer.parseInt(valorResposta);
                respostes.add(new RespostaUnicaNoOrdenada(index));
            } else if (pregunta instanceof PreguntaConjuntsNoOrdenada) {
                PreguntaConjuntsNoOrdenada pcno = (PreguntaConjuntsNoOrdenada) pregunta;
                List<Integer> indices = new ArrayList<>();
                String[] indexParts = valorResposta.contains(";") ? valorResposta.split(";") : valorResposta.split(",");
                for (String idx : indexParts) {
                    indices.add(Integer.parseInt(idx.trim()));
                }
                respostes.add(new RespostaConjuntsNoOrdenada(indices, pcno.getNumOpcions()));
            } else if (pregunta instanceof PreguntaLliure) {
                respostes.add(new RespostaLliure(valorResposta));
            }
        }

        afegirRespostaAEnquesta(enquesta.getCodiEnquesta(), emailContestador, respostes);
    }

    /**
     * Exporta una enquesta a un fitxer CSV (CU12).
     *
     * @param codiEnquesta Codi de l'enquesta
     * @param rutaFitxer   Ruta del fitxer CSV de sortida
     * @throws java.io.IOException      si hi ha error escrivint el fitxer
     * @throws IllegalArgumentException si l'enquesta no existeix
     */
    public void exportarEnquestaCSV(int codiEnquesta, String rutaFitxer) throws java.io.IOException {
        Enquesta enquesta = obtenirEnquesta(codiEnquesta);
        if (enquesta == null) {
            throw new IllegalArgumentException("L'enquesta amb codi " + codiEnquesta + " no existeix");
        }

        List<String> lines = new ArrayList<>();

        // Línia 1: Nom, Descripció, categoria, creador
        lines.add(String.format("%s,%s,%s,%s",
                enquesta.getTitol(),
                enquesta.getDescripcio(),
                enquesta.getCategoria().getNom(),
                enquesta.getCreador()));

        // Línies de preguntes
        for (Pregunta pregunta : enquesta.getPreguntes()) {
            lines.add(formatPreguntaCSV(pregunta));
        }

        // Línies de respostes
        for (RespostaAEnquesta resposta : enquesta.getRespostes()) {
            StringBuilder sb = new StringBuilder();
            sb.append(resposta.getContestador().getNom());

            for (RespostaAPregunta resp : resposta.getRespostes()) {
                sb.append(",");
                sb.append(formatRespostaCSV(resp));
            }

            lines.add(sb.toString());
        }

        java.nio.file.Path path = java.nio.file.Paths.get(rutaFitxer);
        java.nio.file.Files.write(path, lines);
    }

    /**
     * Formata una pregunta per al format CSV.
     */
    private String formatPreguntaCSV(Pregunta pregunta) {
        if (pregunta instanceof PreguntaNumerica) {
            PreguntaNumerica pn = (PreguntaNumerica) pregunta;
            return String.format("NUMERICA,%s,%d-%d",
                    pn.getEnunciatPregunta(), pn.getValorMin(), pn.getValorMax());
        } else if (pregunta instanceof PreguntaUnicaOrdenada) {
            PreguntaUnicaOrdenada puo = (PreguntaUnicaOrdenada) pregunta;
            return String.format("ORDENADA,%s,%s",
                    puo.getEnunciatPregunta(), String.join(";", puo.getOpcions()));
        } else if (pregunta instanceof PreguntaUnicaNoOrdenada) {
            PreguntaUnicaNoOrdenada puno = (PreguntaUnicaNoOrdenada) pregunta;
            return String.format("NO_ORDENADA,%s,%s",
                    puno.getEnunciatPregunta(), String.join(";", puno.getOpcions()));
        } else if (pregunta instanceof PreguntaConjuntsNoOrdenada) {
            PreguntaConjuntsNoOrdenada pcno = (PreguntaConjuntsNoOrdenada) pregunta;
            return String.format("MULTIPLE,%s,%s",
                    pcno.getEnunciatPregunta(), String.join(";", pcno.getOpcions()));
        } else if (pregunta instanceof PreguntaLliure) {
            return String.format("LLIURE,%s,", pregunta.getEnunciatPregunta());
        }
        return "";
    }

    /**
     * Formata una resposta per al format CSV.
     */
    private String formatRespostaCSV(RespostaAPregunta resposta) {
        if (resposta instanceof RespostaNumerica) {
            RespostaNumerica rn = (RespostaNumerica) resposta;
            return String.valueOf(rn.getValor());
        } else if (resposta instanceof RespostaUnicaOrdenada) {
            RespostaUnicaOrdenada ruo = (RespostaUnicaOrdenada) resposta;
            return String.valueOf(ruo.getIndex());
        } else if (resposta instanceof RespostaUnicaNoOrdenada) {
            RespostaUnicaNoOrdenada runo = (RespostaUnicaNoOrdenada) resposta;
            return String.valueOf(runo.getIndex());
        } else if (resposta instanceof RespostaConjuntsNoOrdenada) {
            RespostaConjuntsNoOrdenada rcno = (RespostaConjuntsNoOrdenada) resposta;
            List<Integer> indices = rcno.getIndices();
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < indices.size(); i++) {
                if (i > 0)
                    sb.append(";");
                sb.append(indices.get(i));
            }
            return sb.toString();
        } else if (resposta instanceof RespostaLliure) {
            RespostaLliure rl = (RespostaLliure) resposta;
            return rl.getText();
        }
        return "";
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
        Enquesta enquesta = obtenirEnquesta(codiEnquesta);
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

            for (RespostaAPregunta resp : resposta.getRespostes()) {
                sb.append(",");
                sb.append(formatRespostaCSV(resp));
            }
            lines.add(sb.toString());
        }

        java.nio.file.Path path = java.nio.file.Paths.get(rutaFitxer);
        java.nio.file.Files.write(path, lines);
    }

    /**
     * Exporta la resposta d'un contestador a una enquesta a CSV (CU23).
     * 
     * Cas d'ús CU23 – Exportar respostes
     * Actor: Contestador
     * Comportament:
     * 1. El contestador selecciona una resposta d’enquesta.
     * 2. El sistema genera un fitxer (CSV).
     * 3. El contestador desa el fitxer.
     * 
     * Errors possibles:
     * 2a) Si no hi ha respostes, es mostra un missatge.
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
        Enquesta enquesta = obtenirEnquesta(codiEnquesta);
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

        // Capçalera: Pregunta 1, Pregunta 2, ...
        StringBuilder header = new StringBuilder("Contestador");
        for (int i = 0; i < enquesta.getPreguntes().size(); i++) {
            header.append(",Pregunta ").append(i + 1);
        }
        lines.add(header.toString());

        // Dades de la resposta
        StringBuilder sb = new StringBuilder();
        sb.append(contestador.getNom());
        for (RespostaAPregunta resp : respostaTrobada.getRespostes()) {
            sb.append(",");
            sb.append(formatRespostaCSV(resp));
        }
        lines.add(sb.toString());

        java.nio.file.Path path = java.nio.file.Paths.get(rutaFitxer);
        java.nio.file.Files.write(path, lines);
    }

    /**
     * Importa respostes a una enquesta existent des d'un fitxer CSV (CU19).
     * 
     * Cas d'ús CU19 – Importar respostes
     * Actor: Contestador i Administrador
     * Comportament:
     * 1. L'actor selecciona "Importar respostes" per a una enquesta existent.
     * 2. Carrega un fitxer amb dades de respostes (format complet).
     * 3. El sistema valida i desa les respostes.
     * 
     * Errors possibles:
     * 3a) Si el fitxer no té el format correcte o no coincideix amb l'enquesta, es
     * mostra un error.
     *
     * @param codiEnquesta Codi de l'enquesta
     * @param pathFitxer   Ruta del fitxer CSV
     * @throws IOException              si hi ha error de lectura
     * @throws IllegalArgumentException si l'enquesta no existeix o el format és
     *                                  incorrecte
     */
    public void importarRespostesCSV(int codiEnquesta, String pathFitxer) throws IOException {
        Enquesta enquesta = enquestes.get(codiEnquesta);
        if (enquesta == null) {
            throw new IllegalArgumentException("L'enquesta amb codi " + codiEnquesta + " no existeix");
        }

        try (BufferedReader br = new BufferedReader(new FileReader(pathFitxer))) {
            String linia = br.readLine();
            if (linia == null)
                throw new IllegalArgumentException("El fitxer està buit");

            String csvSplit = ",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)";

            // 1. Validar capçalera (ignorem contingut, només validem format bàsic)
            String[] partsEnquesta = linia.split(csvSplit);
            if (partsEnquesta.length < 4)
                throw new IllegalArgumentException("Format capçalera incorrecte");

            // 2. Processar preguntes i respostes
            List<Pregunta> preguntesEnquesta = enquesta.getPreguntes();
            int indexPregunta = 0;
            boolean llegintRespostes = false;

            while ((linia = br.readLine()) != null) {
                if (linia.trim().isEmpty())
                    continue;

                String[] parts = linia.split(csvSplit);
                String primerCamp = netejarCsv(parts[0]);

                if (esTipusPregunta(primerCamp)) {
                    if (llegintRespostes) {
                        throw new IllegalArgumentException("Format incorrecte: Pregunta trobada després de respostes");
                    }
                    if (indexPregunta >= preguntesEnquesta.size()) {
                        throw new IllegalArgumentException("El fitxer conté més preguntes que l'enquesta original");
                    }
                    // Avancem índex de pregunta per validar que el nombre coincideix
                    indexPregunta++;
                } else {
                    if (!llegintRespostes) {
                        if (indexPregunta != preguntesEnquesta.size()) {
                            throw new IllegalArgumentException(
                                    "El fitxer no conté el mateix nombre de preguntes que l'enquesta (" + indexPregunta
                                            + " vs " + preguntesEnquesta.size() + ")");
                        }
                        llegintRespostes = true;
                    }
                    parsejarIAfegirResposta(enquesta, parts);
                }
            }

            // Si no hi ha respostes, validem que almenys les preguntes coincidien
            if (!llegintRespostes && indexPregunta != preguntesEnquesta.size()) {
                throw new IllegalArgumentException("El fitxer no conté totes les preguntes de l'enquesta");
            }
        }
    }

    private String netejarCsv(String camp) {
        String net = camp.trim();
        if (net.startsWith("\"") && net.endsWith("\"")) {
            return net.substring(1, net.length() - 1).replace("\"\"", "\"");
        }
        return net;
    }

    private void parsejarIAfegirResposta(Enquesta enquesta, String[] parts) {
        String idContestador = netejarCsv(parts[0]);
        Contestador contestador = ctrlUsuari.obtenirContestador(idContestador);

        if (contestador == null) {
            try {
                contestador = crearContestador(idContestador, idContestador, idContestador, "1234");
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("Error creant contestador " + idContestador + ": " + e.getMessage());
            }
        }

        List<Pregunta> preguntes = enquesta.getPreguntes();

        List<RespostaAPregunta> respostes = new ArrayList<>();
        for (int i = 0; i < preguntes.size(); i++) {
            if (i + 1 >= parts.length) {
                throw new IllegalArgumentException("Falten respostes per a l'usuari " + idContestador);
            }

            Pregunta p = preguntes.get(i);
            String valorRaw = netejarCsv(parts[i + 1]);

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
                    int idx = Integer.parseInt(valorRaw);
                    r = new RespostaUnicaOrdenada(idx, puo.getNumOpcions());
                } else if (p instanceof PreguntaUnicaNoOrdenada) {
                    int idx = Integer.parseInt(valorRaw);
                    r = new RespostaUnicaNoOrdenada(idx);
                } else if (p instanceof PreguntaConjuntsNoOrdenada) {
                    PreguntaConjuntsNoOrdenada pcno = (PreguntaConjuntsNoOrdenada) p;
                    List<Integer> indices = new ArrayList<>();
                    if (!valorRaw.isEmpty()) {
                        String[] idxs = valorRaw.split("[;,]");
                        for (String idxStr : idxs) {
                            if (!idxStr.trim().isEmpty()) {
                                indices.add(Integer.parseInt(idxStr.trim()));
                            }
                        }
                    }
                    r = new RespostaConjuntsNoOrdenada(indices, pcno.getNumOpcions());
                }
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException(
                        "Format numèric incorrecte a la resposta de " + idContestador + ": " + valorRaw);
            }
            respostes.add(r);
        }

        afegirRespostaAEnquesta(enquesta.getCodiEnquesta(), idContestador, respostes);
    }
}
