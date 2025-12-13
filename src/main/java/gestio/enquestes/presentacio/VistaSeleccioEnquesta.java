package gestio.enquestes.presentacio;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class VistaSeleccioEnquesta extends JDialog {

    private List<Map<String, Object>> totesEnquestes;
    private JTable taula;
    private DefaultTableModel model;
    private Integer idSeleccionat = null;
    private JComboBox<String> cmbCategories;

    public VistaSeleccioEnquesta(Frame parent, String titol, List<Map<String, Object>> enquestes) {
        super(parent, titol, true);
        this.totesEnquestes = new ArrayList<>(enquestes);
        inicialitzarComponents();
    }

    private void inicialitzarComponents() {
        setSize(700, 500);
        setLocationRelativeTo(getParent());
        setLayout(new BorderLayout());
        Estils.aplicarIconaFinestra(this);


        // Panel de Filtre
        JPanel panelFiltre = new JPanel(new FlowLayout(FlowLayout.LEFT));
        Estils.aplicarEstilPanel(panelFiltre);

        JLabel lblCategoria = new JLabel("Categoria:");
        Estils.aplicarEstilLabelText(lblCategoria);

        // Populate categories
        Set<String> categories = new HashSet<>();
        for (Map<String, Object> e : totesEnquestes) {
            categories.add((String) e.get("categoria"));
        }
        cmbCategories = new JComboBox<>(categories.toArray(new String[0]));
        cmbCategories.setBackground(Estils.COLOR_BLANC);
        cmbCategories.setFont(Estils.FONT_TEXT);
        cmbCategories.insertItemAt("", 0); // Empty option
        cmbCategories.setSelectedIndex(0);

        JButton btnCercar = new JButton("Cercar");
        Estils.aplicarEstilBoto(btnCercar, false);
        btnCercar.addActionListener(e -> filtrar());

        JButton btnNetejar = new JButton("Netejar");
        Estils.aplicarEstilBoto(btnNetejar, false);
        btnNetejar.addActionListener(e -> netejarFiltre());

        panelFiltre.add(lblCategoria);
        panelFiltre.add(cmbCategories);
        panelFiltre.add(btnCercar);
        panelFiltre.add(btnNetejar);

        add(panelFiltre, BorderLayout.NORTH);

        // Taula - detectar si hi ha dataResposta per determinar les columnes
        boolean teDataResposta = !totesEnquestes.isEmpty() && totesEnquestes.get(0).containsKey("dataResposta");
        String[] columnes = teDataResposta 
            ? new String[] { "ID", "Títol", "Categoria", "Data Resposta" }
            : new String[] { "ID", "Títol", "Categoria", "Data Creació" };
        model = new DefaultTableModel(columnes, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        taula = new JTable(model);
        taula.setFillsViewportHeight(true);
        taula.setRowHeight(30);
        taula.setFont(Estils.FONT_TEXT);
        taula.getTableHeader().setFont(Estils.FONT_BOTO.deriveFont(Font.BOLD));
        taula.getTableHeader().setBackground(Estils.COLOR_PRIMARI);
        taula.getTableHeader().setForeground(Estils.COLOR_TEXT);
        taula.setSelectionBackground(Estils.COLOR_PRIMARI_FOSC);
        taula.setSelectionForeground(Estils.COLOR_BLANC);

        JScrollPane scrollPane = new JScrollPane(taula);
        scrollPane.getViewport().setBackground(Estils.COLOR_SECUNDARI);
        add(scrollPane, BorderLayout.CENTER);

        // Panel Botons
        JPanel panelBotons = new JPanel(new FlowLayout(FlowLayout.CENTER));
        Estils.aplicarEstilPanel(panelBotons);

        JButton btnSeleccionar = new JButton("Seleccionar");
        Estils.aplicarEstilBoto(btnSeleccionar, false);
        btnSeleccionar.addActionListener(e -> seleccionar());

        JButton btnTancar = new JButton("Cancel·lar");
        Estils.aplicarEstilBoto(btnTancar, true);
        btnTancar.addActionListener(e -> dispose());

        panelBotons.add(btnSeleccionar);
        panelBotons.add(btnTancar);
        add(panelBotons, BorderLayout.SOUTH);

        actualitzarTaula(totesEnquestes);
    }

    private void actualitzarTaula(List<Map<String, Object>> dades) {
        model.setRowCount(0);
        for (Map<String, Object> e : dades) {
            // Determinar quina data mostrar: dataResposta si existeix, sinó dataCreacio
            String dataMostrar = "";
            if (e.containsKey("dataResposta") && e.get("dataResposta") != null && !e.get("dataResposta").toString().isEmpty()) {
                dataMostrar = e.get("dataResposta").toString();
            } else if (e.containsKey("dataCreacio") && e.get("dataCreacio") != null) {
                dataMostrar = e.get("dataCreacio").toString();
            }
            
            model.addRow(new Object[] { 
                e.get("id"), 
                e.get("titol"), 
                e.get("categoria"),
                dataMostrar
            });
        }
    }

    private void filtrar() {
        String cat = (String) cmbCategories.getSelectedItem();
        if (cat == null || cat.isEmpty()) {
            actualitzarTaula(totesEnquestes);
            return;
        }

        List<Map<String, Object>> filtrades = totesEnquestes.stream()
                .filter(e -> cat.equals(e.get("categoria")))
                .collect(Collectors.toList());
        actualitzarTaula(filtrades);
    }

    private void netejarFiltre() {
        cmbCategories.setSelectedIndex(0);
        actualitzarTaula(totesEnquestes);
    }

    private void seleccionar() {
        int row = taula.getSelectedRow();
        if (row != -1) {
            idSeleccionat = (Integer) model.getValueAt(row, 0);
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Selecciona una enquesta de la taula.", "Avís",
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    public Integer getIdSeleccionat() {
        return idSeleccionat;
    }
}
