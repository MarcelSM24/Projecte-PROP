package gestio.enquestes.presentacio;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.Map;

public class VistaClustering extends JFrame {

    private CtrlPresentacio ctrlPresentacio;
    private JTable taulaClusterings;
    private DefaultTableModel modelClusterings;

    public VistaClustering(CtrlPresentacio ctrlPresentacio) {
        this.ctrlPresentacio = ctrlPresentacio;
        inicialitzarComponents();
    }

    private void inicialitzarComponents() {
        setTitle("Clustering");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        Estils.aplicarIconaFinestra(this);

        // Panel Superior: Títol
        JPanel panelTitol = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 20));
        Estils.aplicarEstilPanel(panelTitol);
        JLabel lblTitol = new JLabel("Gestió de Clusterings");
        Estils.aplicarEstilLabelTitol(lblTitol);
        panelTitol.add(lblTitol);
        add(panelTitol, BorderLayout.NORTH);

        // Panel Central: Taula de clusterings
        String[] columnes = { "ID", "Enquesta", "K", "Algoritme", "Distància", "Avaluació" };
        modelClusterings = new DefaultTableModel(columnes, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        taulaClusterings = crearTaula(modelClusterings);
        JScrollPane scrollPane = new JScrollPane(taulaClusterings);
        scrollPane.getViewport().setBackground(Estils.COLOR_SECUNDARI);
        add(scrollPane, BorderLayout.CENTER);

        // Panel Inferior: Botons
        JPanel panelBotons = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 20));
        Estils.aplicarEstilPanel(panelBotons);

        JButton btnCrear = new JButton("Crear Clustering");
        Estils.aplicarEstilBoto(btnCrear, false);
        btnCrear.addActionListener(e -> mostrarDialegCrearClustering());
        panelBotons.add(btnCrear);

        JButton btnEliminar = new JButton("Eliminar Clustering");
        Estils.aplicarEstilBoto(btnEliminar, true);
        btnEliminar.addActionListener(e -> eliminarClustering());
        panelBotons.add(btnEliminar);

        JButton btnInfo = new JButton("Mostrar Més Informació");
        Estils.aplicarEstilBoto(btnInfo, false);
        btnInfo.addActionListener(e -> mostrarInfoDetallada());
        panelBotons.add(btnInfo);

        JButton btnTornar = new JButton("Tornar");
        Estils.aplicarEstilBoto(btnTornar, true);
        btnTornar.addActionListener(e -> ctrlPresentacio.sincronitzacioVistaPrincipal());
        panelBotons.add(btnTornar);

        add(panelBotons, BorderLayout.SOUTH);

        actualitzarDades();
    }

    private JTable crearTaula(DefaultTableModel model) {
        JTable taula = new JTable(model);
        taula.setFillsViewportHeight(true);
        taula.setRowHeight(30);
        taula.setFont(Estils.FONT_TEXT);
        taula.getTableHeader().setFont(Estils.FONT_BOTO.deriveFont(Font.BOLD));
        taula.getTableHeader().setBackground(Estils.COLOR_PRIMARI);
        taula.getTableHeader().setForeground(Estils.COLOR_TEXT);
        taula.setSelectionBackground(Estils.COLOR_PRIMARI_FOSC);
        taula.setSelectionForeground(Estils.COLOR_BLANC);

        // Ajustar amplades de columnes
        taula.getColumnModel().getColumn(0).setPreferredWidth(100); // ID
        taula.getColumnModel().getColumn(1).setPreferredWidth(250); // Enquesta
        taula.getColumnModel().getColumn(2).setPreferredWidth(50); // K
        taula.getColumnModel().getColumn(3).setPreferredWidth(150); // Algoritme
        taula.getColumnModel().getColumn(4).setPreferredWidth(120); // Distància
        taula.getColumnModel().getColumn(5).setPreferredWidth(120); // Avaluació

        return taula;
    }

    private void actualitzarDades() {
        modelClusterings.setRowCount(0);
        List<String> ids = ctrlPresentacio.obtenirIdsClusterings();

        // Obtenir mapa d'enquestes per buscar títols
        List<Map<String, Object>> enquestes = ctrlPresentacio.obtenirTotesEnquestes();
        java.util.Map<Integer, String> mapaEnquestes = new java.util.HashMap<>();
        for (Map<String, Object> enquesta : enquestes) {
            Integer idEnq = (Integer) enquesta.get("id");
            String titol = (String) enquesta.get("titol");
            if (idEnq != null && titol != null) {
                mapaEnquestes.put(idEnq, titol);
            }
        }

        for (String id : ids) {
            Map<String, Object> info = ctrlPresentacio.obtenirInfoClustering(id);
            if (info != null) {
                Integer idEnquesta = (Integer) info.get("idEnquesta");
                Integer k = (Integer) info.get("k");
                String algoritme = (String) info.get("algoritme");
                String distancia = (String) info.get("tipusDistancia");
                Double avaluacio = (Double) info.get("coeficientSilhouette");

                String avaluacioStr = (avaluacio != null) ? String.format("%.4f", avaluacio) : "No avaluat";

                String enquestaStr = "N/A";
                if (idEnquesta != null) {
                    String titol = mapaEnquestes.get(idEnquesta);
                    if (titol != null) {
                        enquestaStr = idEnquesta + ": " + titol;
                    } else {
                        enquestaStr = idEnquesta.toString();
                    }
                }

                modelClusterings.addRow(new Object[] {
                        id,
                        enquestaStr,
                        k != null ? k.toString() : "N/A",
                        algoritme != null ? algoritme : "N/A",
                        distancia != null ? distancia : "N/A",
                        avaluacioStr
                });
            }
        }
    }

    private void mostrarDialegCrearClustering() {
        JDialog dialeg = new JDialog(this, "Crear Clustering", true);
        dialeg.setSize(500, 450);
        dialeg.setLocationRelativeTo(this);
        dialeg.setLayout(new BorderLayout());

        JPanel panelForm = new JPanel(new GridLayout(5, 2, 10, 10));
        Estils.aplicarEstilPanel(panelForm);
        panelForm.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel lblEnquesta = new JLabel("ID Enquesta:");
        Estils.aplicarEstilLabelText(lblEnquesta);

        List<Map<String, Object>> enquestes = ctrlPresentacio.obtenirTotesEnquestes();
        String[] opcionsEnquestes = enquestes.stream()
                .map(e -> e.get("id") + ": " + e.get("titol"))
                .toArray(String[]::new);

        JComboBox<String> cmbEnquesta = new JComboBox<>(opcionsEnquestes);
        cmbEnquesta.setBackground(Estils.COLOR_BLANC);
        cmbEnquesta.setFont(Estils.FONT_TEXT);

        Integer idActual = ctrlPresentacio.getIdEnquestaActual();
        if (idActual != null) {
            for (int i = 0; i < opcionsEnquestes.length; i++) {
                if (opcionsEnquestes[i].startsWith(idActual + ":")) {
                    cmbEnquesta.setSelectedIndex(i);
                    break;
                }
            }
        }

        JLabel lblK = new JLabel("Nombre de clústers (k):");
        Estils.aplicarEstilLabelText(lblK);
        JTextField txtK = new JTextField("2");
        Estils.aplicarEstilTextField(txtK);

        JCheckBox chkKAutomatica = new JCheckBox("K automàtica");
        chkKAutomatica.setFont(Estils.FONT_TEXT);
        chkKAutomatica.setBackground(Estils.COLOR_SECUNDARI);

        // Listener per activar/desactivar el textbox segons el checkbox
        chkKAutomatica.addActionListener(e -> {
            boolean kAutomatica = chkKAutomatica.isSelected();
            txtK.setEnabled(!kAutomatica);
            if (kAutomatica) {
                txtK.setText("");
            } else {
                txtK.setText("2");
            }
        });

        // Panel per contenir el textbox i el checkbox junts
        JPanel panelK = new JPanel(new BorderLayout(5, 0));
        Estils.aplicarEstilPanel(panelK);
        panelK.add(txtK, BorderLayout.CENTER);
        panelK.add(chkKAutomatica, BorderLayout.EAST);

        JLabel lblAlgoritme = new JLabel("Algoritme:");
        Estils.aplicarEstilLabelText(lblAlgoritme);
        String[] algoritmes = { "kmeans-random", "kmeans-plusplus", "kmedoids-random", "kmedoids-plusplus",
                "kmeansplusplus-suboptim" };
        JComboBox<String> cmbAlgoritme = new JComboBox<>(algoritmes);
        cmbAlgoritme.setBackground(Estils.COLOR_BLANC);
        cmbAlgoritme.setFont(Estils.FONT_TEXT);

        JLabel lblDistancia = new JLabel("Distància:");
        Estils.aplicarEstilLabelText(lblDistancia);
        String[] distancies = { "EUCLIDIANA", "MANHATTAN" };
        JComboBox<String> cmbDistancia = new JComboBox<>(distancies);
        cmbDistancia.setBackground(Estils.COLOR_BLANC);
        cmbDistancia.setFont(Estils.FONT_TEXT);

        panelForm.add(lblEnquesta);
        panelForm.add(cmbEnquesta);
        panelForm.add(lblK);
        panelForm.add(panelK);
        panelForm.add(lblAlgoritme);
        panelForm.add(cmbAlgoritme);
        panelForm.add(lblDistancia);
        panelForm.add(cmbDistancia);
        panelForm.add(new JLabel(""));
        panelForm.add(new JLabel(""));

        dialeg.add(panelForm, BorderLayout.CENTER);

        JPanel panelBotons = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        Estils.aplicarEstilPanel(panelBotons);

        JButton btnExecutar = new JButton("Executar Clustering");
        Estils.aplicarEstilBoto(btnExecutar, false);
        btnExecutar.addActionListener(e -> {
            try {
                String selectedEnquesta = (String) cmbEnquesta.getSelectedItem();
                if (selectedEnquesta == null) {
                    JOptionPane.showMessageDialog(dialeg, "Has de seleccionar una enquesta.", "Error",
                            JOptionPane.ERROR_MESSAGE);
                    return;
                }

                int idEnquesta = Integer.parseInt(selectedEnquesta.split(":")[0]);

                Integer k = null;
                boolean kAutomatica = chkKAutomatica.isSelected();

                if (!kAutomatica) {
                    // K manual
                    String kText = txtK.getText().trim();
                    if (kText.isEmpty()) {
                        JOptionPane.showMessageDialog(dialeg, "Has d'introduir un valor per k o activar K automàtica.",
                                "Error",
                                JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    k = Integer.parseInt(kText);
                    if (k < 2) {
                        JOptionPane.showMessageDialog(dialeg, "El nombre de clústers (k) ha de ser com a mínim 2.",
                                "Error",
                                JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                }
                // Si kAutomatica és true, k queda null i s'utilitzarà la selecció automàtica

                String algoritme = (String) cmbAlgoritme.getSelectedItem();
                String distancia = (String) cmbDistancia.getSelectedItem();

                String idClustering = ctrlPresentacio.executarClustering(Integer.valueOf(idEnquesta), k, algoritme,
                        distancia);

                // Avaluació automàtica
                double silhouette = ctrlPresentacio.avaluarClustering(idClustering);

                String missatge = "Clustering creat correctament!\nID: " + idClustering;
                if (kAutomatica) {
                    // Obtenir el k real utilitzat
                    Map<String, Object> info = ctrlPresentacio.obtenirInfoClustering(idClustering);
                    Integer kUtilitzat = (Integer) info.get("k");
                    missatge += "\nK seleccionada automàticament: " + kUtilitzat;
                }
                missatge += "\nSilhouette: " + String.format("%.4f", silhouette);

                JOptionPane.showMessageDialog(dialeg, missatge, "Èxit", JOptionPane.INFORMATION_MESSAGE);

                actualitzarDades();
                dialeg.dispose();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialeg, "El valor de k ha de ser un enter vàlid.", "Error",
                        JOptionPane.ERROR_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialeg, "Error executant clustering: " + ex.getMessage(), "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        });
        panelBotons.add(btnExecutar);

        JButton btnCancelar = new JButton("Cancel·lar");
        Estils.aplicarEstilBoto(btnCancelar, true);
        btnCancelar.addActionListener(e -> dialeg.dispose());
        panelBotons.add(btnCancelar);

        dialeg.add(panelBotons, BorderLayout.SOUTH);
        dialeg.setVisible(true);
    }

    private void eliminarClustering() {
        int filaSeleccionada = taulaClusterings.getSelectedRow();
        if (filaSeleccionada == -1) {
            JOptionPane.showMessageDialog(this, "Has de seleccionar un clustering per eliminar.", "Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        String id = (String) modelClusterings.getValueAt(filaSeleccionada, 0);
        int confirm = JOptionPane.showConfirmDialog(this,
                "Estàs segur que vols esborrar el clustering '" + id + "'?",
                "Confirmar Eliminació", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                ctrlPresentacio.esborrarClustering(id);
                JOptionPane.showMessageDialog(this, "Clustering esborrat correctament!", "Èxit",
                        JOptionPane.INFORMATION_MESSAGE);
                actualitzarDades();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error esborrant clustering: " + ex.getMessage(), "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void mostrarInfoDetallada() {
        int filaSeleccionada = taulaClusterings.getSelectedRow();
        if (filaSeleccionada == -1) {
            JOptionPane.showMessageDialog(this, "Has de seleccionar un clustering per veure la informació.", "Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        String id = (String) modelClusterings.getValueAt(filaSeleccionada, 0);
        Map<String, Object> info = ctrlPresentacio.obtenirInfoClustering(id);

        if (info == null) {
            JOptionPane.showMessageDialog(this, "No s'ha pogut obtenir la informació del clustering.", "Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        StringBuilder sb = new StringBuilder();
        sb.append("=== INFORMACIÓ DETALLADA DEL CLUSTERING ===\n\n");
        sb.append("ID: ").append(info.get("id")).append("\n");
        sb.append("ID Enquesta: ").append(info.get("idEnquesta")).append("\n");
        sb.append("K: ").append(info.get("k")).append("\n");
        sb.append("Algoritme: ").append(info.get("algoritme")).append("\n");
        sb.append("Nombre d'individus: ").append(info.get("numIndividus")).append("\n");
        sb.append("Distància: ").append(info.get("tipusDistancia")).append("\n");

        Double silhouette = (Double) info.get("coeficientSilhouette");
        if (silhouette != null) {
            sb.append("Coeficient de Silhouette: ").append(String.format("%.4f", silhouette)).append("\n");
        } else {
            sb.append("Coeficient de Silhouette: No avaluat\n");
        }

        sb.append("\n=== CLUSTERS ===\n");

        @SuppressWarnings("unchecked")
        List<Map<String, Object>> clusters = (List<Map<String, Object>>) info.get("clusters");
        if (clusters != null) {
            // First loop: Summary of Representatives
            for (Map<String, Object> cluster : clusters) {
                sb.append("\nC").append(cluster.get("id")).append(". ");

                Integer medoid = (Integer) cluster.get("representantIndex");
                if (medoid != null) {
                    String nomMedoid = (String) cluster.get("nomRepresentant");
                    if (nomMedoid == null)
                        nomMedoid = "Desconegut";
                    sb.append("Medoide(").append(nomMedoid).append("): ");
                } else {
                    String nomProper = (String) cluster.get("representantMesProperNom");
                    if (nomProper != null) {
                        sb.append("Representant(").append(nomProper).append("): ");
                    }
                }

                @SuppressWarnings("unchecked")
                List<String> representantDades = (List<String>) cluster.get("representantDades");
                if (representantDades != null && !representantDades.isEmpty()) {
                    for (int i = 0; i < representantDades.size(); i++) {
                        sb.append(representantDades.get(i));
                        if (i < representantDades.size() - 1) {
                            sb.append(", ");
                        }
                    }
                }
                sb.append("\n");
            }

            sb.append("\n=== DETALLS DELS CLUSTERS ===\n");

            // Second loop: Detailed members list
            for (Map<String, Object> cluster : clusters) {
                sb.append("\nCluster ").append(cluster.get("id")).append(":\n");
                sb.append("  Mida: ").append(cluster.get("mida")).append(" individus\n");

                Integer medoid = (Integer) cluster.get("representantIndex");
                if (medoid != null) {
                    String nomMedoid = (String) cluster.get("nomRepresentant");
                    if (nomMedoid == null)
                        nomMedoid = "Desconegut";
                    sb.append("  Representant (Medoide): ").append(nomMedoid).append("\n");
                } else {
                    String nomProper = (String) cluster.get("representantMesProperNom");
                    if (nomProper != null) {
                        sb.append("  Representant més proper: ").append(nomProper).append("\n");
                    }
                }

                @SuppressWarnings("unchecked")
                List<Map<String, Object>> membres = (List<Map<String, Object>>) cluster.get("membres");
                if (membres != null && !membres.isEmpty()) {
                    sb.append("  Membres:\n");
                    for (Map<String, Object> membre : membres) {
                        Integer index = (Integer) membre.get("index");
                        String nomContestador = (String) membre.get("nomContestador");
                        sb.append("    #").append(index).append(" -> ").append(nomContestador).append("\n");
                    }
                }
            }
        }

        JTextArea textArea = new JTextArea(sb.toString());
        textArea.setEditable(false);
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(600, 400));

        JOptionPane.showMessageDialog(this, scrollPane, "Informació Detallada del Clustering",
                JOptionPane.INFORMATION_MESSAGE);
    }

    public void ferVisible() {
        actualitzarDades();
        setVisible(true);
    }

    public void ferInvisible() {
        setVisible(false);
    }
}
