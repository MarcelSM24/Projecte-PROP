package gestio.enquestes.presentacio;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.Map;

/**
 * Vista per a la gestió d'usuaris (administradors i contestadors).
 */
public class VistaGestioUsuaris extends JFrame {

    private CtrlPresentacio ctrlPresentacio;
    private JTable taulaAdministradors;
    private JTable taulaContestadors;
    private DefaultTableModel modelAdministradors;
    private DefaultTableModel modelContestadors;

    public VistaGestioUsuaris(CtrlPresentacio ctrlPresentacio) {
        this.ctrlPresentacio = ctrlPresentacio;
        inicialitzarComponents();
    }

    private void inicialitzarComponents() {
        setTitle("Gestió d'Usuaris");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Panel Superior: Títol
        JPanel panelTitol = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 20));
        Estils.aplicarEstilPanel(panelTitol);
        JLabel lblTitol = new JLabel("Gestió d'Usuaris");
        Estils.aplicarEstilLabelTitol(lblTitol);
        panelTitol.add(lblTitol);
        add(panelTitol, BorderLayout.NORTH);

        // Panel Central: Taules amb pestanyes
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(Estils.FONT_TEXT);
        tabbedPane.setBackground(Estils.COLOR_SECUNDARI);

        // Taula d'Administradors
        String[] columnesAdmin = { "ID", "Nom", "Email" };
        modelAdministradors = new DefaultTableModel(columnesAdmin, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        taulaAdministradors = crearTaula(modelAdministradors);
        JScrollPane scrollAdmin = new JScrollPane(taulaAdministradors);
        scrollAdmin.getViewport().setBackground(Estils.COLOR_SECUNDARI);
        tabbedPane.addTab("Administradors", scrollAdmin);

        // Taula de Contestadors
        String[] columnesCont = { "ID", "Nom", "Email" };
        modelContestadors = new DefaultTableModel(columnesCont, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        taulaContestadors = crearTaula(modelContestadors);
        JScrollPane scrollCont = new JScrollPane(taulaContestadors);
        scrollCont.getViewport().setBackground(Estils.COLOR_SECUNDARI);
        tabbedPane.addTab("Contestadors", scrollCont);

        add(tabbedPane, BorderLayout.CENTER);

        // Panel Inferior: Botons
        JPanel panelBotons = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 20));
        Estils.aplicarEstilPanel(panelBotons);

        JButton btnCrearAdmin = new JButton("Crear Administrador");
        Estils.aplicarEstilBoto(btnCrearAdmin, false);
        btnCrearAdmin.addActionListener(e -> mostrarDialegCrearAdministrador());
        panelBotons.add(btnCrearAdmin);

        JButton btnCrearContestador = new JButton("Crear Contestador");
        Estils.aplicarEstilBoto(btnCrearContestador, false);
        btnCrearContestador.addActionListener(e -> mostrarDialegCrearContestador());
        panelBotons.add(btnCrearContestador);

        JButton btnModificar = new JButton("Modificar Contestador");
        Estils.aplicarEstilBoto(btnModificar, false);
        btnModificar.addActionListener(e -> mostrarDialegModificarContestador());
        panelBotons.add(btnModificar);

        JButton btnEliminar = new JButton("Eliminar Contestador");
        Estils.aplicarEstilBoto(btnEliminar, true);
        btnEliminar.addActionListener(e -> eliminarContestador());
        panelBotons.add(btnEliminar);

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
        return taula;
    }

    private void actualitzarDades() {
        // Actualitzar administradors
        modelAdministradors.setRowCount(0);
        List<Map<String, Object>> admins = ctrlPresentacio.obtenirTotsAdministradors();
        // Ordenar alfabèticament per nom
        admins.sort((a1, a2) -> ((String) a1.get("nom")).compareToIgnoreCase((String) a2.get("nom")));
        for (Map<String, Object> admin : admins) {
            modelAdministradors.addRow(new Object[] {
                    admin.get("id"),
                    admin.get("nom"),
                    admin.get("email")
            });
        }

        // Actualitzar contestadors
        modelContestadors.setRowCount(0);
        List<Map<String, Object>> contestadors = ctrlPresentacio.obtenirTotsContestadors();
        // Ordenar alfabèticament per nom
        contestadors.sort((c1, c2) -> ((String) c1.get("nom")).compareToIgnoreCase((String) c2.get("nom")));
        for (Map<String, Object> cont : contestadors) {
            modelContestadors.addRow(new Object[] {
                    cont.get("id"),
                    cont.get("nom"),
                    cont.get("email")
            });
        }
    }

    private void mostrarDialegCrearAdministrador() {
        JTextField txtId = new JTextField();
        Estils.aplicarEstilTextField(txtId);
        JTextField txtNom = new JTextField();
        Estils.aplicarEstilTextField(txtNom);
        JTextField txtEmail = new JTextField();
        Estils.aplicarEstilTextField(txtEmail);
        JPasswordField txtPassword = new JPasswordField();
        Estils.aplicarEstilTextField(txtPassword);
        JTextField txtCodiAdmin = new JTextField();
        Estils.aplicarEstilTextField(txtCodiAdmin);

        Object[] message = {
                "ID:", txtId,
                "Nom:", txtNom,
                "Email:", txtEmail,
                "Password:", txtPassword,
                "Codi Admin:", txtCodiAdmin
        };

        int option = JOptionPane.showConfirmDialog(this, message, "Crear Administrador",
                JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            try {
                ctrlPresentacio.crearAdministrador(
                        txtId.getText(),
                        txtNom.getText(),
                        txtEmail.getText(),
                        new String(txtPassword.getPassword()),
                        txtCodiAdmin.getText());
                JOptionPane.showMessageDialog(this, "Administrador creat correctament!");
                actualitzarDades();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void mostrarDialegCrearContestador() {
        JTextField txtId = new JTextField();
        Estils.aplicarEstilTextField(txtId);
        JTextField txtNom = new JTextField();
        Estils.aplicarEstilTextField(txtNom);
        JTextField txtEmail = new JTextField();
        Estils.aplicarEstilTextField(txtEmail);
        JPasswordField txtPassword = new JPasswordField();
        Estils.aplicarEstilTextField(txtPassword);

        Object[] message = {
                "ID:", txtId,
                "Nom:", txtNom,
                "Email:", txtEmail,
                "Password:", txtPassword
        };

        int option = JOptionPane.showConfirmDialog(this, message, "Crear Contestador", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            try {
                ctrlPresentacio.crearContestador(
                        txtId.getText(),
                        txtNom.getText(),
                        txtEmail.getText(),
                        new String(txtPassword.getPassword()));
                JOptionPane.showMessageDialog(this, "Contestador creat correctament!");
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

    private void mostrarDialegModificarContestador() {
        int filaSeleccionada = taulaContestadors.getSelectedRow();
        if (filaSeleccionada == -1) {
            JOptionPane.showMessageDialog(this, "Si us plau, selecciona un contestador per modificar.",
                    "Avís", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String emailActual = (String) modelContestadors.getValueAt(filaSeleccionada, 2);
        String nomActual = (String) modelContestadors.getValueAt(filaSeleccionada, 1);

        JTextField txtNom = new JTextField(nomActual);
        Estils.aplicarEstilTextField(txtNom);
        JTextField txtEmail = new JTextField(emailActual);
        Estils.aplicarEstilTextField(txtEmail);
        JPasswordField txtPassword = new JPasswordField();
        Estils.aplicarEstilTextField(txtPassword);
        JCheckBox chkActiu = new JCheckBox("Actiu", true);
        chkActiu.setFont(Estils.FONT_TEXT);

        Object[] message = {
                "Nom:", txtNom,
                "Email:", txtEmail,
                "Nova Password (deixa en blanc per no canviar):", txtPassword,
                chkActiu
        };

        int option = JOptionPane.showConfirmDialog(this, message, "Modificar Contestador",
                JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            try {
                String nouNom = txtNom.getText().trim().isEmpty() ? null : txtNom.getText();
                String nouEmail = txtEmail.getText().trim().isEmpty() ? null : txtEmail.getText();
                String nouPassword = txtPassword.getPassword().length == 0 ? null
                        : new String(txtPassword.getPassword());
                Boolean nouActiu = chkActiu.isSelected();

                // Utilitzem "admin" com a requestor (en un sistema real, seria l'usuari
                // autenticat)
                ctrlPresentacio.modificarUsuari("admin", emailActual, nouNom, nouEmail, nouPassword, nouActiu);
                JOptionPane.showMessageDialog(this, "Contestador modificat correctament!");
                actualitzarDades();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void eliminarContestador() {
        int filaSeleccionada = taulaContestadors.getSelectedRow();
        if (filaSeleccionada == -1) {
            JOptionPane.showMessageDialog(this, "Si us plau, selecciona un contestador per eliminar.",
                    "Avís", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String email = (String) modelContestadors.getValueAt(filaSeleccionada, 2);
        String nom = (String) modelContestadors.getValueAt(filaSeleccionada, 1);

        int confirmacio = JOptionPane.showConfirmDialog(this,
                "Estàs segur que vols eliminar el contestador '" + nom + "'?",
                "Confirmar Eliminació", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirmacio == JOptionPane.YES_OPTION) {
            try {
                // Utilitzem "admin" com a requestor (en un sistema real, seria l'usuari
                // autenticat)
                ctrlPresentacio.eliminarUsuari("admin", email);
                JOptionPane.showMessageDialog(this, "Contestador eliminat correctament!");
                actualitzarDades();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
