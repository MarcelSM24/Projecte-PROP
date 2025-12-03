package gestio.enquestes.domini.controladors;

import gestio.enquestes.domini.models.*;
import gestio.enquestes.domini.models.clustering.Cluster;
import gestio.enquestes.domini.models.clustering.Clustering;
import gestio.enquestes.domini.models.clustering.distancies.TipusDistancia;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Collections;
import java.util.ArrayList;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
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
    private CtrlClustering ctrlClustering; /** Controlador de clustering */

    // Models de dades
    private Map<Integer, Enquesta> enquestes; /** Map d'enquestes */
    private Map<String, Categoria> categories; /** Map de categories */
    private Map<String, Administrador> administradors; /** Map d'administradors */
    private Map<String, Contestador> contestadors; /** Map de contestadors */

    /**
     * Constructor que inicialitza el controlador de domini.
     */
    public CtrlDomini() {
        this.ctrlClustering = new CtrlClustering();
        this.enquestes = new HashMap<>();
        this.categories = new HashMap<>();
        this.administradors = new HashMap<>();
        this.contestadors = new HashMap<>();
    }

    // ==================== GESTIÓ D'ENQUESTES ====================

    /**
     * Crea una nova enquesta.
     *
     * @param titol      Títol de l'enquesta
     * @param descripcio Descripció de l'enquesta
     * @param nomCategoria Nom de la categoria
     * @param creador    Nom del creador (ha de ser un administrador existent)
     * @return El codi de l'enquesta creada
     * @throws IllegalArgumentException si la categoria no existeix o el creador no és un administrador
     */
    public int crearEnquesta(String titol, String descripcio, String nomCategoria, String creador) {
        Categoria categoria = obtenirCategoria(nomCategoria);
        if (categoria == null) {
            throw new IllegalArgumentException("La categoria '" + nomCategoria + "' no existeix");
        }

        Administrador admin = administradors.get(creador);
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
     * Elimina una enquesta.
     *
     * @param codiEnquesta Codi de l'enquesta a eliminar
     * @throws IllegalArgumentException si l'enquesta no existeix o té respostes associades
     */
    public void eliminarEnquesta(int codiEnquesta) {
        Enquesta enquesta = enquestes.get(codiEnquesta);
        if (enquesta == null) {
            throw new IllegalArgumentException("L'enquesta amb codi " + codiEnquesta + " no existeix");
        }

        // CU16 - Eliminar enquesta amb respostes associades
        // No validem que no tingui respostes, simplement l'eliminem
        enquestes.remove(codiEnquesta);

        // Actualitzar estadístiques de l'administrador
        Administrador admin = administradors.get(enquesta.getCreador());
        if (admin != null) {
            admin.decrementarEnquestesActives();
        }
    }

    /**
     * Afegeix una pregunta numèrica a una enquesta.
     *
     * @param codiEnquesta Codi de l'enquesta
     * @param enunciat Enunciat de la pregunta
     * @param min Valor mínim
     * @param max Valor màxim
     * @throws IllegalArgumentException si l'enquesta no existeix
     */
    public void afegirPreguntaNumerica(int codiEnquesta, String enunciat, int min, int max) {
        Enquesta enquesta = enquestes.get(codiEnquesta);
        if (enquesta == null) {
            throw new IllegalArgumentException("L'enquesta amb codi " + codiEnquesta + " no existeix");
        }
        enquesta.validarEditable();
        Pregunta pregunta = new PreguntaNumerica(enunciat, enquesta, min, max);
        enquesta.afegirPregunta(pregunta);
    }

    /**
     * Afegeix una pregunta única ordenada a una enquesta.
     *
     * @param codiEnquesta Codi de l'enquesta
     * @param enunciat Enunciat de la pregunta
     * @param opcions Llista d'opcions
     * @throws IllegalArgumentException si l'enquesta no existeix
     */
    public void afegirPreguntaUnicaOrdenada(int codiEnquesta, String enunciat, List<String> opcions) {
        Enquesta enquesta = enquestes.get(codiEnquesta);
        if (enquesta == null) {
            throw new IllegalArgumentException("L'enquesta amb codi " + codiEnquesta + " no existeix");
        }
        enquesta.validarEditable();
        Pregunta pregunta = new PreguntaUnicaOrdenada(enunciat, enquesta, opcions);
        enquesta.afegirPregunta(pregunta);
    }

    /**
     * Afegeix una pregunta única no ordenada a una enquesta.
     *
     * @param codiEnquesta Codi de l'enquesta
     * @param enunciat Enunciat de la pregunta
     * @param opcions Llista d'opcions
     * @throws IllegalArgumentException si l'enquesta no existeix
     */
    public void afegirPreguntaUnicaNoOrdenada(int codiEnquesta, String enunciat, List<String> opcions) {
        Enquesta enquesta = enquestes.get(codiEnquesta);
        if (enquesta == null) {
            throw new IllegalArgumentException("L'enquesta amb codi " + codiEnquesta + " no existeix");
        }
        enquesta.validarEditable();
        Pregunta pregunta = new PreguntaUnicaNoOrdenada(enunciat, enquesta, opcions);
        enquesta.afegirPregunta(pregunta);
    }

    /**
     * Afegeix una pregunta de conjunts no ordenada a una enquesta.
     *
     * @param codiEnquesta Codi de l'enquesta
     * @param enunciat Enunciat de la pregunta
     * @param opcions Llista d'opcions
     * @throws IllegalArgumentException si l'enquesta no existeix
     */
    public void afegirPreguntaConjuntsNoOrdenada(int codiEnquesta, String enunciat, List<String> opcions) {
        Enquesta enquesta = enquestes.get(codiEnquesta);
        if (enquesta == null) {
            throw new IllegalArgumentException("L'enquesta amb codi " + codiEnquesta + " no existeix");
        }
        enquesta.validarEditable();
        Pregunta pregunta = new PreguntaConjuntsNoOrdenada(enunciat, enquesta, opcions);
        enquesta.afegirPregunta(pregunta);
    }

    /**
     * Afegeix una pregunta de text lliure a una enquesta.
     *
     * @param codiEnquesta Codi de l'enquesta
     * @param enunciat Enunciat de la pregunta
     * @throws IllegalArgumentException si l'enquesta no existeix
     */
    public void afegirPreguntaLliure(int codiEnquesta, String enunciat) {
        Enquesta enquesta = enquestes.get(codiEnquesta);
        if (enquesta == null) {
            throw new IllegalArgumentException("L'enquesta amb codi " + codiEnquesta + " no existeix");
        }
        enquesta.validarEditable();
        Pregunta pregunta = new PreguntaLliure(enunciat, enquesta);
        enquesta.afegirPregunta(pregunta);
    }

    /**
     * Elimina una pregunta d'una enquesta.
     *
     * @param codiEnquesta Codi de l'enquesta
     * @param indexPregunta Índex de la pregunta a eliminar (0-based)
     * @throws IllegalArgumentException si l'enquesta no existeix o no es pot editar
     * @throws IndexOutOfBoundsException si l'índex és invàlid
     */
    public void eliminarPregunta(int codiEnquesta, int indexPregunta) {
        Enquesta enquesta = enquestes.get(codiEnquesta);
        if (enquesta == null) {
            throw new IllegalArgumentException("L'enquesta amb codi " + codiEnquesta + " no existeix");
        }
        enquesta.validarEditable();
        enquesta.eliminarPregunta(indexPregunta);
    }

    /**
     * Modifica l'enunciat d'una pregunta.
     *
     * @param codiEnquesta Codi de l'enquesta
     * @param indexPregunta Índex de la pregunta (0-based)
     * @param nouEnunciat Nou enunciat
     */
    public void modificarPreguntaEnunciat(int codiEnquesta, int indexPregunta, String nouEnunciat) {
        Enquesta enquesta = enquestes.get(codiEnquesta);
        if (enquesta == null) {
            throw new IllegalArgumentException("L'enquesta amb codi " + codiEnquesta + " no existeix");
        }
        enquesta.validarEditable();
        
        Pregunta p = enquesta.getPreguntes().get(indexPregunta);
        
        Pregunta novaPregunta;
        if (p instanceof PreguntaNumerica) {
            PreguntaNumerica pn = (PreguntaNumerica) p;
            novaPregunta = new PreguntaNumerica(nouEnunciat, enquesta, pn.getValorMin(), pn.getValorMax());
        } else if (p instanceof PreguntaUnicaOrdenada) {
            PreguntaUnicaOrdenada po = (PreguntaUnicaOrdenada) p;
            novaPregunta = new PreguntaUnicaOrdenada(nouEnunciat, enquesta, new ArrayList<>(po.getOpcions()));
        } else if (p instanceof PreguntaUnicaNoOrdenada) {
            PreguntaUnicaNoOrdenada pno = (PreguntaUnicaNoOrdenada) p;
            novaPregunta = new PreguntaUnicaNoOrdenada(nouEnunciat, enquesta, new ArrayList<>(pno.getOpcions()));
        } else if (p instanceof PreguntaConjuntsNoOrdenada) {
            PreguntaConjuntsNoOrdenada pc = (PreguntaConjuntsNoOrdenada) p;
            novaPregunta = new PreguntaConjuntsNoOrdenada(nouEnunciat, enquesta, new ArrayList<>(pc.getOpcions()));
        } else if (p instanceof PreguntaLliure) {
            novaPregunta = new PreguntaLliure(nouEnunciat, enquesta);
        } else {
            throw new IllegalStateException("Tipus de pregunta desconegut");
        }
        
        enquesta.actualitzarPregunta(indexPregunta, novaPregunta);
    }

    /**
     * Modifica els límits d'una pregunta numèrica.
     */
    public void modificarPreguntaNumerica(int codiEnquesta, int indexPregunta, int min, int max) {
        Enquesta enquesta = enquestes.get(codiEnquesta);
        if (enquesta == null) throw new IllegalArgumentException("Enquesta no trobada");
        enquesta.validarEditable();
        
        Pregunta p = enquesta.getPreguntes().get(indexPregunta);
        if (!(p instanceof PreguntaNumerica)) {
            throw new IllegalArgumentException("La pregunta no és numèrica");
        }
        
        PreguntaNumerica nova = new PreguntaNumerica(p.getEnunciatPregunta(), enquesta, min, max);
        enquesta.actualitzarPregunta(indexPregunta, nova);
    }

    /**
     * Modifica les opcions d'una pregunta de tipus opcions.
     */
    public void modificarPreguntaOpcions(int codiEnquesta, int indexPregunta, List<String> novesOpcions) {
        Enquesta enquesta = enquestes.get(codiEnquesta);
        if (enquesta == null) throw new IllegalArgumentException("Enquesta no trobada");
        enquesta.validarEditable();
        
        Pregunta p = enquesta.getPreguntes().get(indexPregunta);
        Pregunta nova;
        
        if (p instanceof PreguntaUnicaOrdenada) {
            nova = new PreguntaUnicaOrdenada(p.getEnunciatPregunta(), enquesta, novesOpcions);
        } else if (p instanceof PreguntaUnicaNoOrdenada) {
            nova = new PreguntaUnicaNoOrdenada(p.getEnunciatPregunta(), enquesta, novesOpcions);
        } else if (p instanceof PreguntaConjuntsNoOrdenada) {
            nova = new PreguntaConjuntsNoOrdenada(p.getEnunciatPregunta(), enquesta, novesOpcions);
        } else {
            throw new IllegalArgumentException("La pregunta no té opcions modificables");
        }
        
        enquesta.actualitzarPregunta(indexPregunta, nova);
    }

    // ==================== GESTIÓ DE CATEGORIES ====================

    /**
     * Crea una nova categoria.
     *
     * @param nom         Nom de la categoria
     * @param descripcio  Descripció de la categoria (opcional)
     * @return La categoria creada
     * @throws IllegalArgumentException si la categoria ja existeix
     */
    public Categoria crearCategoria(String nom, String descripcio) {
        if (categories.containsKey(nom.toLowerCase())) {
            throw new IllegalArgumentException("La categoria '" + nom + "' ja existeix");
        }

        Categoria categoria = new Categoria(nom, descripcio);
        categories.put(nom.toLowerCase(), categoria);
        return categoria;
    }

    /**
     * Crea una categoria només amb el nom.
     *
     * @param nom Nom de la categoria
     * @return La categoria creada
     */
    public Categoria crearCategoria(String nom) {
        return crearCategoria(nom, "");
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
     * Actualitza una categoria existent.
     * CU08 - Modificar categoria d'enquesta
     *
     * @param nomActual Nom actual de la categoria
     * @param nouNom Nou nom de la categoria (pot ser igual a l'actual)
     * @param novaDescripcio Nova descripció (opcional)
     * @return La categoria actualitzada
     * @throws IllegalArgumentException si la categoria no existeix o el nou nom ja existeix
     */
    public Categoria actualitzarCategoria(String nomActual, String nouNom, String novaDescripcio) {
        if (nomActual == null || nomActual.isBlank()) {
            throw new IllegalArgumentException("El nom actual de la categoria és obligatori");
        }

        Categoria categoria = categories.get(nomActual.toLowerCase());
        if (categoria == null) {
            throw new IllegalArgumentException("La categoria '" + nomActual + "' no existeix");
        }

        // Comprovar si el nou nom és diferent i si ja existeix
        boolean nomCanvia = nouNom != null && !nouNom.trim().equalsIgnoreCase(nomActual);
        if (nomCanvia) {
            if (categories.containsKey(nouNom.toLowerCase())) {
                throw new IllegalArgumentException("Ja existeix una categoria amb el nom '" + nouNom + "'");
            }
            // Actualitzar el nom i reorganitzar el Map
            categories.remove(nomActual.toLowerCase());
            categoria.setNom(nouNom);
            categories.put(nouNom.toLowerCase(), categoria);
        }

        // Actualitzar la descripció
        if (novaDescripcio != null) {
            categoria.setDescripcio(novaDescripcio);
        }

        return categoria;
    }

    /**
     * Elimina una categoria.
     * CU09 - Eliminar categoria d'enquesta
     *
     * @param nom Nom de la categoria a eliminar
     * @throws IllegalArgumentException si la categoria no existeix o té enquestes associades
     */
    public void eliminarCategoria(String nom) {
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("El nom de la categoria és obligatori");
        }

        Categoria categoria = categories.get(nom.toLowerCase());
        if (categoria == null) {
            throw new IllegalArgumentException("La categoria '" + nom + "' no existeix");
        }

        // Comprovar si té enquestes associades
        if (teEnquestesAssociades(nom)) {
            throw new IllegalArgumentException(
                "La categoria '" + nom + "' té enquestes associades i no es pot eliminar");
        }

        categories.remove(nom.toLowerCase());
    }

    /**
     * Comprova si una categoria té enquestes associades.
     *
     * @param nomCategoria Nom de la categoria
     * @return true si té enquestes associades, false altrament
     */
    private boolean teEnquestesAssociades(String nomCategoria) {
        for (Enquesta enquesta : enquestes.values()) {
            if (enquesta.getCategoria().getNom().equalsIgnoreCase(nomCategoria)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Filtra enquestes segons diferents criteris opcionals.
     * CU13 - Consultar enquestes amb filtres
     *
     * @param nomCategoria Nom de la categoria (opcional, pot ser null)
     * @param estat Estat de l'enquesta (opcional, pot ser null)
     * @param creador Email del creador (opcional, pot ser null)
     * @return Llista d'enquestes que compleixen els criteris
     */
    public List<Enquesta> filtrarEnquestes(String nomCategoria, TipusEstat estat, String creador) {
        List<Enquesta> resultat = new ArrayList<>();
        
        for (Enquesta enquesta : enquestes.values()) {
            boolean compleixFiltres = true;
            
            // Filtre per categoria
            if (nomCategoria != null && !nomCategoria.isBlank()) {
                if (!enquesta.getCategoria().getNom().equalsIgnoreCase(nomCategoria)) {
                    compleixFiltres = false;
                }
            }
            
            // Filtre per estat
            if (estat != null) {
                if (enquesta.getEstat() != estat) {
                    compleixFiltres = false;
                }
            }
            
            // Filtre per creador
            if (creador != null && !creador.isBlank()) {
                if (!enquesta.getCreador().equalsIgnoreCase(creador)) {
                    compleixFiltres = false;
                }
            }
            
            if (compleixFiltres) {
                resultat.add(enquesta);
            }
        }
        
        return resultat;
    }

    /**
     * Modifica les metadades d'una enquesta existent.
     * CU14 - Modificar enquesta
     *
     * @param codiEnquesta Codi de l'enquesta a modificar
     * @param nouTitol Nou títol (opcional)
     * @param novaDescripcio Nova descripció (opcional)
     * @param nouNomCategoria Nou nom de categoria (opcional)
     * @throws IllegalArgumentException si l'enquesta no existeix o si s'intenten fer canvis no permesos
     */
    public void modificarEnquesta(int codiEnquesta, String nouTitol, String novaDescripcio, String nouNomCategoria) {
        Enquesta enquesta = enquestes.get(codiEnquesta);
        if (enquesta == null) {
            throw new IllegalArgumentException("L'enquesta amb codi " + codiEnquesta + " no existeix");
        }

        // Obtenir nova categoria si s'ha especificat
        Categoria novaCategoria = null;
        if (nouNomCategoria != null && !nouNomCategoria.isBlank()) {
            novaCategoria = categories.get(nouNomCategoria.toLowerCase());
            if (novaCategoria == null) {
                throw new IllegalArgumentException("La categoria '" + nouNomCategoria + "' no existeix");
            }
        }

        // Utilitzar el mètode d'Enquesta que ja valida si té respostes
        enquesta.actualitzarMetadades(nouTitol, novaDescripcio, novaCategoria);
    }

    /**
     * Clona una enquesta existent creant una còpia amb un nou títol.
     * CU15 - Clonar enquesta
     *
     * @param codiEnquesta Codi de l'enquesta a clonar
     * @param nouTitol Títol per a la nova enquesta
     * @param emailCreador Email del creador de la nova enquesta
     * @return Codi de la nova enquesta creada
     * @throws IllegalArgumentException si l'enquesta no existeix o el creador no és vàlid
     */
    public int clonarEnquesta(int codiEnquesta, String nouTitol, String emailCreador) {
        Enquesta enquestaOrigen = enquestes.get(codiEnquesta);
        if (enquestaOrigen == null) {
            throw new IllegalArgumentException("L'enquesta amb codi " + codiEnquesta + " no existeix");
        }

        Administrador admin = administradors.get(emailCreador);
        if (admin == null) {
            throw new IllegalArgumentException("El creador '" + emailCreador + "' no és un administrador vàlid");
        }

        // Crear nova enquesta amb les mateixes dades
        Enquesta novaEnquesta = new Enquesta(
            nouTitol,
            enquestaOrigen.getDescripcio(),
            enquestaOrigen.getCategoria(),
            emailCreador
        );

        // Copiar totes les preguntes (però NO les respostes)
        for (Pregunta preguntaOrigen : enquestaOrigen.getPreguntes()) {
            Pregunta novaPregunta = clonarPregunta(preguntaOrigen, novaEnquesta);
            novaEnquesta.afegirPregunta(novaPregunta);
        }

        // Afegir la nova enquesta al sistema
        enquestes.put(novaEnquesta.getCodiEnquesta(), novaEnquesta);
        
        // Actualitzar estadístiques de l'administrador
        admin.afegirEnquesta(novaEnquesta);
        admin.incrementarEnquestesCreades();
        admin.incrementarEnquestesActives();

        return novaEnquesta.getCodiEnquesta();
    }

    /**
     * Clona una pregunta per a una nova enquesta.
     *
     * @param preguntaOrigen Pregunta a clonar
     * @param novaEnquesta Enquesta de destí
     * @return Nova pregunta clonada
     */
    private Pregunta clonarPregunta(Pregunta preguntaOrigen, Enquesta novaEnquesta) {
        String enunciat = preguntaOrigen.getEnunciatPregunta();
        
        if (preguntaOrigen instanceof PreguntaNumerica) {
            PreguntaNumerica pNum = (PreguntaNumerica) preguntaOrigen;
            return new PreguntaNumerica(enunciat, novaEnquesta, pNum.getValorMin(), pNum.getValorMax());
            
        } else if (preguntaOrigen instanceof PreguntaUnicaOrdenada) {
            PreguntaUnicaOrdenada pOrd = (PreguntaUnicaOrdenada) preguntaOrigen;
            return new PreguntaUnicaOrdenada(enunciat, novaEnquesta, new ArrayList<>(pOrd.getOpcions()));
            
        } else if (preguntaOrigen instanceof PreguntaUnicaNoOrdenada) {
            PreguntaUnicaNoOrdenada pNoOrd = (PreguntaUnicaNoOrdenada) preguntaOrigen;
            return new PreguntaUnicaNoOrdenada(enunciat, novaEnquesta, new ArrayList<>(pNoOrd.getOpcions()));
            
        } else if (preguntaOrigen instanceof PreguntaConjuntsNoOrdenada) {
            PreguntaConjuntsNoOrdenada pMult = (PreguntaConjuntsNoOrdenada) preguntaOrigen;
            return new PreguntaConjuntsNoOrdenada(enunciat, novaEnquesta, new ArrayList<>(pMult.getOpcions()));
            
        } else if (preguntaOrigen instanceof PreguntaLliure) {
            return new PreguntaLliure(enunciat, novaEnquesta);
            
        } else {
            throw new IllegalArgumentException("Tipus de pregunta desconegut: " + preguntaOrigen.getClass().getName());
        }
    }

    /**
     * Importa una enquesta des d'un fitxer CSV.
     * CU11 - Importar enquesta
     *
     * @param rutaFitxer Ruta del fitxer CSV
     * @return Codi de l'enquesta creada
     * @throws IOException si hi ha errors llegint el fitxer
     * @throws IllegalArgumentException si el format del fitxer és incorrecte
     */
    public int importarEnquestaCSV(String rutaFitxer) throws IOException {
        try (BufferedReader br = new BufferedReader(new FileReader(rutaFitxer))) {
            String linia;
            int numLinia = 0;

            // Línia 1: Metadades (Nom, Descripció, categoria, creador)
            linia = br.readLine();
            if (linia == null || linia.trim().isEmpty()) {
                throw new IllegalArgumentException("El fitxer està buit");
            }
            numLinia++;
            
            String[] metadades = linia.split(",", 4);
            if (metadades.length < 4) {
                throw new IllegalArgumentException(
                    "Format de metadades incorrecte. Format esperat: Nom, Descripció, categoria, creador");
            }
            
            String titol = metadades[0].trim();
            String descripcio = metadades[1].trim();
            String nomCategoria = metadades[2].trim();
            String emailCreador = metadades[3].trim();

            // Crear categoria si no existeix
            if (obtenirCategoria(nomCategoria) == null) {
                crearCategoria(nomCategoria);
            }

            // Crear administrador si no existeix
            if (obtenirAdministrador(emailCreador) == null) {
                String nom = emailCreador.contains("@") ? emailCreador.split("@")[0] : emailCreador;
                crearAdministrador(nom, nom, emailCreador, "password", "admin");
            }

            int codiEnquesta = crearEnquesta(titol, descripcio, nomCategoria, emailCreador);
            Enquesta enquesta = obtenirEnquesta(codiEnquesta);

            // Llegir preguntes
            while ((linia = br.readLine()) != null) {
                numLinia++;
                if (linia.trim().isEmpty()) continue;

                String[] parts = linia.split(",", 3);
                if (parts.length < 2) continue;

                String tipusPreg = parts[0].trim().toUpperCase();
                String enunciat = parts[1].trim();
                String tercerCamp = (parts.length > 2) ? parts[2].trim() : "";

                // Si no és un tipus de pregunta vàlid, hem acabat les preguntes
                if (!tipusPreg.equals("NUMERICA") && !tipusPreg.equals("ORDENADA") &&
                    !tipusPreg.equals("NO_ORDENADA") && !tipusPreg.equals("MULTIPLE") &&
                    !tipusPreg.equals("LLIURE")) {
                    // Aquesta línia és una resposta, cal processar-la més tard
                    processarLiniaRespostaCU11(linia, enquesta);
                    break;
                }

                // Afegir pregunta segons el tipus
                afegirPreguntaDesdeCSV(codiEnquesta, tipusPreg, enunciat, tercerCamp);
            }

            // Llegir respostes
            while ((linia = br.readLine()) != null) {
                numLinia++;
                if (linia.trim().isEmpty()) continue;
                processarLiniaRespostaCU11(linia, enquesta);
            }

            return codiEnquesta;
        }
    }

    /**
     * Afegeix una pregunta des de dades CSV.
     */
    private void afegirPreguntaDesdeCSV(int codiEnquesta, String tipus, String enunciat, String dades) {
        switch (tipus) {
            case "NUMERICA":
                int min = 0, max = 100;
                if (!dades.isEmpty()) {
                    String[] minMax = dades.contains("-") ? dades.split("-") : dades.split(",");
                    if (minMax.length == 2) {
                        min = Integer.parseInt(minMax[0].trim());
                        max = Integer.parseInt(minMax[1].trim());
                    }
                }
                afegirPreguntaNumerica(codiEnquesta, enunciat, min, max);
                break;

            case "ORDENADA":
                List<String> opcionsOrd = parsejarOpcions(dades);
                afegirPreguntaUnicaOrdenada(codiEnquesta, enunciat, opcionsOrd);
                break;

            case "NO_ORDENADA":
                List<String> opcionsNoOrd = parsejarOpcions(dades);
                afegirPreguntaUnicaNoOrdenada(codiEnquesta, enunciat, opcionsNoOrd);
                break;

            case "MULTIPLE":
                List<String> opcionsMult = parsejarOpcions(dades);
                afegirPreguntaConjuntsNoOrdenada(codiEnquesta, enunciat, opcionsMult);
                break;

            case "LLIURE":
                afegirPreguntaLliure(codiEnquesta, enunciat);
                break;

            default:
                throw new IllegalArgumentException("Tipus de pregunta desconegut: " + tipus);
        }
    }

    /**
     * Parseja opcions d'una pregunta des de CSV.
     */
    private List<String> parsejarOpcions(String dades) {
        List<String> opcions = new ArrayList<>();
        if (!dades.isEmpty()) {
            String[] parts = dades.contains(";") ? dades.split(";") : dades.split(",");
            for (String part : parts) {
                opcions.add(part.trim());
            }
        }
        return opcions;
    }

    /**
     * Processa una línia de resposta del CSV.
     */
    private void processarLiniaRespostaCU11(String linia, Enquesta enquesta) {
        String[] parts = linia.split(",");
        if (parts.length < 1) return;

        String nomContestador = parts[0].trim();
        List<Pregunta> preguntes = enquesta.getPreguntes();
        
        if (parts.length < 1 + preguntes.size()) {
            throw new IllegalArgumentException(
                "La resposta de '" + nomContestador + "' no té el nombre correcte de valors");
        }

        // Crear contestador si no existeix
        String emailContestador = nomContestador.contains("@") ? 
            nomContestador : nomContestador + "@example.com";
        if (obtenirContestador(emailContestador) == null) {
            crearContestador(nomContestador, nomContestador, emailContestador, "password");
        }

        // Crear respostes
        List<Map<String, Object>> dadesRespostes = new ArrayList<>();
        for (int i = 0; i < preguntes.size(); i++) {
            String valorStr = parts[i + 1].trim();
            Pregunta pregunta = preguntes.get(i);
            Map<String, Object> dadesResposta = new HashMap<>();

            if (pregunta instanceof PreguntaNumerica) {
                PreguntaNumerica pNum = (PreguntaNumerica) pregunta;
                dadesResposta.put("tipus", "PreguntaNumerica");
                dadesResposta.put("valor", Integer.parseInt(valorStr));
                dadesResposta.put("valorMax", pNum.getValorMax());
                dadesResposta.put("valorMin", pNum.getValorMin());
                
            } else if (pregunta instanceof PreguntaUnicaOrdenada) {
                PreguntaUnicaOrdenada pOrd = (PreguntaUnicaOrdenada) pregunta;
                dadesResposta.put("tipus", "PreguntaUnicaOrdenada");
                dadesResposta.put("index", Integer.parseInt(valorStr));
                dadesResposta.put("numOpcions", pOrd.getNumOpcions());
                
            } else if (pregunta instanceof PreguntaUnicaNoOrdenada) {
                dadesResposta.put("tipus", "PreguntaUnicaNoOrdenada");
                dadesResposta.put("index", Integer.parseInt(valorStr));
                
            } else if (pregunta instanceof PreguntaConjuntsNoOrdenada) {
                PreguntaConjuntsNoOrdenada pMult = (PreguntaConjuntsNoOrdenada) pregunta;
                dadesResposta.put("tipus", "PreguntaConjuntsNoOrdenada");
                String[] indicesStr = valorStr.contains(";") ? valorStr.split(";") : valorStr.split(",");
                List<Integer> indices = new ArrayList<>();
                for (String idx : indicesStr) {
                    indices.add(Integer.parseInt(idx.trim()));
                }
                dadesResposta.put("indices", indices);
                dadesResposta.put("numOpcions", pMult.getNumOpcions());
                
            } else if (pregunta instanceof PreguntaLliure) {
                dadesResposta.put("tipus", "PreguntaLliure");
                dadesResposta.put("text", valorStr);
            }

            dadesRespostes.add(dadesResposta);
        }

        afegirRespostaAEnquestaAmbDades(enquesta.getCodiEnquesta(), emailContestador, dadesRespostes);
    }

    /**
     * Exporta una enquesta a un fitxer CSV.
     * CU12 - Exportar enquesta
     *
     * @param codiEnquesta Codi de l'enquesta a exportar
     * @param rutaFitxer Ruta del fitxer CSV de destí
     * @throws IOException si hi ha errors escrivint el fitxer
     * @throws IllegalArgumentException si l'enquesta no existeix
     */
    public void exportarEnquestaCSV(int codiEnquesta, String rutaFitxer) throws IOException {
        Enquesta enquesta = enquestes.get(codiEnquesta);
        if (enquesta == null) {
            throw new IllegalArgumentException("L'enquesta amb codi " + codiEnquesta + " no existeix");
        }

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(rutaFitxer))) {
            // Línia 1: Metadades
            bw.write(String.format("%s,%s,%s,%s",
                enquesta.getTitol(),
                enquesta.getDescripcio(),
                enquesta.getCategoria().getNom(),
                enquesta.getCreador()));
            bw.newLine();

            // Preguntes
            for (Pregunta pregunta : enquesta.getPreguntes()) {
                String linia = generarLiniaCSVPregunta(pregunta);
                bw.write(linia);
                bw.newLine();
            }

            // Respostes
            for (RespostaAEnquesta resposta : enquesta.getRespostes()) {
                String linia = generarLiniaCSVResposta(resposta, enquesta);
                bw.write(linia);
                bw.newLine();
            }
        }
    }

    /**
     * Exporta els resultats d'una enquesta a un fitxer CSV.
     * CU17 - Exportar resultats
     *
     * @param codiEnquesta Codi de l'enquesta a exportar
     * @param rutaFitxer Ruta del fitxer CSV de destí
     * @throws IOException si hi ha errors escrivint el fitxer
     * @throws IllegalArgumentException si l'enquesta no existeix o no té respostes
     */
    public void exportarResultats(int codiEnquesta, String rutaFitxer) throws IOException {
        Enquesta enquesta = enquestes.get(codiEnquesta);
        if (enquesta == null) {
            throw new IllegalArgumentException("L'enquesta amb codi " + codiEnquesta + " no existeix");
        }

        if (enquesta.getNumRespostes() == 0) {
            throw new IllegalArgumentException("L'enquesta no té respostes per exportar");
        }

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(rutaFitxer))) {
            // Capçalera
            StringBuilder header = new StringBuilder("Contestador");
            for (Pregunta p : enquesta.getPreguntes()) {
                header.append(",").append(p.getEnunciatPregunta());
            }
            bw.write(header.toString());
            bw.newLine();

            // Respostes
            for (RespostaAEnquesta resposta : enquesta.getRespostes()) {
                String linia = generarLiniaCSVResposta(resposta, enquesta);
                bw.write(linia);
                bw.newLine();
            }
        }
    }

    /**
     * Genera una línia CSV per a una pregunta.
     */
    private String generarLiniaCSVPregunta(Pregunta pregunta) {
        StringBuilder sb = new StringBuilder();

        if (pregunta instanceof PreguntaNumerica) {
            PreguntaNumerica pNum = (PreguntaNumerica) pregunta;
            sb.append("NUMERICA,");
            sb.append(pregunta.getEnunciatPregunta()).append(",");
            sb.append(pNum.getValorMin()).append("-").append(pNum.getValorMax());
            
        } else if (pregunta instanceof PreguntaUnicaOrdenada) {
            PreguntaUnicaOrdenada pOrd = (PreguntaUnicaOrdenada) pregunta;
            sb.append("ORDENADA,");
            sb.append(pregunta.getEnunciatPregunta()).append(",");
            sb.append(String.join(";", pOrd.getOpcions()));
            
        } else if (pregunta instanceof PreguntaUnicaNoOrdenada) {
            PreguntaUnicaNoOrdenada pNoOrd = (PreguntaUnicaNoOrdenada) pregunta;
            sb.append("NO_ORDENADA,");
            sb.append(pregunta.getEnunciatPregunta()).append(",");
            sb.append(String.join(";", pNoOrd.getOpcions()));
            
        } else if (pregunta instanceof PreguntaConjuntsNoOrdenada) {
            PreguntaConjuntsNoOrdenada pMult = (PreguntaConjuntsNoOrdenada) pregunta;
            sb.append("MULTIPLE,");
            sb.append(pregunta.getEnunciatPregunta()).append(",");
            sb.append(String.join(";", pMult.getOpcions()));
            
        } else if (pregunta instanceof PreguntaLliure) {
            sb.append("LLIURE,");
            sb.append(pregunta.getEnunciatPregunta()).append(",");
        }

        return sb.toString();
    }

    /**
     * Genera una línia CSV per a una resposta.
     */
    private String generarLiniaCSVResposta(RespostaAEnquesta resposta, Enquesta enquesta) {
        StringBuilder sb = new StringBuilder();
        sb.append(resposta.getContestador().getNom());

        List<RespostaAPregunta> respostes = resposta.getRespostes();
        List<Pregunta> preguntes = enquesta.getPreguntes();

        for (int i = 0; i < respostes.size(); i++) {
            sb.append(",");
            RespostaAPregunta resp = respostes.get(i);
            Pregunta preg = preguntes.get(i);

            if (resp instanceof RespostaNumerica) {
                RespostaNumerica rNum = (RespostaNumerica) resp;
                sb.append(rNum.getValor());
                
            } else if (resp instanceof RespostaUnicaOrdenada) {
                RespostaUnicaOrdenada rOrd = (RespostaUnicaOrdenada) resp;
                sb.append(rOrd.getIndex());
                
            } else if (resp instanceof RespostaUnicaNoOrdenada) {
                RespostaUnicaNoOrdenada rNoOrd = (RespostaUnicaNoOrdenada) resp;
                sb.append(rNoOrd.getIndex());
                
            } else if (resp instanceof RespostaConjuntsNoOrdenada) {
                RespostaConjuntsNoOrdenada rMult = (RespostaConjuntsNoOrdenada) resp;
                List<Integer> indices = rMult.getIndices();
                for (int j = 0; j < indices.size(); j++) {
                    if (j > 0) sb.append(";");
                    sb.append(indices.get(j));
                }
                
            } else if (resp instanceof RespostaLliure) {
                RespostaLliure rLliure = (RespostaLliure) resp;
                sb.append(rLliure.getText());
            }
        }

        return sb.toString();
    }

    // ==================== GESTIÓ D'USUARIS ====================

    /**
     * Crea un nou administrador.
     *
     * @param idUsuari ID de l'usuari
     * @param nom      Nom de l'usuari
     * @param email    Email de l'usuari
     * @param password Contrasenya de l'usuari
     * @param codiAdmin Codi d'administrador
     * @return L'administrador creat
     * @throws IllegalArgumentException si ja existeix un usuari amb aquest email
     */
    public Administrador crearAdministrador(String idUsuari, String nom, String email, String password, String codiAdmin) {
        if (administradors.containsKey(email) || contestadors.containsKey(email)) {
            throw new IllegalArgumentException("Ja existeix un usuari amb l'email '" + email + "'");
        }

        Administrador admin = new Administrador(idUsuari, nom, email, password, codiAdmin);
        administradors.put(email, admin);
        return admin;
    }

    /**
     * Obté un administrador pel seu email.
     *
     * @param email Email de l'administrador
     * @return L'administrador o null si no existeix
     */
    public Administrador obtenirAdministrador(String email) {
        return administradors.get(email);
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
        if (administradors.containsKey(email) || contestadors.containsKey(email)) {
            throw new IllegalArgumentException("Ja existeix un usuari amb l'email '" + email + "'");
        }

        Contestador contestador = new Contestador(idUsuari, nom, email, password);
        contestadors.put(email, contestador);
        return contestador;
    }

    /**
     * Obté un contestador pel seu email.
     *
     * @param email Email del contestador
     * @return El contestador o null si no existeix
     */
    public Contestador obtenirContestador(String email) {
        return contestadors.get(email);
    }

    /**
     * Obté tots els administradors.
     *
     * @return Llista immutable de tots els administradors
     */
    public List<Administrador> obtenirTotsAdministradors() {
        return Collections.unmodifiableList(new ArrayList<>(administradors.values()));
    }

    /**
     * Obté tots els contestadors.
     *
     * @return Llista immutable de tots els contestadors
     */
    public List<Contestador> obtenirTotsContestadors() {
        return Collections.unmodifiableList(new ArrayList<>(contestadors.values()));
    }

    // ==================== GESTIÓ DE RESPOSTES ====================

    /**
     * Afegeix una resposta a una enquesta.
     *
     * @param codiEnquesta Codi de l'enquesta
     * @param emailContestador Email del contestador
     * @param respostes Llista de respostes a les preguntes
     * @return La resposta a l'enquesta creada
     * @throws IllegalArgumentException si l'enquesta o el contestador no existeixen
     */
    public RespostaAEnquesta afegirRespostaAEnquesta(int codiEnquesta, String emailContestador, List<RespostaAPregunta> respostes) {
        Enquesta enquesta = enquestes.get(codiEnquesta);
        if (enquesta == null) {
            throw new IllegalArgumentException("L'enquesta amb codi " + codiEnquesta + " no existeix");
        }

        Contestador contestador = contestadors.get(emailContestador);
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
     * @param codiEnquesta Codi de l'enquesta
     * @param emailContestador Email del contestador
     * @param dadesRespostes Llista de mapes amb les dades de cada resposta
     *                       Cada mapa ha de contenir:
     *                       - "tipus": String amb el tipus de pregunta ("PreguntaNumerica", "PreguntaUnicaOrdenada", etc.)
     *                       - Per PreguntaNumerica: "valor" (int), "valorMax" (int), "valorMin" (int)
     *                       - Per PreguntaUnicaOrdenada: "index" (int), "numOpcions" (int)
     *                       - Per PreguntaUnicaNoOrdenada: "index" (int)
     *                       - Per PreguntaConjuntsNoOrdenada: "indices" (List<Integer>), "numOpcions" (int)
     *                       - Per PreguntaLliure: "text" (String)
     * @throws IllegalArgumentException si l'enquesta o el contestador no existeixen, o si les dades són invàlides
     */
    public void afegirRespostaAEnquestaAmbDades(int codiEnquesta, String emailContestador, List<Map<String, Object>> dadesRespostes) {
        Enquesta enquesta = enquestes.get(codiEnquesta);
        if (enquesta == null) {
            throw new IllegalArgumentException("L'enquesta amb codi " + codiEnquesta + " no existeix");
        }

        Contestador contestador = contestadors.get(emailContestador);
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
                List<Integer> indices = (List<Integer>) dadesResposta.get("indices");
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
     * @param max Valor màxim
     * @param min Valor mínim
     * @return La resposta creada
     */
    public RespostaAPregunta crearRespostaNumerica(int valor, int max, int min) {
        return new RespostaNumerica(valor, max, min);
    }

    /**
     * Crea una resposta única ordenada.
     *
     * @param index Índex de l'opció seleccionada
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
     * @param indices Llista d'índexs seleccionats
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
     * @param codiEnquesta Codi de l'enquesta a clusteritzar
     * @param k Nombre de clusters
     * @param nomAlgoritme Nom de l'algoritme de clustering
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

        return ctrlClustering.executarClustering(enquesta, k, nomAlgoritme, tipusDistancia);
    }

    /**
     * Executa clustering utilitzant la distància Manhattan per defecte.
     *
     * @param codiEnquesta Codi de l'enquesta a clusteritzar
     * @param k Nombre de clusters
     * @param nomAlgoritme Nom de l'algoritme de clustering
     * @return ID del clustering creat
     */
    public String executarClustering(int codiEnquesta, int k, String nomAlgoritme) {
        return executarClustering(codiEnquesta, k, nomAlgoritme, TipusDistancia.MANHATTAN);
    }

    /**
     * Executa clustering sobre una enquesta utilitzant un String per especificar el tipus de distància.
     *
     * @param codiEnquesta Codi de l'enquesta a clusteritzar
     * @param k Nombre de clusters
     * @param nomAlgoritme Nom de l'algoritme de clustering
     * @param tipusDistanciaStr Tipus de distància com a String ("MANHATTAN" o "EUCLIDIANA")
     * @return ID del clustering creat
     * @throws IllegalArgumentException si l'enquesta no existeix, no té respostes, o el tipus de distància és invàlid
     */
    public String executarClustering(int codiEnquesta, int k, String nomAlgoritme, String tipusDistanciaStr) {
        TipusDistancia tipusDistancia;
        if ("EUCLIDIANA".equalsIgnoreCase(tipusDistanciaStr)) {
            tipusDistancia = TipusDistancia.EUCLIDIANA;
        } else if ("MANHATTAN".equalsIgnoreCase(tipusDistanciaStr)) {
            tipusDistancia = TipusDistancia.MANHATTAN;
        } else {
            throw new IllegalArgumentException("Tipus de distància invàlid: " + tipusDistanciaStr + ". Valors vàlids: MANHATTAN, EUCLIDIANA");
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
     * Configura si s'ha d'avaluar automàticament el clustering després d'executar-lo.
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
}
