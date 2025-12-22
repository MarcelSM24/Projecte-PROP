package gestio.enquestes.presentacio;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * Vista principal per a la gestió i visualització d'una enquesta específica.
 * 
 * Responsabilitats:
 * - Mostrar la informació detallada de l'enquesta actual.
 * - Gestionar la taula de preguntes associades a l'enquesta.
 * - Proporcionar interfície per a operacions CRUD sobre preguntes (afegir,
 * modificar, eliminar).
 * - Oferir funcionalitats d'importació/exportació de dades (CSV) i clonació
 * d'enquestes.
 * - Gestionar la navegació cap a altres vistes com Clustering o visualització
 * de respostes.
 * 
 * Hereta de JFrame per proporcionar la finestra gràfica.
 * 
 * @author Victor Salinas
 */
public class VistaEnquestaActual extends JFrame {

    private CtrlPresentacio ctrlPresentacio;
    private JTable taulaPreguntes;
    private DefaultTableModel modelPreguntes;
    private JLabel lblInfoEnquesta;

    // Botons
    private JButton btnAfegirPregunta;
    private JButton btnModificarPregunta;
    private JButton btnEliminarPregunta;
    private JButton btnImportarRespostes;
    private JButton btnExportarEnquesta;
    private JButton btnExportarResultats;
    private JButton btnModificar;
    private JButton btnClonar;
    private JButton btnEliminar;
    private JButton btnClustering;
    private JButton btnVeureRespostes;
    private JButton btnTornar;

    /**
     * Constructor de la vista.
     * 
     * @param ctrlPresentacio Referència al controlador de presentació per a la
     *                        comunicació amb la capa de domini.
     */
    public VistaEnquestaActual(CtrlPresentacio ctrlPresentacio) {
        this.ctrlPresentacio = ctrlPresentacio;
        inicialitzarComponents();
    }

    /**
     * Inicialitza i configura els components gràfics de la finestra.
     * Defineix el layout, panels, taules i botons.
     */
    private void inicialitzarComponents() {
        setTitle("Enquesta Actual");
        setSize(900, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        Estils.aplicarIconaFinestra(this);

        // Panel Superior: Info Enquesta
        JPanel panelInfo = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 20));
        Estils.aplicarEstilPanel(panelInfo);
        lblInfoEnquesta = new JLabel("Carregant informació...");
        Estils.aplicarEstilLabelSubtitol(lblInfoEnquesta);
        panelInfo.add(lblInfoEnquesta);
        add(panelInfo, BorderLayout.NORTH);

