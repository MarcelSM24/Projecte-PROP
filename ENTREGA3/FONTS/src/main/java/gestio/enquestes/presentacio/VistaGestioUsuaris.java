package gestio.enquestes.presentacio;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.Map;

/**
 * Vista per a la gestió integral dels usuaris del sistema (Administradors i
 * Contestadors).
 * 
 * Responsabilitats:
 * - Visualitzar llistats separats d'administradors i contestadors.
 * - Proporcionar interfície per a la creació de nous contestadors.
 * - Permetre la modificació de dades d'usuaris existents.
 * - Gestionar l'eliminació de contestadors.
 * - Interactuar amb el controlador de presentació per persistir els canvis.
 * 
 * Hereta de JFrame per proporcionar la finestra gràfica.
 * 
 * @author Victor Salinas
 */
public class VistaGestioUsuaris extends JFrame {

    private CtrlPresentacio ctrlPresentacio;
    private JTable taulaAdministradors;
    private JTable taulaContestadors;

    private DefaultTableModel modelAdministradors;
    private DefaultTableModel modelContestadors;
    private JTabbedPane tabbedPane;

    /**
     * Constructor de la vista.
     * 
     * @param ctrlPresentacio Referència al controlador de presentació.
     */
    public VistaGestioUsuaris(CtrlPresentacio ctrlPresentacio) {
        this.ctrlPresentacio = ctrlPresentacio;
        inicialitzarComponents();
    }

    /**
     * Inicialitza els components de la interfície gràfica.
     * Configura les pestanyes per a administradors i contestadors.
     */
    private void inicialitzarComponents() {
        setTitle("Gestió d'Usuaris");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        Estils.aplicarIconaFinestra(this);

        // Panel Superior: Títol
        JPanel panelTitol = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 20));
        Estils.aplicarEstilPanel(panelTitol);
        JLabel lblTitol = new JLabel("Gestió d'Usuaris");
        Estils.aplicarEstilLabelTitol(lblTitol);
        panelTitol.add(lblTitol);
        add(panelTitol, BorderLayout.NORTH);

        // Panel Central: Taules amb pestanyes
        tabbedPane = new JTabbedPane();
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

        JButton btnCrearContestador = new JButton("Crear Contestador");
        Estils.aplicarEstilBoto(btnCrearContestador, false);
        btnCrearContestador.addActionListener(e -> mostrarDialegCrearContestador());
        panelBotons.add(btnCrearContestador);

        JButton btnModificar = new JButton("Modificar Usuari");
        Estils.aplicarEstilBoto(btnModificar, false);
        btnModificar.addActionListener(e -> mostrarDialegModificarUsuari());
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

    /**
     * Crea i configura una JTable amb el model especificat.
     * 
     * @param model Model de dades per a la taula.
     * @return La JTable configurada.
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
        return taula;
    }

    /**
     * Actualitza les dades de les taules d'administradors i contestadors
     * recuperant la informació del controlador.
     */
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

    /**
     * Mostra un diàleg per a la creació d'un nou contestador.
     */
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
                "Nom:", txtNom,
                "Email:", txtEmail,
                "Password:", txtPassword
        };

        int option = JOptionPane.showConfirmDialog(this, message, "Crear Contestador", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            try {
                ctrlPresentacio.crearContestador(
                        null,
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

    /**
     * Fa visible la vista i actualitza les dades.
     */
    public void ferVisible() {
        actualitzarDades();
        setVisible(true);
    }

    /**
     * Amaga la vista.
     */
    public void ferInvisible() {
        setVisible(false);
    }

    /**
     * Mostra un diàleg per modificar les dades de l'usuari seleccionat.
     * Verifica permisos si s'intenta modificar un administrador.
     */
    private void mostrarDialegModificarUsuari() {
        // Determinar quina taula té el focus o selecció
        boolean esAdmin = tabbedPane.getSelectedIndex() == 0;
        JTable taulaActual = esAdmin ? taulaAdministradors : taulaContestadors;
        DefaultTableModel modelActual = esAdmin ? modelAdministradors : modelContestadors;

        int filaSeleccionada = taulaActual.getSelectedRow();
        if (filaSeleccionada == -1) {
            JOptionPane.showMessageDialog(this, "Si us plau, selecciona un usuari per modificar.",
                    "Avís", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String emailActual = (String) modelActual.getValueAt(filaSeleccionada, 2);
        String nomActual = (String) modelActual.getValueAt(filaSeleccionada, 1);
        String adminEmail = ctrlPresentacio.getEmailUsuariAutenticat();

        // Si és admin, verificar que sigui el mateix usuari
        if (esAdmin && !emailActual.equals(adminEmail)) {
            JOptionPane.showMessageDialog(this, "Només pots modificar el teu propi perfil d'administrador.",
                    "Accés denegat", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JTextField txtNom = new JTextField(nomActual);
        Estils.aplicarEstilTextField(txtNom);
        JTextField txtEmail = new JTextField(emailActual);
        Estils.aplicarEstilTextField(txtEmail);
        JPasswordField txtPassword = new JPasswordField();
        Estils.aplicarEstilTextField(txtPassword);

        Object[] message = {
                "Nom:", txtNom,
                "Email:", txtEmail,
                "Nova Password (deixa en blanc per no canviar):", txtPassword
        };

        int option = JOptionPane.showConfirmDialog(this, message, "Modificar Usuari",
                JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            try {
                String nouNom = txtNom.getText().trim().isEmpty() ? null : txtNom.getText();
                String nouEmail = txtEmail.getText().trim().isEmpty() ? null : txtEmail.getText();
                String nouPassword = txtPassword.getPassword().length == 0 ? null
                        : new String(txtPassword.getPassword());

                ctrlPresentacio.modificarUsuari(adminEmail, emailActual, nouNom, nouEmail, nouPassword);
                JOptionPane.showMessageDialog(this, "Usuari modificat correctament!");
                actualitzarDades();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
     * Elimina el contestador seleccionat després de demanar confirmació.
     */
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
                // Utilitzem l'email de l'usuari autenticat com a requestor
                String adminEmail = ctrlPresentacio.getEmailUsuariAutenticat();
                ctrlPresentacio.eliminarUsuari(adminEmail, email);
                JOptionPane.showMessageDialog(this, "Contestador eliminat correctament!");
                actualitzarDades();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
