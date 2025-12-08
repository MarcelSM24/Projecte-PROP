package gestio.enquestes.presentacio;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

public class VistaEnquestaActual extends JFrame {

    private CtrlPresentacio ctrlPresentacio;
    private JTable taulaPreguntes;
    private DefaultTableModel modelPreguntes;
    private JLabel lblInfoEnquesta;

    public VistaEnquestaActual(CtrlPresentacio ctrlPresentacio) {
        this.ctrlPresentacio = ctrlPresentacio;
        inicialitzarComponents();
    }

    private void inicialitzarComponents() {
        setTitle("Enquesta Actual");
        setSize(900, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Panel Superior: Info Enquesta
        JPanel panelInfo = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 20));
        Estils.aplicarEstilPanel(panelInfo);
        lblInfoEnquesta = new JLabel("Carregant informació...");
        Estils.aplicarEstilLabelSubtitol(lblInfoEnquesta);
        panelInfo.add(lblInfoEnquesta);
        add(panelInfo, BorderLayout.NORTH);

        // Panel Central: Taula de Preguntes
        String[] columnes = { "ID", "Enunciat", "Tipus" };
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

        JScrollPane scrollPane = new JScrollPane(taulaPreguntes);
        scrollPane.getViewport().setBackground(Estils.COLOR_SECUNDARI);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 20));
        add(scrollPane, BorderLayout.CENTER);

        // Panel Inferior: Botons
        JPanel panelBotons = new JPanel(new GridLayout(2, 4, 10, 10));
        Estils.aplicarEstilPanel(panelBotons);
        panelBotons.setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20));

        JButton btnAfegirPregunta = new JButton("Afegir Pregunta");
        Estils.aplicarEstilBoto(btnAfegirPregunta, false);
        btnAfegirPregunta.addActionListener(e -> mostrarDialegAfegirPregunta());
        panelBotons.add(btnAfegirPregunta);

        JButton btnImportarRespostes = new JButton("Importar Respostes CSV");
        Estils.aplicarEstilBoto(btnImportarRespostes, false);
        btnImportarRespostes.addActionListener(e -> importarRespostesCSV());
        panelBotons.add(btnImportarRespostes);

        JButton btnExportarEnquesta = new JButton("Exportar Enquesta CSV");
        Estils.aplicarEstilBoto(btnExportarEnquesta, false);
        btnExportarEnquesta.addActionListener(e -> exportarEnquestaCSV());
        panelBotons.add(btnExportarEnquesta);

        JButton btnExportarResultats = new JButton("Exportar Resultats CSV");
        Estils.aplicarEstilBoto(btnExportarResultats, false);
        btnExportarResultats.addActionListener(e -> exportarResultatsCSV());
        panelBotons.add(btnExportarResultats);

        JButton btnModificar = new JButton("Modificar Enquesta");
        Estils.aplicarEstilBoto(btnModificar, false);
        btnModificar.addActionListener(e -> modificarEnquesta());
        panelBotons.add(btnModificar);

        JButton btnClonar = new JButton("Clonar Enquesta");
        Estils.aplicarEstilBoto(btnClonar, false);
        btnClonar.addActionListener(e -> clonarEnquesta());
        panelBotons.add(btnClonar);

        // Verificar si l'usuari és administrador per mostrar el botó de clustering
        java.util.Map<String, Object> usuari = ctrlPresentacio.getUsuariAutenticat();
        boolean esAdministrador = usuari != null && "Administrador".equals(usuari.get("rol"));

        if (esAdministrador) {
            JButton btnClustering = new JButton("Anar a Clustering");
            Estils.aplicarEstilBoto(btnClustering, false);
            btnClustering.addActionListener(e -> ctrlPresentacio.sincronitzacioVistaClustering());
            panelBotons.add(btnClustering);
        } else {
            // Per mantenir la graella alineada si cal, o simplement no afegir res
            // En GridLayout(2, 4), si falten components, queden buits, la qual cosa està bé
            panelBotons.add(new JLabel("")); // Placeholder buit
        }

        JButton btnTornar = new JButton("Tornar");
        Estils.aplicarEstilBoto(btnTornar, true);
        btnTornar.addActionListener(e -> ctrlPresentacio.sincronitzacioVistaGestioEnquestes());
        panelBotons.add(btnTornar);

        add(panelBotons, BorderLayout.SOUTH);
    }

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

    private void omplirTaulaPreguntes(Integer idEnquesta) {
        modelPreguntes.setRowCount(0);
        List<Map<String, Object>> preguntes = ctrlPresentacio.obtenirPreguntesEnquesta(idEnquesta);
        for (int i = 0; i < preguntes.size(); i++) {
            Map<String, Object> p = preguntes.get(i);
            modelPreguntes.addRow(new Object[] {
                    i + 1,
                    p.get("enunciat"),
                    p.get("tipus")
            });
        }
    }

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

    private void importarRespostesCSV() {
        JFileChooser fileChooser = new JFileChooser();
        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            try {
                Integer id = ctrlPresentacio.getIdEnquestaActual();
                ctrlPresentacio.importarRespostesCSV(id, fileChooser.getSelectedFile().getAbsolutePath());
                JOptionPane.showMessageDialog(this, "Respostes importades correctament!");
                actualitzarDades();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error important respostes: " + ex.getMessage(), "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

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

    private void modificarEnquesta() {
        Integer id = ctrlPresentacio.getIdEnquestaActual();
        Map<String, Object> info = ctrlPresentacio.obtenirInfoEnquestaActual(id);

        JTextField txtTitol = new JTextField((String) info.get("titol"));
        Estils.aplicarEstilTextField(txtTitol);
        JTextField txtDescripcio = new JTextField((String) info.get("descripcio"));
        Estils.aplicarEstilTextField(txtDescripcio);
        JTextField txtCategoria = new JTextField((String) info.get("categoria"));
        Estils.aplicarEstilTextField(txtCategoria);

        Object[] message = {
                "Títol:", txtTitol,
                "Descripció:", txtDescripcio,
                "Categoria:", txtCategoria
        };

        int option = JOptionPane.showConfirmDialog(this, message, "Modificar Enquesta",
                JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            try {
                ctrlPresentacio.modificarEnquesta(id, txtTitol.getText(), txtDescripcio.getText(),
                        txtCategoria.getText());
                JOptionPane.showMessageDialog(this, "Enquesta modificada correctament!");
                actualitzarDades();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error modificant enquesta: " + ex.getMessage(), "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void clonarEnquesta() {
        Integer id = ctrlPresentacio.getIdEnquestaActual();
        int confirm = JOptionPane.showConfirmDialog(this,
                "Estàs segur que vols clonar aquesta enquesta?",
                "Confirmar Clonació", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                Integer nouId = ctrlPresentacio.clonarEnquesta(id);
                JOptionPane.showMessageDialog(this,
                        "Enquesta clonada correctament! Nou ID: " + nouId);
                ctrlPresentacio.setIdEnquestaActual(nouId);
                actualitzarDades();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error clonant enquesta: " + ex.getMessage(), "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public void ferVisible() {
        setVisible(true);
    }

    public void ferInvisible() {
        setVisible(false);
    }
}
