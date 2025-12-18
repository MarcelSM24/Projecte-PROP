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

/**
 * Quadre de diàleg modal que permet a l'usuari seleccionar una enquesta
 * d'una llista, amb opcions de filtre per categoria.
 *
 * @author Carles Ramon Fortuny
 */
public class VistaSeleccioEnquesta extends JDialog {

    /** Llista completa de totes les enquestes disponibles per a la selecció. */
    private List<Map<String, Object>> totesEnquestes;

    /** Component de la taula de la GUI que mostra les dades de les enquestes. */
    private JTable taula;

    /** Model de dades de la taula, que gestiona files i columnes. */
    private DefaultTableModel model;

    /** Identificador de l'enquesta seleccionada per l'usuari (null si es cancel·la). */
    private Integer idSeleccionat = null;

    /** Menú desplegable per seleccionar la categoria per al filtratge. */
    private JComboBox<String> cmbCategories;

    /**
     * Constructor del quadre de diàleg.
     *
     * @param parent El frame pare de l'aplicació.
     * @param titol El títol de la finestra.
     * @param enquestes La llista d'enquestes a mostrar.
     */
    public VistaSeleccioEnquesta(Frame parent, String titol, List<Map<String, Object>> enquestes) {
        super(parent, titol, true);
        this.totesEnquestes = new ArrayList<>(enquestes);
        inicialitzarComponents();
    }

    /**
     * Inicialitza i configura tots els components de la interfície gràfica:
     * taula, panells de filtre, botons i estils.
     */
    private void inicialitzarComponents() {
        setSize(700, 500);
        setLocationRelativeTo(getParent());
        setLayout(new BorderLayout());
        Estils.aplicarIconaFinestra(this);

        JPanel panelFiltre = new JPanel(new FlowLayout(FlowLayout.LEFT));
        Estils.aplicarEstilPanel(panelFiltre);

        JLabel lblCategoria = new JLabel("Categoria:");
        Estils.aplicarEstilLabelText(lblCategoria);

        Set<String> categories = new HashSet<>();
        for (Map<String, Object> e : totesEnquestes) {
            categories.add((String) e.get("categoria"));
        }
        cmbCategories = new JComboBox<>(categories.toArray(new String[0]));
        cmbCategories.setBackground(Estils.COLOR_BLANC);
        cmbCategories.setFont(Estils.FONT_TEXT);
        cmbCategories.insertItemAt("", 0);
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

        boolean teDataResposta = !totesEnquestes.isEmpty() && totesEnquestes.get(0).containsKey("dataResposta");
        String[] columnes = teDataResposta
                ? new String[] { "ID", "Títol", "Categoria", "Data Resposta" }
                : new String[] { "ID", "Títol", "Categoria", "Data Creació" };
        model = new DefaultTableModel(columnes, 0) {
            /** Indica si una cel·la de la taula és editable (sempre fals en aquest cas). */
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

    /**
     * Omple el model de la taula amb les dades proporcionades.
     *
     * @param dades Llista de mapes de propietats de les enquestes a mostrar.
     */
    private void actualitzarTaula(List<Map<String, Object>> dades) {
        model.setRowCount(0);
        for (Map<String, Object> e : dades) {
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

    /**
     * Filtra les enquestes de la llista original segons la categoria seleccionada
     * al menú desplegableCategories i actualitza la taula.
     */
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

    /**
     * Neteja el filtre de categoria i torna a mostrar totes les enquestes.
     */
    private void netejarFiltre() {
        cmbCategories.setSelectedIndex(0);
        actualitzarTaula(totesEnquestes);
    }

    /**
     * Processa la selecció de l'usuari a la taula.
     * Si hi ha una fila seleccionada, n'extreu l'ID i tanca el diàleg.
     * Alerta a l'usuari si no ha seleccionat cap fila.
     */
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

    /**
     * Retorna l'identificador de l'enquesta que ha estat seleccionada per l'usuari.
     * @return L'ID de l'enquesta seleccionada, o null si s'ha cancel·lat la selecció.
     */
    public Integer getIdSeleccionat() {
        return idSeleccionat;
    }
}