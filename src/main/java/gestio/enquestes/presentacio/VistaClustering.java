package gestio.enquestes.presentacio;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.Map;

public class VistaClustering extends JFrame {

    private CtrlPresentacio ctrlPresentacio;
    private JTextArea txtResultat;

    public VistaClustering(CtrlPresentacio ctrlPresentacio) {
        this.ctrlPresentacio = ctrlPresentacio;
        inicialitzarComponents();
    }

    private void inicialitzarComponents() {
        setTitle("Clustering");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Panel Superior: Configuració
        JPanel panelConfig = new JPanel(new GridLayout(5, 2, 10, 10));
        Estils.aplicarEstilPanel(panelConfig);
        panelConfig.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel lblEnquesta = new JLabel("ID Enquesta:");
        Estils.aplicarEstilLabelText(lblEnquesta);

        // Populate ComboBox with surveys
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

        JButton btnExecutar = new JButton("Executar Clustering");
        Estils.aplicarEstilBoto(btnExecutar, false);

        panelConfig.add(lblEnquesta);
        panelConfig.add(cmbEnquesta);
        panelConfig.add(lblK);
        panelConfig.add(txtK);
        panelConfig.add(lblAlgoritme);
        panelConfig.add(cmbAlgoritme);
        panelConfig.add(lblDistancia);
        panelConfig.add(cmbDistancia);
        panelConfig.add(new JLabel(""));
        panelConfig.add(btnExecutar);

        add(panelConfig, BorderLayout.NORTH);

        // Panel Central: Resultats
        txtResultat = new JTextArea();
        txtResultat.setEditable(false);
        txtResultat.setFont(new Font("Monospaced", Font.PLAIN, 12));
        txtResultat.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JScrollPane scrollPane = new JScrollPane(txtResultat);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Resultats"));
        add(scrollPane, BorderLayout.CENTER);

        // Panel Inferior: Botons
        JPanel panelBotons = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        Estils.aplicarEstilPanel(panelBotons);

        JButton btnVisualitzar = new JButton("Visualitzar Clusterings");
        Estils.aplicarEstilBoto(btnVisualitzar, false);
        btnVisualitzar.addActionListener(e -> visualitzarClusterings());
        panelBotons.add(btnVisualitzar);

        JButton btnAvaluar = new JButton("Avaluar Clustering");
        Estils.aplicarEstilBoto(btnAvaluar, false);
        btnAvaluar.addActionListener(e -> avaluarClustering());
        panelBotons.add(btnAvaluar);

        JButton btnEsborrar = new JButton("Esborrar Clustering");
        Estils.aplicarEstilBoto(btnEsborrar, false);
        btnEsborrar.addActionListener(e -> esborrarClustering());
        panelBotons.add(btnEsborrar);

        JButton btnExportar = new JButton("Exportar Clustering");
        Estils.aplicarEstilBoto(btnExportar, false);
        btnExportar.addActionListener(e -> exportarClustering());
        panelBotons.add(btnExportar);

        JButton btnTornar = new JButton("Tornar");
        Estils.aplicarEstilBoto(btnTornar, true);
        btnTornar.addActionListener(e -> ctrlPresentacio.sincronitzacioVistaPrincipal());
        panelBotons.add(btnTornar);

        add(panelBotons, BorderLayout.SOUTH);

        // Acció Botó Executar
        btnExecutar.addActionListener(e -> {
            try {
                String selectedEnquesta = (String) cmbEnquesta.getSelectedItem();
                if (selectedEnquesta == null) {
                    JOptionPane.showMessageDialog(this, "Has de seleccionar una enquesta.", "Error",
                            JOptionPane.ERROR_MESSAGE);
                    return;
                }

                int idEnquesta = Integer.parseInt(selectedEnquesta.split(":")[0]);
                int k = Integer.parseInt(txtK.getText());

                if (k < 2) {
                    JOptionPane.showMessageDialog(this, "El nombre de clústers (k) ha de ser com a mínim 2.", "Error",
                            JOptionPane.ERROR_MESSAGE);
                    return;
                }

                String algoritme = (String) cmbAlgoritme.getSelectedItem();
                String distancia = (String) cmbDistancia.getSelectedItem();

                String idClustering = ctrlPresentacio.executarClustering(idEnquesta, k, algoritme, distancia);

                // Automatic evaluation
                double silhouette = ctrlPresentacio.avaluarClustering(idClustering);

                Map<String, Object> info = ctrlPresentacio.obtenirInfoClustering(idClustering);

                StringBuilder sb = new StringBuilder();
                sb.append("Clustering executat correctament!\n");
                sb.append("ID: ").append(idClustering).append("\n");
                sb.append("K: ").append(info.get("k")).append("\n");
                sb.append("Algoritme: ").append(info.get("algoritme")).append("\n");
                sb.append("Silhouette (Automàtica): ").append(silhouette).append("\n");
                sb.append("\nClusters:\n");

                // Format cluster info nicely
                List<Map<String, Object>> clusters = (List<Map<String, Object>>) info.get("clusters");
                for (Map<String, Object> c : clusters) {
                    sb.append("- Cluster ").append(c.get("id")).append(": ").append(c.get("mida"))
                            .append(" individus.\n");
                }

                txtResultat.setText(sb.toString());
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "El valor de k ha de ser un enter vàlid.", "Error",
                        JOptionPane.ERROR_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error executant clustering: " + ex.getMessage(), "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    private void visualitzarClusterings() {
        List<String> ids = ctrlPresentacio.obtenirIdsClusterings();
        if (ids.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No hi ha clusterings disponibles.", "Informació",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        StringBuilder sb = new StringBuilder("Clusterings disponibles:\n\n");
        for (String id : ids) {
            Map<String, Object> info = ctrlPresentacio.obtenirInfoClustering(id);
            sb.append("ID: ").append(id).append("\n");
            sb.append("  K: ").append(info.get("k")).append("\n");
            sb.append("  Algoritme: ").append(info.get("algoritme")).append("\n");
            if (info.containsKey("silhouette")) {
                sb.append("  Silhouette: ").append(info.get("silhouette")).append("\n");
            }
            sb.append("\n");
        }
        txtResultat.setText(sb.toString());
    }

    /**
     * Mètode auxiliar per seleccionar un clustering amb validació.
     * 
     * @param missatge Missatge a mostrar al diàleg
     * @param titol    Títol del diàleg
     * @return ID del clustering seleccionat, o null si no n'hi ha o es cancel·la
     */
    private String seleccionarClustering(String missatge, String titol) {
        List<String> ids = ctrlPresentacio.obtenirIdsClusterings();
        if (ids.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No hi ha clusterings disponibles.", "Informació",
                    JOptionPane.INFORMATION_MESSAGE);
            return null;
        }
        return (String) JOptionPane.showInputDialog(this, missatge, titol,
                JOptionPane.QUESTION_MESSAGE, null, ids.toArray(), ids.get(0));
    }

    private void avaluarClustering() {
        String id = seleccionarClustering("Selecciona un clustering:", "Avaluar Clustering");

        if (id != null) {
            try {
                double silhouette = ctrlPresentacio.avaluarClustering(id);
                JOptionPane.showMessageDialog(this,
                        "Coeficient de Silhouette: " + silhouette,
                        "Avaluació", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error avaluant clustering: " + ex.getMessage(), "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void esborrarClustering() {
        String id = seleccionarClustering("Selecciona un clustering a esborrar:", "Esborrar Clustering");

        if (id != null) {
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Estàs segur que vols esborrar el clustering '" + id + "'?",
                    "Confirmar Eliminació", JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                ctrlPresentacio.esborrarClustering(id);
                JOptionPane.showMessageDialog(this, "Clustering esborrat correctament!");
                txtResultat.setText("");
            }
        }
    }

    private void exportarClustering() {
        String id = seleccionarClustering("Selecciona un clustering a exportar:", "Exportar Clustering");

        if (id != null) {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle("Desar clustering com a CSV");
            fileChooser.setSelectedFile(new java.io.File("clustering_" + id + ".csv"));

            int userSelection = fileChooser.showSaveDialog(this);

            if (userSelection == JFileChooser.APPROVE_OPTION) {
                java.io.File fileToSave = fileChooser.getSelectedFile();
                String rutaFitxer = fileToSave.getAbsolutePath();

                // Assegurar que té extensió .csv
                if (!rutaFitxer.toLowerCase().endsWith(".csv")) {
                    rutaFitxer += ".csv";
                }

                try {
                    ctrlPresentacio.exportarClusteringCSV(id, rutaFitxer);
                    JOptionPane.showMessageDialog(this,
                            "Clustering exportat correctament a:\n" + rutaFitxer,
                            "Èxit", JOptionPane.INFORMATION_MESSAGE);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this,
                            "Error exportant clustering: " + ex.getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                }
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