        // Panel Central: Taula de Preguntes
        String[] columnes = { "ID", "Enunciat", "Tipus", "Detalls" };
        modelPreguntes = new DefaultTableModel(columnes, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        taulaPreguntes = new JTable(modelPreguntes);
        taulaPreguntes.setFillsViewportHeight(true);
        taulaPreguntes.setRowHeight(30);
        taulaPreguntes.setFont(Estils.FONT_TEXT);
        taulaPreguntes.getTableHeader().setFont(Estils.FONT_BOTO.deriveFont(Font.BOLD));
        taulaPreguntes.getTableHeader().setBackground(Estils.COLOR_PRIMARI);
        taulaPreguntes.getTableHeader().setForeground(Estils.COLOR_TEXT);
        taulaPreguntes.setSelectionBackground(Estils.COLOR_PRIMARI_FOSC);
        taulaPreguntes.setSelectionForeground(Estils.COLOR_BLANC);

        // Ajustar amplada de columnes
        taulaPreguntes.getColumnModel().getColumn(0).setPreferredWidth(50); // ID
        taulaPreguntes.getColumnModel().getColumn(1).setPreferredWidth(300); // Enunciat
        taulaPreguntes.getColumnModel().getColumn(2).setPreferredWidth(150); // Tipus
        taulaPreguntes.getColumnModel().getColumn(3).setPreferredWidth(300); // Detalls

        JScrollPane scrollPane = new JScrollPane(taulaPreguntes);
        scrollPane.getViewport().setBackground(Estils.COLOR_SECUNDARI);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 20));
        add(scrollPane, BorderLayout.CENTER);

        // Panel Inferior: Botons
        // Utilitzem un únic panel amb FlowLayout
        JPanel panelBotons = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        Estils.aplicarEstilPanel(panelBotons);
        panelBotons.setBorder(BorderFactory.createEmptyBorder(10, 20, 50, 20));

        // 1. Accions d'Enquesta
        btnModificar = new JButton("Modificar Enquesta");
        Estils.aplicarEstilBoto(btnModificar, false);
        btnModificar.addActionListener(e -> modificarEnquesta());
        panelBotons.add(btnModificar);

        btnEliminar = new JButton("Eliminar Enquesta");
        Estils.aplicarEstilBoto(btnEliminar, true);
        btnEliminar.addActionListener(e -> eliminarEnquesta());
        panelBotons.add(btnEliminar);

        btnClonar = new JButton("Clonar Enquesta");
        Estils.aplicarEstilBoto(btnClonar, false);
        btnClonar.addActionListener(e -> clonarEnquesta());
        panelBotons.add(btnClonar);

        // 2. Accions de Pregunta
        btnAfegirPregunta = new JButton("Afegir Pregunta");
        Estils.aplicarEstilBoto(btnAfegirPregunta, false);
        btnAfegirPregunta.addActionListener(e -> mostrarDialegAfegirPregunta());
        panelBotons.add(btnAfegirPregunta);

        btnModificarPregunta = new JButton("Modificar Pregunta");
        Estils.aplicarEstilBoto(btnModificarPregunta, false);
        btnModificarPregunta.addActionListener(e -> modificarPreguntaSeleccionada());
        panelBotons.add(btnModificarPregunta);

        btnEliminarPregunta = new JButton("Eliminar Pregunta");
        Estils.aplicarEstilBoto(btnEliminarPregunta, true);
        btnEliminarPregunta.addActionListener(e -> eliminarPreguntaSeleccionada());
        panelBotons.add(btnEliminarPregunta);

        // 3. Accions de Dades
        btnImportarRespostes = new JButton("Importar Respostes CSV");
        Estils.aplicarEstilBoto(btnImportarRespostes, false);
        btnImportarRespostes.addActionListener(e -> importarRespostesCSV());
        panelBotons.add(btnImportarRespostes);

        btnExportarEnquesta = new JButton("Exportar Enquesta CSV");
        Estils.aplicarEstilBoto(btnExportarEnquesta, false);
        btnExportarEnquesta.addActionListener(e -> exportarEnquestaCSV());
        panelBotons.add(btnExportarEnquesta);

        btnExportarResultats = new JButton("Exportar Resultats CSV");
        Estils.aplicarEstilBoto(btnExportarResultats, false);
        btnExportarResultats.addActionListener(e -> exportarResultatsCSV());
        panelBotons.add(btnExportarResultats);

        btnClustering = new JButton("Anar a Clustering");
        Estils.aplicarEstilBoto(btnClustering, false);
        btnClustering.addActionListener(e -> ctrlPresentacio.sincronitzacioVistaClustering());
        panelBotons.add(btnClustering);

        btnVeureRespostes = new JButton("Veure Respostes");
        Estils.aplicarEstilBoto(btnVeureRespostes, false);
        btnVeureRespostes.addActionListener(e -> veureRespostesEnquestaActual());
        panelBotons.add(btnVeureRespostes);

        // 4. Navegació
        btnTornar = new JButton("Tornar");
        Estils.aplicarEstilBoto(btnTornar, true);
        btnTornar.addActionListener(e -> ctrlPresentacio.sincronitzacioVistaGestioEnquestes());
        panelBotons.add(btnTornar);

        add(panelBotons, BorderLayout.SOUTH);
    }

    /**
     * Configura la vista segons si estem en mode edició o només
     * visualització/exportació.
     * 
     * @param editable true si es permet modificar, false si només clonar/exportar
     */
    public void setModoEdicio(boolean editable) {
        // Elements EXCLUSIUS de Mode Edició (Creació/Modificació)
        btnAfegirPregunta.setVisible(editable);
        btnModificarPregunta.setVisible(editable);
        btnEliminarPregunta.setVisible(editable);
        btnModificar.setVisible(editable);
        btnEliminar.setVisible(editable);

        // Elements EXCLUSIUS de Mode Visualització (Veure Enquestes Creades)
        btnImportarRespostes.setVisible(!editable);
        btnClonar.setVisible(!editable);

        // Botons que NO han d'aparèixer en aquesta vista:
        // - Exportar Enquesta (mogut a Gestió Enquestes)
        // - Clustering (eliminat d'aquí)
        // - Exportar Resultats (limitat a "només clonar i importar respostes")
        btnExportarEnquesta.setVisible(false);
        btnClustering.setVisible(false);
        btnExportarResultats.setVisible(false);

        // Veure Respostes sempre visible (per veure respostes de l'enquesta actual)
        btnVeureRespostes.setVisible(!editable);

        // Sempre visibles
        btnTornar.setVisible(true);
    }

    /**
     * Actualitza la informació mostrada a la vista recuperant les dades més
     * recents.
     * Refresca el títol, la categoria i la llista de preguntes.
     */
    public void actualitzarDades() {
        Integer id = ctrlPresentacio.getIdEnquestaActual();
        if (id != null) {
            Map<String, Object> info = ctrlPresentacio.obtenirInfoEnquestaActual(id);
            if (info != null) {
                lblInfoEnquesta.setText("Títol: " + info.get("titol") + " | Categoria: " + info.get("categoria"));
                omplirTaulaPreguntes(id);
            }
        }
    }

    /**
     * Omple la taula de preguntes amb les dades de l'enquesta actual.
     * 
     * @param idEnquesta Identificador de l'enquesta a visualitzar.
     */
    private void omplirTaulaPreguntes(Integer idEnquesta) {
        modelPreguntes.setRowCount(0);
        List<Map<String, Object>> preguntes = ctrlPresentacio.obtenirPreguntesEnquesta(idEnquesta);
        for (int i = 0; i < preguntes.size(); i++) {
            Map<String, Object> p = preguntes.get(i);
            String tipus = (String) p.get("tipus");
            String detalls = "";

            if ("PreguntaNumerica".equals(tipus)) {
                detalls = "Min: " + p.get("valorMin") + ", Max: " + p.get("valorMax");
            } else if (p.containsKey("opcions")) {
                List<?> opcions = (List<?>) p.get("opcions");
                detalls = "Opcions: " + opcions.toString();
            }

            modelPreguntes.addRow(new Object[] {
                    i + 1,
                    p.get("enunciat"),
                    tipus,
                    detalls
            });
        }
    }

    /**
     * Gestiona l'eliminació de la pregunta seleccionada a la taula.
     * Demana confirmació a l'usuari abans de procedir.
     */
    private void eliminarPreguntaSeleccionada() {
        int fila = taulaPreguntes.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Selecciona una pregunta per eliminar.", "Avís",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Estàs segur que vols eliminar la pregunta seleccionada?",
                "Confirmar Eliminació", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                ctrlPresentacio.eliminarPregunta(ctrlPresentacio.getIdEnquestaActual(), fila);
                actualitzarDades();
                JOptionPane.showMessageDialog(this, "Pregunta eliminada correctament.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
     * Gestiona la modificació de la pregunta seleccionada.
     * Mostra diàlegs per editar l'enunciat i altres paràmetres específics del tipus
     * de pregunta.
     */
    private void modificarPreguntaSeleccionada() {
        int fila = taulaPreguntes.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Selecciona una pregunta per modificar.", "Avís",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            Integer idEnquesta = ctrlPresentacio.getIdEnquestaActual();
            Map<String, Object> info = ctrlPresentacio.obtenirPreguntesEnquesta(idEnquesta).get(fila);
            String tipus = (String) info.get("tipus");
            String enunciatActual = (String) info.get("enunciat");

            String nouEnunciat = JOptionPane.showInputDialog(this, "Enunciat:", enunciatActual);
            if (nouEnunciat == null || nouEnunciat.trim().isEmpty())
                return;

            if ("PreguntaNumerica".equals(tipus)) {
                int minActual = (int) info.get("valorMin");
                int maxActual = (int) info.get("valorMax");
                String minStr = JOptionPane.showInputDialog(this, "Valor Mínim:", minActual);
                String maxStr = JOptionPane.showInputDialog(this, "Valor Màxim:", maxActual);
                if (minStr != null && maxStr != null) {
                    ctrlPresentacio.modificarPreguntaNumerica(idEnquesta, fila, nouEnunciat, Integer.parseInt(minStr),
                            Integer.parseInt(maxStr));
                }
            } else if ("PreguntaLliure".equals(tipus)) {
                ctrlPresentacio.modificarPreguntaLliure(idEnquesta, fila, nouEnunciat);
            } else {
                // Preguntes amb opcions
                @SuppressWarnings("unchecked")
                List<String> opcionsActuals = (List<String>) info.get("opcions");
                String opcionsStr = String.join(", ", opcionsActuals);
                String novesOpcionsStr = JOptionPane.showInputDialog(this, "Opcions (separades per comes):",
                        opcionsStr);

                if (novesOpcionsStr != null && !novesOpcionsStr.trim().isEmpty()) {
                    List<String> novesOpcions = new ArrayList<>(Arrays.asList(novesOpcionsStr.split(",")));
                    novesOpcions.replaceAll(String::trim);

                    if ("PreguntaUnicaOrdenada".equals(tipus)) {
                        ctrlPresentacio.modificarPreguntaUnicaOrdenada(idEnquesta, fila, nouEnunciat, novesOpcions);
                    } else if ("PreguntaUnicaNoOrdenada".equals(tipus)) {
                        ctrlPresentacio.modificarPreguntaUnicaNoOrdenada(idEnquesta, fila, nouEnunciat, novesOpcions);
                    } else if ("PreguntaConjuntsNoOrdenada".equals(tipus)) {
                        ctrlPresentacio.modificarPreguntaConjuntsNoOrdenada(idEnquesta, fila, nouEnunciat,
                                novesOpcions);
                    }
                }
            }
            actualitzarDades();
            JOptionPane.showMessageDialog(this, "Pregunta modificada correctament.");

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Mostra un diàleg per afegir una nova pregunta a l'enquesta.
     * Permet seleccionar el tipus de pregunta i introduir les dades necessàries.
     */
    private void mostrarDialegAfegirPregunta() {
        String[] tipus = { "Numèrica", "Lliure", "Única Ordenada", "Única No Ordenada", "Conjunts No Ordenada" };
        String tipusSeleccionat = (String) JOptionPane.showInputDialog(
                this, "Tipus de pregunta:", "Afegir Pregunta",
                JOptionPane.QUESTION_MESSAGE, null, tipus, tipus[0]);

        if (tipusSeleccionat != null) {
            String enunciat = JOptionPane.showInputDialog(this, "Enunciat:");
            if (enunciat != null && !enunciat.trim().isEmpty()) {
                try {
                    Integer id = ctrlPresentacio.getIdEnquestaActual();

                    if ("Numèrica".equals(tipusSeleccionat)) {
                        String minStr = JOptionPane.showInputDialog(this, "Valor Mínim:");
                        String maxStr = JOptionPane.showInputDialog(this, "Valor Màxim:");
                        int min = Integer.parseInt(minStr);
                        int max = Integer.parseInt(maxStr);
                        ctrlPresentacio.afegirPreguntaNumerica(id, enunciat, min, max);
                    } else if ("Lliure".equals(tipusSeleccionat)) {
                        ctrlPresentacio.afegirPreguntaLliure(id, enunciat);
                    } else {
                        // Preguntes amb opcions
                        String opcionsStr = JOptionPane.showInputDialog(this, "Opcions (separades per comes):");
                        if (opcionsStr != null && !opcionsStr.trim().isEmpty()) {
                            List<String> opcions = new ArrayList<>(Arrays.asList(opcionsStr.split(",")));
                            // Netejar espais
                            opcions.replaceAll(String::trim);

                            if ("Única Ordenada".equals(tipusSeleccionat)) {
                                ctrlPresentacio.afegirPreguntaUnicaOrdenada(id, enunciat, opcions);
                            } else if ("Única No Ordenada".equals(tipusSeleccionat)) {
                                ctrlPresentacio.afegirPreguntaUnicaNoOrdenada(id, enunciat, opcions);
                            } else if ("Conjunts No Ordenada".equals(tipusSeleccionat)) {
                                ctrlPresentacio.afegirPreguntaConjuntsNoOrdenada(id, enunciat, opcions);
                            }
                        }
                    }
                    actualitzarDades();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
                }
            }
        }
    }

    /**
     * Obre un selector de fitxers per importar respostes des d'un fitxer CSV.
     * Diferencia entre importació d'usuari (contestador) i d'administrador.
     */
    private void importarRespostesCSV() {
        JFileChooser fileChooser = new JFileChooser();
        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            try {
                Integer id = ctrlPresentacio.getIdEnquestaActual();
                Map<String, Object> usuari = ctrlPresentacio.getUsuariAutenticat();
                String rol = (String) usuari.get("rol");
                String email = (String) usuari.get("email");

                if ("Contestador".equals(rol)) {
                    // Contestador: només pot importar la seva pròpia resposta
                    ctrlPresentacio.importarMevaRespostaCSV(id, email, fileChooser.getSelectedFile().getAbsolutePath());
                    JOptionPane.showMessageDialog(this, "La teva resposta s'ha importat correctament!");
                } else {
                    // Administrador: pot importar múltiples respostes
                    ctrlPresentacio.importarRespostesCSV(id, fileChooser.getSelectedFile().getAbsolutePath());
                    JOptionPane.showMessageDialog(this, "Respostes importades correctament!");
                }
                actualitzarDades();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error important respostes: " + ex.getMessage(), "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
     * Obre un selector de fitxers per exportar l'enquesta actual a un fitxer CSV.
     */
    private void exportarEnquestaCSV() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Exportar Enquesta a CSV");
        int result = fileChooser.showSaveDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            try {
                Integer id = ctrlPresentacio.getIdEnquestaActual();
                String path = fileChooser.getSelectedFile().getAbsolutePath();
                if (!path.endsWith(".csv")) {
                    path += ".csv";
                }
                ctrlPresentacio.exportarEnquestaCSV(id, path);
                JOptionPane.showMessageDialog(this, "Enquesta exportada correctament!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error exportant enquesta: " + ex.getMessage(), "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
     * Obre un selector de fitxers per exportar els resultats de l'enquesta a un
     * fitxer CSV.
     */
    private void exportarResultatsCSV() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Exportar Resultats a CSV");
        int result = fileChooser.showSaveDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            try {
                Integer id = ctrlPresentacio.getIdEnquestaActual();
                String path = fileChooser.getSelectedFile().getAbsolutePath();
                if (!path.endsWith(".csv")) {
                    path += ".csv";
                }
                ctrlPresentacio.exportarResultats(id, path);
                JOptionPane.showMessageDialog(this, "Resultats exportats correctament!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error exportant resultats: " + ex.getMessage(), "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
     * Mostra un diàleg per modificar les dades generals de l'enquesta (títol,
     * descripció, categoria).
     */
    private void modificarEnquesta() {
        Integer id = ctrlPresentacio.getIdEnquestaActual();
        Map<String, Object> info = ctrlPresentacio.obtenirInfoEnquestaActual(id);

        JTextField txtTitol = new JTextField((String) info.get("titol"));
        Estils.aplicarEstilTextField(txtTitol);
        JTextField txtDescripcio = new JTextField((String) info.get("descripcio"));
        Estils.aplicarEstilTextField(txtDescripcio);
        // Utilitzem ComboBox per a la Categoria
        List<Map<String, Object>> categories = ctrlPresentacio.obtenirTotesCategories();
        String[] nomsCategories = categories.stream()
                .map(c -> (String) c.get("nom"))
                .toArray(String[]::new);

        JComboBox<String> cmbCategoria = new JComboBox<>(nomsCategories);
        cmbCategoria.setEditable(true);
        cmbCategoria.setFont(Estils.FONT_TEXT);
        // Seleccionar categoria actual
        String currentCat = (String) info.get("categoria");
        if (currentCat != null) {
            cmbCategoria.setSelectedItem(currentCat);
        }

        Object[] message = {
                "Títol:", txtTitol,
                "Descripció:", txtDescripcio,
                "Categoria:", cmbCategoria
        };

        int option = JOptionPane.showConfirmDialog(this, message, "Modificar Enquesta",
                JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            String titol = txtTitol.getText().trim();
            if (titol.isEmpty()) {
                JOptionPane.showMessageDialog(this, "El títol no pot estar buit", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            try {
                ctrlPresentacio.modificarEnquesta(id, titol, txtDescripcio.getText(),
                        (String) cmbCategoria.getSelectedItem());
                JOptionPane.showMessageDialog(this, "Enquesta modificada correctament!");
                actualitzarDades();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error modificant enquesta: " + ex.getMessage(), "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
     * Gestiona l'eliminació de l'enquesta actual.
     * Demana confirmació i redirigint a la vista de gestió d'enquestes si té èxit.
     */
    private void eliminarEnquesta() {
        Integer id = ctrlPresentacio.getIdEnquestaActual();
        int confirm = JOptionPane.showConfirmDialog(this,
                "Estàs segur que vols eliminar aquesta enquesta?",
                "Confirmar Eliminació", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                ctrlPresentacio.eliminarEnquesta(id);
                JOptionPane.showMessageDialog(this, "Enquesta eliminada correctament.");
                ctrlPresentacio.sincronitzacioVistaGestioEnquestes();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error eliminant enquesta: " + ex.getMessage(), "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
     * Gestiona la clonació de l'enquesta actual.
     * Permet a l'usuari especificar un nou títol per a la còpia.
     */
    private void clonarEnquesta() {
        Integer id = ctrlPresentacio.getIdEnquestaActual();
        Map<String, Object> info = ctrlPresentacio.obtenirInfoEnquestaActual(id);

        JTextField txtTitol = new JTextField((String) info.get("titol") + " (Còpia)");
        Estils.aplicarEstilTextField(txtTitol);

        JTextField txtDescripcio = new JTextField((String) info.get("descripcio"));
        Estils.aplicarEstilTextField(txtDescripcio);

        // Utilitzem ComboBox per a la Categoria com a Crear Enquesta
        List<Map<String, Object>> categories = ctrlPresentacio.obtenirTotesCategories();
        String[] nomsCategories = categories.stream()
                .map(c -> (String) c.get("nom"))
                .toArray(String[]::new);

        JComboBox<String> cmbCategoria = new JComboBox<>(nomsCategories);
        cmbCategoria.setEditable(true);
        cmbCategoria.setFont(Estils.FONT_TEXT);
        // Seleccionar categoria actual si existeix
        String currentCat = (String) info.get("categoria");
        if (currentCat != null) {
            cmbCategoria.setSelectedItem(currentCat);
        }

        Object[] message = {
                "Títol de la nova còpia:", txtTitol,
                "Descripció:", txtDescripcio,
                "Categoria:", cmbCategoria
        };

        int confirm = JOptionPane.showConfirmDialog(this,
                message,
                "Clonar Enquesta", JOptionPane.OK_CANCEL_OPTION);

        if (confirm == JOptionPane.OK_OPTION) {
            try {
                // 1. Clonar
                Integer nouId = ctrlPresentacio.clonarEnquesta(id);

                // 2. Modificar amb les dades introduïdes
                String titol = txtTitol.getText();
                String desc = txtDescripcio.getText();
                String cat = (String) cmbCategoria.getSelectedItem();

                ctrlPresentacio.modificarEnquesta(nouId, titol, desc, cat);

                // 3. Canviar a la nova enquesta i activar mode edició
                ctrlPresentacio.setIdEnquestaActual(nouId);
                setModoEdicio(true);
                actualitzarDades();

                JOptionPane.showMessageDialog(this, "Enquesta clonada i creada correctament! Ara pots editar-la.");

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error clonant enquesta: " + ex.getMessage(), "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
     * Fa visible la finestra de la vista.
     */
    public void ferVisible() {
        setVisible(true);
    }

    /**
     * Mostra un llistat de les respostes rebudes per a l'enquesta actual.
     * Permet seleccionar una resposta per veure'n els detalls.
     */
    private void veureRespostesEnquestaActual() {
        try {
            Integer idEnquesta = ctrlPresentacio.getIdEnquestaActual();
            if (idEnquesta == null) {
                JOptionPane.showMessageDialog(this, "No hi ha cap enquesta seleccionada.", "Avís",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            Map<String, Object> infoEnquesta = ctrlPresentacio.obtenirInfoEnquestaActual(idEnquesta);
            String titolEnquesta = (String) infoEnquesta.get("titol");

            java.util.List<java.util.Map<String, Object>> respostes = ctrlPresentacio
                    .obtenirInfoRespostes(idEnquesta);

            if (respostes.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Aquesta enquesta encara no té cap resposta.", "Informació",
                        JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            String[] opcionsRespostes = respostes.stream()
                    .map(r -> r.get("emailContestador") + " (" + r.get("nomContestador") + ") - "
                            + r.get("dataResposta"))
                    .toArray(String[]::new);

            String seleccioResposta = (String) JOptionPane.showInputDialog(
                    this,
                    "Selecciona una resposta per veure els detalls:",
                    "Respostes de l'Enquesta: " + titolEnquesta,
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    opcionsRespostes,
                    opcionsRespostes.length > 0 ? opcionsRespostes[0] : null);

            if (seleccioResposta != null) {
                String email = seleccioResposta.split(" \\(")[0];
                mostrarDetallRespostes(idEnquesta, email, titolEnquesta);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error recuperant respostes: " + ex.getMessage(), "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Mostra el detall d'una resposta específica en una finestra emergent.
     * 
     * @param idEnquesta    Identificador de l'enquesta.
     * @param email         Email del contestador.
     * @param titolEnquesta Títol de l'enquesta.
     */
    private void mostrarDetallRespostes(int idEnquesta, String email, String titolEnquesta) {
        try {
            java.util.List<java.util.Map<String, Object>> respostes = ctrlPresentacio.obtenirRespostaUsuari(idEnquesta,
                    email);

            StringBuilder sb = new StringBuilder();
            sb.append("Respostes per a: ").append(titolEnquesta).append("\n");
            sb.append("Contestador: ").append(email).append("\n\n");

            int i = 1;
            for (java.util.Map<String, Object> resp : respostes) {
                sb.append("Pregunta ").append(i).append(": ");
                // Intentem obtenir enunciat si existeix, si no mostrem index
                if (resp.containsKey("enunciat")) {
                    sb.append(resp.get("enunciat"));
                } else if (resp.containsKey("pregunta")) {
                    sb.append(resp.get("pregunta"));
                } else {
                    sb.append("(Sense enunciat)");
                }
                sb.append("\n");

                sb.append("Resposta: ");
                if (resp.containsKey("valor")) {
                    sb.append(resp.get("valor"));
                } else if (resp.containsKey("resposta")) {
                    sb.append(resp.get("resposta"));
                } else {
                    // Fallback: mostrar tot el mapa
                    sb.append(resp.toString());
                }
                sb.append("\n\n");
                i++;
            }

            JTextArea textArea = new JTextArea(sb.toString());
            textArea.setEditable(false);
            textArea.setLineWrap(true);
            textArea.setWrapStyleWord(true);
            textArea.setFont(new Font("SansSerif", Font.PLAIN, 14));

            JScrollPane scrollPane = new JScrollPane(textArea);
            scrollPane.setPreferredSize(new Dimension(500, 400));

            Object[] options = { "Tancar", "Exportar Respostes CSV" };
            int choice = JOptionPane.showOptionDialog(this,
                    scrollPane,
                    "Detall de Respostes",
                    JOptionPane.DEFAULT_OPTION,
                    JOptionPane.INFORMATION_MESSAGE,
                    null,
                    options,
                    options[0]);

            if (choice == 1) { // Exportar Respostes CSV
                JFileChooser fileChooser = new JFileChooser();
                fileChooser.setDialogTitle("Exportar Respostes a CSV");
                int result = fileChooser.showSaveDialog(this);
                if (result == JFileChooser.APPROVE_OPTION) {
                    try {
                        String path = fileChooser.getSelectedFile().getAbsolutePath();
                        if (!path.endsWith(".csv")) {
                            path += ".csv";
                        }
                        ctrlPresentacio.exportarRespostaContestadorCSV(idEnquesta, email, path);
                        JOptionPane.showMessageDialog(this, "Respostes exportades correctament!");
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(this, "Error exportant respostes: " + ex.getMessage(), "Error",
                                JOptionPane.ERROR_MESSAGE);
                    }
                }
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error recuperant respostes: " + ex.getMessage(), "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Amaga la finestra de la vista.
     */
    public void ferInvisible() {
        setVisible(false);
    }
}
