package gestio.enquestes.presentacio;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.Map;

/**
 * Vista per a la gestió de categories.
 * Permet visualitzar, crear, modificar i eliminar categories.
 * Adapta la interfície segons si l'usuari és administrador o no.
 *
 * @author Pol Ormad
 */
public class VistaGestioCategories extends JFrame {

    private CtrlPresentacio ctrlPresentacio;
    private JTable taulaCategories;
    private DefaultTableModel modelCategories;

    /**
     * Constructor de la vista de gestió de categories.
     *
     * @param ctrlPresentacio Referència al controlador de presentació.
     */
    public VistaGestioCategories(CtrlPresentacio ctrlPresentacio) {
        this.ctrlPresentacio = ctrlPresentacio;
        inicialitzarComponents();
    }

    /**
     * Inicialitza els components de la interfície gràfica.
     * Configura la taula de categories i els botons d'acció segons el rol de l'usuari.
     */
    private void inicialitzarComponents() {
        // Verificar si l'usuari és administrador
        Map<String, Object> usuari = ctrlPresentacio.getUsuariAutenticat();
        boolean esAdministrador = usuari != null && "Administrador".equals(usuari.get("rol"));

        String titol = esAdministrador ? "Gestió de Categories" : "Consultar Categories";
        setTitle(titol);
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        Estils.aplicarIconaFinestra(this);


        // Panel Superior: Títol
        JPanel panelTitol = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 20));
        Estils.aplicarEstilPanel(panelTitol);
        JLabel lblTitol = new JLabel(titol);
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
        taulaCategories.getTableHeader().setFont(Estils.FONT_BOTO.deriveFont(Font.BOLD));
        taulaCategories.getTableHeader().setBackground(Estils.COLOR_PRIMARI);
        taulaCategories.getTableHeader().setForeground(Estils.COLOR_TEXT);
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
        btnCrear.setEnabled(esAdministrador);
        panelBotons.add(btnCrear);

        JButton btnModificar = new JButton("Modificar Categoria");
        Estils.aplicarEstilBoto(btnModificar, false);
        btnModificar.addActionListener(e -> mostrarDialegModificarCategoria());
        btnModificar.setEnabled(esAdministrador);
        panelBotons.add(btnModificar);

        JButton btnEliminar = new JButton("Eliminar Categoria");
        Estils.aplicarEstilBoto(btnEliminar, false);
        btnEliminar.addActionListener(e -> eliminarCategoria());
        btnEliminar.setEnabled(esAdministrador);
        panelBotons.add(btnEliminar);

        JButton btnTornar = new JButton("Tornar");
        Estils.aplicarEstilBoto(btnTornar, true);
        btnTornar.addActionListener(e -> ctrlPresentacio.sincronitzacioVistaPrincipal());
        panelBotons.add(btnTornar);

        // Missatge informatiu per a contestadors
        if (!esAdministrador) {
            JLabel lblInfo = new JLabel("Mode només lectura - Només els administradors poden modificar categories");
            lblInfo.setFont(Estils.FONT_TEXT.deriveFont(12f));
            lblInfo.setForeground(Estils.COLOR_ACCENT);
            panelBotons.add(lblInfo);
        }

        add(panelBotons, BorderLayout.SOUTH);

        actualitzarDades();
    }

    /**
     * Actualitza les dades de la taula de categories.
     * Recupera la llista de categories del controlador i les mostra ordenades alfabèticament.
     */
    private void actualitzarDades() {
        modelCategories.setRowCount(0);
        List<Map<String, Object>> categories = ctrlPresentacio.obtenirTotesCategories();

        // Ordenar alfabèticament per nom
        categories.sort((c1, c2) -> {
            String nom1 = (String) c1.get("nom");
            String nom2 = (String) c2.get("nom");
            return nom1.compareToIgnoreCase(nom2);
        });

        for (Map<String, Object> cat : categories) {
            modelCategories.addRow(new Object[] {
                    cat.get("nom"),
                    cat.get("descripcio")
            });
        }
    }

    /**
     * Mostra un diàleg per crear una nova categoria.
     * Gestiona la interacció amb l'usuari i crida al controlador per crear la categoria.
     */
    private void mostrarDialegCrearCategoria() {
        JTextField txtNom = new JTextField();
        Estils.aplicarEstilTextField(txtNom);
        JTextField txtDescripcio = new JTextField();
        Estils.aplicarEstilTextField(txtDescripcio);

        Object[] message = {
                "Nom:", txtNom,
                "Descripció:", txtDescripcio
        };

        boolean creacioExitosa = false;
        while (!creacioExitosa) {
            int option = JOptionPane.showConfirmDialog(this, message, "Crear Categoria", JOptionPane.OK_CANCEL_OPTION);

            if (option == JOptionPane.OK_OPTION) {
                try {
                    ctrlPresentacio.crearCategoria(txtNom.getText(), txtDescripcio.getText());
                    JOptionPane.showMessageDialog(this, "Categoria creada correctament!");
                    actualitzarDades();
                    creacioExitosa = true;
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error",
                            JOptionPane.ERROR_MESSAGE);
                    // Netejar només el camp Nom després de l'error
                    txtNom.setText("");
                    // El diàleg es tornarà a mostrar amb la descripció mantinguda
                }
            } else {
                // L'usuari ha cancel·lat
                break;
            }
        }
    }

    /**
     * Mostra un diàleg per modificar la categoria seleccionada.
     * Gestiona la interacció amb l'usuari i crida al controlador per aplicar els canvis.
     */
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

        boolean modificacioExitosa = false;
        while (!modificacioExitosa) {
            int option = JOptionPane.showConfirmDialog(this, message, "Modificar Categoria",
                    JOptionPane.OK_CANCEL_OPTION);

            if (option == JOptionPane.OK_OPTION) {
                try {
                    ctrlPresentacio.modificarCategoria(nomActual, txtNouNom.getText(), txtNovaDescripcio.getText());
                    JOptionPane.showMessageDialog(this, "Categoria modificada correctament!");
                    actualitzarDades();
                    modificacioExitosa = true;
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error",
                            JOptionPane.ERROR_MESSAGE);
                    // Restaurar el nom original després de l'error
                    txtNouNom.setText(nomActual);
                    // El diàleg es tornarà a mostrar amb el nom original
                }
            } else {
                // L'usuari ha cancel·lat
                break;
            }
        }
    }

    /**
     * Elimina la categoria seleccionada després de demanar confirmació.
     */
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

    /**
     * Fa visible la finestra i actualitza les dades mostrades.
     */
    public void ferVisible() {
        actualitzarDades();
        setVisible(true);
    }

    /**
     * Amaga la finestra.
     */
    public void ferInvisible() {
        setVisible(false);
    }
}
