package gestio.enquestes.presentacio;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.Map;

/**
 * Vista per a la gestió de categories.
 */
public class VistaGestioCategories extends JFrame {

    private CtrlPresentacio ctrlPresentacio;
    private JTable taulaCategories;
    private DefaultTableModel modelCategories;

    public VistaGestioCategories(CtrlPresentacio ctrlPresentacio) {
        this.ctrlPresentacio = ctrlPresentacio;
        inicialitzarComponents();
    }

    private void inicialitzarComponents() {
        setTitle("Gestió de Categories");
        setSize(700, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Panel Superior: Títol
        JPanel panelTitol = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 20));
        Estils.aplicarEstilPanel(panelTitol);
        JLabel lblTitol = new JLabel("Gestió de Categories");
        Estils.aplicarEstilLabelTitol(lblTitol);
        panelTitol.add(lblTitol);
        add(panelTitol, BorderLayout.NORTH);

        // Panel Central: Taula de Categories
        String[] columnes = { "Nom", "Descripció" };
        modelCategories = new DefaultTableModel(columnes, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        taulaCategories = new JTable(modelCategories);
        taulaCategories.setFillsViewportHeight(true);
        taulaCategories.setRowHeight(30);
        taulaCategories.setFont(Estils.FONT_TEXT);
        taulaCategories.getTableHeader().setFont(Estils.FONT_BOTO);
        taulaCategories.getTableHeader().setBackground(Estils.COLOR_PRIMARI);
        taulaCategories.getTableHeader().setForeground(Estils.COLOR_BLANC);
        taulaCategories.setSelectionBackground(Estils.COLOR_PRIMARI_FOSC);
        taulaCategories.setSelectionForeground(Estils.COLOR_BLANC);

        JScrollPane scrollPane = new JScrollPane(taulaCategories);
        scrollPane.getViewport().setBackground(Estils.COLOR_SECUNDARI);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 20));
        add(scrollPane, BorderLayout.CENTER);

        // Panel Inferior: Botons
        JPanel panelBotons = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 20));
        Estils.aplicarEstilPanel(panelBotons);

        JButton btnCrear = new JButton("Crear Categoria");
        Estils.aplicarEstilBoto(btnCrear, false);
        btnCrear.addActionListener(e -> mostrarDialegCrearCategoria());
        panelBotons.add(btnCrear);

        JButton btnModificar = new JButton("Modificar Categoria");
        Estils.aplicarEstilBoto(btnModificar, false);
        btnModificar.addActionListener(e -> mostrarDialegModificarCategoria());
        panelBotons.add(btnModificar);

        JButton btnEliminar = new JButton("Eliminar Categoria");
        Estils.aplicarEstilBoto(btnEliminar, false);
        btnEliminar.addActionListener(e -> eliminarCategoria());
        panelBotons.add(btnEliminar);

        JButton btnTornar = new JButton("Tornar");
        Estils.aplicarEstilBoto(btnTornar, true);
        btnTornar.addActionListener(e -> ctrlPresentacio.sincronitzacioVistaPrincipal());
        panelBotons.add(btnTornar);

        add(panelBotons, BorderLayout.SOUTH);

        actualitzarDades();
    }

    private void actualitzarDades() {
        modelCategories.setRowCount(0);
        List<Map<String, Object>> categories = ctrlPresentacio.obtenirTotesCategories();
        for (Map<String, Object> cat : categories) {
            modelCategories.addRow(new Object[] {
                    cat.get("nom"),
                    cat.get("descripcio")
            });
        }
    }

    private void mostrarDialegCrearCategoria() {
        JTextField txtNom = new JTextField();
        Estils.aplicarEstilTextField(txtNom);
        JTextField txtDescripcio = new JTextField();
        Estils.aplicarEstilTextField(txtDescripcio);

        Object[] message = {
                "Nom:", txtNom,
                "Descripció:", txtDescripcio
        };

        int option = JOptionPane.showConfirmDialog(this, message, "Crear Categoria", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            try {
                ctrlPresentacio.crearCategoria(txtNom.getText(), txtDescripcio.getText());
                JOptionPane.showMessageDialog(this, "Categoria creada correctament!");
                actualitzarDades();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void mostrarDialegModificarCategoria() {
        int selectedRow = taulaCategories.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Selecciona una categoria primer!", "Avís",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        String nomActual = (String) modelCategories.getValueAt(selectedRow, 0);
        String descripcioActual = (String) modelCategories.getValueAt(selectedRow, 1);

        JTextField txtNouNom = new JTextField(nomActual);
        Estils.aplicarEstilTextField(txtNouNom);
        JTextField txtNovaDescripcio = new JTextField(descripcioActual);
        Estils.aplicarEstilTextField(txtNovaDescripcio);

        Object[] message = {
                "Nou Nom:", txtNouNom,
                "Nova Descripció:", txtNovaDescripcio
        };

        int option = JOptionPane.showConfirmDialog(this, message, "Modificar Categoria",
                JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            try {
                ctrlPresentacio.modificarCategoria(nomActual, txtNouNom.getText(), txtNovaDescripcio.getText());
                JOptionPane.showMessageDialog(this, "Categoria modificada correctament!");
                actualitzarDades();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void eliminarCategoria() {
        int selectedRow = taulaCategories.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Selecciona una categoria primer!", "Avís",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        String nom = (String) modelCategories.getValueAt(selectedRow, 0);
        int confirm = JOptionPane.showConfirmDialog(this,
                "Estàs segur que vols eliminar la categoria '" + nom + "'?",
                "Confirmar Eliminació", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                ctrlPresentacio.eliminarCategoria(nom);
                JOptionPane.showMessageDialog(this, "Categoria eliminada correctament!");
                actualitzarDades();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public void ferVisible() {
        actualitzarDades();
        setVisible(true);
    }

    public void ferInvisible() {
        setVisible(false);
    }
}
