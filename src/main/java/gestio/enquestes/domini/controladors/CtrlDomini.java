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
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Arrays;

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

    /**
     * Clona una enquesta existent.
     *
     * @param codiEnquesta Codi de l'enquesta a clonar
     * @return El codi de la nova enquesta clonada
     * @throws IllegalArgumentException si l'enquesta no existeix
     */
    public int clonarEnquesta(int codiEnquesta) {
        Enquesta original = enquestes.get(codiEnquesta);
        if (original == null) {
            throw new IllegalArgumentException("L'enquesta amb codi " + codiEnquesta + " no existeix");
        }

        int nouCodi = crearEnquesta(original.getTitol() + " (Còpia)", original.getDescripcio(), 
                                    original.getCategoria().getNom(), original.getCreador());
        Enquesta copia = enquestes.get(nouCodi);

        for (Pregunta p : original.getPreguntes()) {
            if (p instanceof PreguntaNumerica) {
                PreguntaNumerica pn = (PreguntaNumerica) p;
                copia.afegirPregunta(new PreguntaNumerica(pn.getEnunciatPregunta(), copia, pn.getValorMin(), pn.getValorMax()));
            } else if (p instanceof PreguntaUnicaOrdenada) {
                PreguntaUnicaOrdenada puo = (PreguntaUnicaOrdenada) p;
                copia.afegirPregunta(new PreguntaUnicaOrdenada(puo.getEnunciatPregunta(), copia, new ArrayList<>(puo.getOpcions())));
            } else if (p instanceof PreguntaUnicaNoOrdenada) {
                PreguntaUnicaNoOrdenada puno = (PreguntaUnicaNoOrdenada) p;
                copia.afegirPregunta(new PreguntaUnicaNoOrdenada(puno.getEnunciatPregunta(), copia, new ArrayList<>(puno.getOpcions())));
            } else if (p instanceof PreguntaConjuntsNoOrdenada) {
                PreguntaConjuntsNoOrdenada pcno = (PreguntaConjuntsNoOrdenada) p;
                copia.afegirPregunta(new PreguntaConjuntsNoOrdenada(pcno.getEnunciatPregunta(), copia, new ArrayList<>(pcno.getOpcions())));
            } else if (p instanceof PreguntaLliure) {
                copia.afegirPregunta(new PreguntaLliure(p.getEnunciatPregunta(), copia));
            }
        }

        return nouCodi;
    }

    /**
     * Importa una enquesta des d'un fitxer CSV.
     *
     * @param path Camí del fitxer CSV
     * @return El codi de l'enquesta importada
     * @throws IOException si hi ha un error de lectura
     * @throws IllegalArgumentException si el format és incorrecte
     */
    public int importarEnquesta(String path) throws IOException {
        try (BufferedReader br = new BufferedReader(new FileReader(path))) {
            String line = br.readLine();
            if (line == null) throw new IllegalArgumentException("El fitxer està buit");

            String[] header = line.split(",");
            if (header.length < 4) throw new IllegalArgumentException("Format de capçalera incorrecte");

            String titol = header[0].trim();
            String descripcio = header[1].trim();
            String categoria = header[2].trim();
            String creador = header[3].trim();

            // Assegurar que la categoria existeix, si no, crear-la
            if (!categories.containsKey(categoria.toLowerCase())) {
                crearCategoria(categoria);
            }

            int codiEnquesta = crearEnquesta(titol, descripcio, categoria, creador);
            Enquesta enquesta = enquestes.get(codiEnquesta);

            // Llegir preguntes i respostes
            List<String> lines = new ArrayList<>();
            while ((line = br.readLine()) != null) {
                lines.add(line);
            }

            // Separar preguntes i respostes
            // Assumim que les preguntes venen primer i després les respostes
            // Les preguntes tenen format: Tipus, Enunciat, ...
            // Les respostes tenen format: NomContestador, ...
            
            // Per simplificar, detectem el tipus de línia pel primer camp
            // Si és un tipus de pregunta conegut, és pregunta. Si no, és resposta.
            
            List<String> tipusPreguntes = Arrays.asList("NUMERICA", "ORDENADA", "NO_ORDENADA", "MULTIPLE", "LLIURE");
            
            for (String l : lines) {
                String[] parts = l.split(",");
                String tipus = parts[0].trim().toUpperCase();
                
                if (tipusPreguntes.contains(tipus)) {
                    parsejarPregunta(enquesta, parts);
                } else {
                    // És una resposta
                    parsejarResposta(enquesta, parts);
                }
            }
            
            return codiEnquesta;
        }
    }

    private void parsejarPregunta(Enquesta enquesta, String[] parts) {
        String tipus = parts[0].trim().toUpperCase();
        String enunciat = parts[1].trim();
        
        switch (tipus) {
            case "NUMERICA":
                String[] rang = parts[2].trim().split("-");
                if (rang.length != 2) rang = parts[2].trim().split(";"); // Intentar amb ;
                int min = Integer.parseInt(rang[0].trim());
                int max = Integer.parseInt(rang[1].trim());
                afegirPreguntaNumerica(enquesta.getCodiEnquesta(), enunciat, min, max);
                break;
            case "ORDENADA":
                List<String> opcionsOrd = Arrays.asList(parts[2].trim().split(";"));
                afegirPreguntaUnicaOrdenada(enquesta.getCodiEnquesta(), enunciat, opcionsOrd);
                break;
            case "NO_ORDENADA":
                List<String> opcionsNoOrd = Arrays.asList(parts[2].trim().split(";"));
                afegirPreguntaUnicaNoOrdenada(enquesta.getCodiEnquesta(), enunciat, opcionsNoOrd);
                break;
            case "MULTIPLE":
                List<String> opcionsMult = Arrays.asList(parts[2].trim().split(";"));
                afegirPreguntaConjuntsNoOrdenada(enquesta.getCodiEnquesta(), enunciat, opcionsMult);
                break;
            case "LLIURE":
                afegirPreguntaLliure(enquesta.getCodiEnquesta(), enunciat);
                break;
        }
    }

    private void parsejarResposta(Enquesta enquesta, String[] parts) {
        String nomContestador = parts[0].trim();
        // Assumim que el nom és l'email per simplificar o generem un email dummy
        String email = nomContestador.contains("@") ? nomContestador : nomContestador + "@example.com";
        
        Contestador contestador = contestadors.get(email);
        if (contestador == null) {
            // Crear contestador si no existeix (per importació)
            contestador = crearContestador(email, nomContestador, email, "password");
        }

        List<RespostaAPregunta> respostes = new ArrayList<>();
        List<Pregunta> preguntes = enquesta.getPreguntes();
        
        // parts[0] és el contestador, parts[1..N] són les respostes
        if (parts.length - 1 != preguntes.size()) {
            // Potser hi ha comes dins les respostes? CSV simple no ho suporta bé sense quotes
            // Assumim format simple sense comes en textos
        }

        for (int i = 0; i < preguntes.size(); i++) {
            String valor = parts[i + 1].trim();
            Pregunta p = preguntes.get(i);
            
            if (p instanceof PreguntaNumerica) {
                PreguntaNumerica pn = (PreguntaNumerica) p;
                respostes.add(new RespostaNumerica(Double.parseDouble(valor), pn.getValorMax(), pn.getValorMin()));
            } else if (p instanceof PreguntaUnicaOrdenada) {
                PreguntaUnicaOrdenada pu = (PreguntaUnicaOrdenada) p;
                respostes.add(new RespostaUnicaOrdenada(Integer.parseInt(valor), pu.getNumOpcions()));
            } else if (p instanceof PreguntaUnicaNoOrdenada) {
                respostes.add(new RespostaUnicaNoOrdenada(Integer.parseInt(valor)));
            } else if (p instanceof PreguntaConjuntsNoOrdenada) {
                PreguntaConjuntsNoOrdenada pc = (PreguntaConjuntsNoOrdenada) p;
                List<Integer> indices = new ArrayList<>();
                if (!valor.isEmpty()) {
                    for (String idx : valor.split(";")) {
                        indices.add(Integer.parseInt(idx));
                    }
                }
                respostes.add(new RespostaConjuntsNoOrdenada(indices, pc.getNumOpcions()));
            } else if (p instanceof PreguntaLliure) {
                respostes.add(new RespostaLliure(valor));
            }
        }
        
        afegirRespostaAEnquesta(enquesta.getCodiEnquesta(), email, respostes);
    }

    /**
     * Exporta una enquesta a un fitxer CSV.
     *
     * @param codiEnquesta Codi de l'enquesta
     * @param path Camí del fitxer de sortida
     * @throws IOException si hi ha un error d'escriptura
     */
    public void exportarEnquesta(int codiEnquesta, String path) throws IOException {
        Enquesta enquesta = enquestes.get(codiEnquesta);
        if (enquesta == null) throw new IllegalArgumentException("Enquesta no trobada");

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(path))) {
            // Capçalera
            bw.write(String.join(",", enquesta.getTitol(), enquesta.getDescripcio(), 
                     enquesta.getCategoria().getNom(), enquesta.getCreador()));
            bw.newLine();

            // Preguntes
            for (Pregunta p : enquesta.getPreguntes()) {
                StringBuilder sb = new StringBuilder();
                if (p instanceof PreguntaNumerica) {
                    PreguntaNumerica pn = (PreguntaNumerica) p;
                    sb.append("NUMERICA,").append(p.getEnunciatPregunta()).append(",")
                      .append(pn.getValorMin()).append("-").append(pn.getValorMax());
                } else if (p instanceof PreguntaUnicaOrdenada) {
                    PreguntaUnicaOrdenada pu = (PreguntaUnicaOrdenada) p;
                    sb.append("ORDENADA,").append(p.getEnunciatPregunta()).append(",")
                      .append(String.join(";", pu.getOpcions()));
                } else if (p instanceof PreguntaUnicaNoOrdenada) {
                    PreguntaUnicaNoOrdenada pu = (PreguntaUnicaNoOrdenada) p;
                    sb.append("NO_ORDENADA,").append(p.getEnunciatPregunta()).append(",")
                      .append(String.join(";", pu.getOpcions()));
                } else if (p instanceof PreguntaConjuntsNoOrdenada) {
                    PreguntaConjuntsNoOrdenada pc = (PreguntaConjuntsNoOrdenada) p;
                    sb.append("MULTIPLE,").append(p.getEnunciatPregunta()).append(",")
                      .append(String.join(";", pc.getOpcions()));
                } else if (p instanceof PreguntaLliure) {
                    sb.append("LLIURE,").append(p.getEnunciatPregunta()).append(",");
                }
                bw.write(sb.toString());
                bw.newLine();
            }

            // Respostes
            for (RespostaAEnquesta r : enquesta.getRespostes()) {
                StringBuilder sb = new StringBuilder();
                sb.append(r.getContestador().getNom());
                for (RespostaAPregunta rp : r.getRespostes()) {
                    sb.append(",");
                    if (rp instanceof RespostaNumerica) {
                        sb.append(((RespostaNumerica) rp).getValorEscollit());
                    } else if (rp instanceof RespostaUnicaOrdenada) {
                        sb.append(((RespostaUnicaOrdenada) rp).getOpcioEscollida());
                    } else if (rp instanceof RespostaUnicaNoOrdenada) {
                        sb.append(((RespostaUnicaNoOrdenada) rp).getOpcioEscollida());
                    } else if (rp instanceof RespostaConjuntsNoOrdenada) {
                        List<Integer> idxs = ((RespostaConjuntsNoOrdenada) rp).getOpcionsEscollides();
                        StringBuilder sbi = new StringBuilder();
                        for (int i = 0; i < idxs.size(); i++) {
                            if (i > 0) sbi.append(";");
                            sbi.append(idxs.get(i));
                        }
                        sb.append(sbi);
                    } else if (rp instanceof RespostaLliure) {
                        sb.append(((RespostaLliure) rp).getContingut());
                    }
                }
                bw.write(sb.toString());
                bw.newLine();
            }
        }
    }

    /**
     * Exporta els resultats d'una enquesta a CSV.
     *
     * @param codiEnquesta Codi de l'enquesta
     * @param path Camí del fitxer de sortida
     * @throws IOException si hi ha un error d'escriptura
     */
    public void exportarResultats(int codiEnquesta, String path) throws IOException {
        exportarEnquesta(codiEnquesta, path); // Reutilitzem la mateixa lògica ja que el format és el mateix
    }

        enquesta.validarEsborratPossible();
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
        Pregunta pregunta = new PreguntaLliure(enunciat, enquesta);
        enquesta.afegirPregunta(pregunta);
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
     * Modifica una categoria existent.
     *
     * @param nom            Nom actual de la categoria
     * @param nouNom         Nou nom de la categoria (si és null o buit, es manté l'actual)
     * @param novaDescripcio Nova descripció (si és null, es manté l'actual)
     * @throws IllegalArgumentException si la categoria no existeix o el nou nom ja està en ús
     */
    public void modificarCategoria(String nom, String nouNom, String novaDescripcio) {
        Categoria categoria = categories.get(nom.toLowerCase());
        if (categoria == null) {
            throw new IllegalArgumentException("La categoria '" + nom + "' no existeix");
        }

        if (nouNom != null && !nouNom.isBlank() && !nouNom.equalsIgnoreCase(nom)) {
            if (categories.containsKey(nouNom.toLowerCase())) {
                throw new IllegalArgumentException("La categoria '" + nouNom + "' ja existeix");
            }
            categories.remove(nom.toLowerCase());
            categoria.setNom(nouNom);
            categories.put(nouNom.toLowerCase(), categoria);
        }

        if (novaDescripcio != null) {
            categoria.setDescripcio(novaDescripcio);
        }
    }

    /**
     * Elimina una categoria.
     *
     * @param nom Nom de la categoria a eliminar
     * @throws IllegalArgumentException si la categoria no existeix o té enquestes associades
     */
    public void eliminarCategoria(String nom) {
        Categoria categoria = categories.get(nom.toLowerCase());
        if (categoria == null) {
            throw new IllegalArgumentException("La categoria '" + nom + "' no existeix");
        }

        // Comprovar si hi ha enquestes associades
        for (Enquesta enquesta : enquestes.values()) {
            if (enquesta.getCategoria().equals(categoria)) {
                throw new IllegalArgumentException("La categoria '" + nom + "' té enquestes associades i no es pot eliminar");
            }
        }

        categories.remove(nom.toLowerCase());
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
