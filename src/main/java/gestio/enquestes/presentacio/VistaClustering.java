package gestio.enquestes.presentacio;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.Map;

/**
 * Vista gràfica encarregada de la gestió dels clusterings.
 * <p>
 * Aquesta classe permet visualitzar tots els clusterings existents,
 * crear-ne de nous, eliminar-ne i consultar informació detallada.
 * Forma part de la capa de presentació i es comunica amb
 * {@link CtrlPresentacio} per executar les operacions corresponents.
 * </p>
 *
 * @author Pol Ormad
 */
public class VistaClustering extends JFrame {

    /**
     * Controlador de presentació associat a la vista.
     */
    private CtrlPresentacio ctrlPresentacio;

    /**
     * Taula que mostra la informació dels clusterings.
     */
    private JTable taulaClusterings;

    /**
     * Model de dades de la taula de clusterings.
     */
    private DefaultTableModel modelClusterings;

    /**
     * Constructor de la vista de clusterings.
     *
     * @param ctrlPresentacio controlador de presentació
     */
    public VistaClustering(CtrlPresentacio ctrlPresentacio) {
        this.ctrlPresentacio = ctrlPresentacio;
        inicialitzarComponents();
    }

    /**
     * Inicialitza i configura tots els components gràfics de la finestra.
     */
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

    /**
     * Crea i configura una taula Swing amb l'estil de l'aplicació.
     *
     * @param model model de dades de la taula
     * @return taula configurada
     */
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

        taula.getColumnModel().getColumn(0).setPreferredWidth(100);
        taula.getColumnModel().getColumn(1).setPreferredWidth(250);
        taula.getColumnModel().getColumn(2).setPreferredWidth(50);
        taula.getColumnModel().getColumn(3).setPreferredWidth(150);
        taula.getColumnModel().getColumn(4).setPreferredWidth(120);
        taula.getColumnModel().getColumn(5).setPreferredWidth(120);

        return taula;
    }

    /**
     * Actualitza les dades mostrades a la taula de clusterings.
     */
    private void actualitzarDades() {
        modelClusterings.setRowCount(0);
        List<String> ids = ctrlPresentacio.obtenirIdsClusterings();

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

                String avaluacioStr = (avaluacio != null)
                        ? String.format("%.4f", avaluacio)
                        : "No avaluat";

                String enquestaStr = "N/A";
                if (idEnquesta != null) {
                    String titol = mapaEnquestes.get(idEnquesta);
                    enquestaStr = (titol != null)
                            ? idEnquesta + ": " + titol
                            : idEnquesta.toString();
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

    /**
     * Mostra el diàleg per crear un nou clustering.
     */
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

        chkKAutomatica.addActionListener(e -> {
            boolean kAutomatica = chkKAutomatica.isSelected();
            txtK.setEnabled(!kAutomatica);
            txtK.setText(kAutomatica ? "" : "2");
        });

        JPanel panelK = new JPanel(new BorderLayout(5, 0));
        Estils.aplicarEstilPanel(panelK);
        panelK.add(txtK, BorderLayout.CENTER);
        panelK.add(chkKAutomatica, BorderLayout.EAST);

        JLabel lblAlgoritme = new JLabel("Algoritme:");
        Estils.aplicarEstilLabelText(lblAlgoritme);
        String[] algoritmes = { "kmeans-random", "kmeans-plusplus", "kmedoids-random",
                "kmedoids-plusplus", "kmeansplusplus-suboptim" };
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
                int idEnquesta = Integer.parseInt(selectedEnquesta.split(":")[0]);

                Integer k = null;
                if (!chkKAutomatica.isSelected()) {
                    k = Integer.parseInt(txtK.getText());
                    if (k < 2) throw new NumberFormatException();
                }

                String algoritme = (String) cmbAlgoritme.getSelectedItem();
                String distancia = (String) cmbDistancia.getSelectedItem();

                String idClustering = ctrlPresentacio.executarClustering(idEnquesta, k, algoritme, distancia);
                double silhouette = ctrlPresentacio.avaluarClustering(idClustering);

                JOptionPane.showMessageDialog(dialeg,
                        "Clustering creat correctament!\nID: " + idClustering +
                                "\nSilhouette: " + String.format("%.4f", silhouette),
                        "Èxit", JOptionPane.INFORMATION_MESSAGE);

                actualitzarDades();
                dialeg.dispose();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialeg, "Error executant clustering: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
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

    /**
     * Elimina el clustering seleccionat a la taula.
     */
    private void eliminarClustering() {
        int filaSeleccionada = taulaClusterings.getSelectedRow();
        if (filaSeleccionada == -1) return;

        String id = (String) modelClusterings.getValueAt(filaSeleccionada, 0);
        if (JOptionPane.showConfirmDialog(this,
                "Estàs segur que vols esborrar el clustering '" + id + "'?",
                "Confirmar Eliminació",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            ctrlPresentacio.esborrarClustering(id);
            actualitzarDades();
        }
    }

    /**
     * Mostra informació detallada del clustering seleccionat.
     */
    private void mostrarInfoDetallada() {
        int filaSeleccionada = taulaClusterings.getSelectedRow();
        if (filaSeleccionada == -1) return;

        String id = (String) modelClusterings.getValueAt(filaSeleccionada, 0);
        Map<String, Object> info = ctrlPresentacio.obtenirInfoClustering(id);

        JTextArea textArea = new JTextArea(info.toString());
        textArea.setEditable(false);
        JOptionPane.showMessageDialog(this, new JScrollPane(textArea),
                "Informació Detallada del Clustering",
                JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Fa visible la finestra.
     */
    public void ferVisible() {
        actualitzarDades();
        setVisible(true);
    }

    /**
     * Oculta la finestra.
     */
    public void ferInvisible() {
        setVisible(false);
    }
}