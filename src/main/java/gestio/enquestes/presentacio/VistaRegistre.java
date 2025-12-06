package gestio.enquestes.presentacio;

import javax.swing.*;
import java.awt.*;

/**
 * Vista per al registre de nous usuaris.
 */
public class VistaRegistre extends JFrame {

    private CtrlPresentacio ctrlPresentacio;
    private JTextField txtId;
    private JTextField txtNom;
    private JTextField txtEmail;
    private JPasswordField txtPassword;
    private JPasswordField txtConfirmarPassword;
    private JComboBox<String> cmbTipusUsuari;
    private JTextField txtCodiAdmin;
    private JLabel lblCodiAdmin;

    public VistaRegistre(CtrlPresentacio ctrlPresentacio) {
        this.ctrlPresentacio = ctrlPresentacio;
        inicialitzarComponents();
    }

    private void inicialitzarComponents() {
        setTitle("Registre - Sistema de Gestió d'Enquestes");
        setSize(550, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Panel Principal
        JPanel panelPrincipal = new JPanel(new GridBagLayout());
        Estils.aplicarEstilPanel(panelPrincipal);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Títol
        JLabel lblTitol = new JLabel("Crear Compte", SwingConstants.CENTER);
        Estils.aplicarEstilLabelTitol(lblTitol);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        panelPrincipal.add(lblTitol, gbc);

        gbc.gridwidth = 1;

        // Tipus d'usuari
        gbc.gridy = 1;
        gbc.gridx = 0;
        JLabel lblTipus = new JLabel("Tipus d'usuari:");
        lblTipus.setFont(Estils.FONT_TEXT);
        lblTipus.setForeground(Estils.COLOR_TEXT);
        panelPrincipal.add(lblTipus, gbc);

        gbc.gridx = 1;
        String[] tipusUsuaris = { "Contestador", "Administrador" };
        cmbTipusUsuari = new JComboBox<>(tipusUsuaris);
        cmbTipusUsuari.setFont(Estils.FONT_TEXT);
        cmbTipusUsuari.addActionListener(e -> actualitzarCampsAdministrador());
        panelPrincipal.add(cmbTipusUsuari, gbc);

        // ID
        gbc.gridy = 2;
        gbc.gridx = 0;
        JLabel lblId = new JLabel("ID:");
        lblId.setFont(Estils.FONT_TEXT);
        lblId.setForeground(Estils.COLOR_TEXT);
        panelPrincipal.add(lblId, gbc);

        gbc.gridx = 1;
        txtId = new JTextField(20);
        Estils.aplicarEstilTextField(txtId);
        panelPrincipal.add(txtId, gbc);

        // Nom
        gbc.gridy = 3;
        gbc.gridx = 0;
        JLabel lblNom = new JLabel("Nom:");
        lblNom.setFont(Estils.FONT_TEXT);
        lblNom.setForeground(Estils.COLOR_TEXT);
        panelPrincipal.add(lblNom, gbc);

        gbc.gridx = 1;
        txtNom = new JTextField(20);
        Estils.aplicarEstilTextField(txtNom);
        panelPrincipal.add(txtNom, gbc);

        // Email
        gbc.gridy = 4;
        gbc.gridx = 0;
        JLabel lblEmail = new JLabel("Email:");
        lblEmail.setFont(Estils.FONT_TEXT);
        lblEmail.setForeground(Estils.COLOR_TEXT);
        panelPrincipal.add(lblEmail, gbc);

        gbc.gridx = 1;
        txtEmail = new JTextField(20);
        Estils.aplicarEstilTextField(txtEmail);
        panelPrincipal.add(txtEmail, gbc);

        // Password
        gbc.gridy = 5;
        gbc.gridx = 0;
        JLabel lblPassword = new JLabel("Contrasenya:");
        lblPassword.setFont(Estils.FONT_TEXT);
        lblPassword.setForeground(Estils.COLOR_TEXT);
        panelPrincipal.add(lblPassword, gbc);

        gbc.gridx = 1;
        txtPassword = new JPasswordField(20);
        Estils.aplicarEstilTextField(txtPassword);
        panelPrincipal.add(txtPassword, gbc);

        // Confirmar Password
        gbc.gridy = 6;
        gbc.gridx = 0;
        JLabel lblConfirmar = new JLabel("Confirmar:");
        lblConfirmar.setFont(Estils.FONT_TEXT);
        lblConfirmar.setForeground(Estils.COLOR_TEXT);
        panelPrincipal.add(lblConfirmar, gbc);

        gbc.gridx = 1;
        txtConfirmarPassword = new JPasswordField(20);
        Estils.aplicarEstilTextField(txtConfirmarPassword);
        panelPrincipal.add(txtConfirmarPassword, gbc);

        // Codi Admin (només per administradors)
        gbc.gridy = 7;
        gbc.gridx = 0;
        lblCodiAdmin = new JLabel("Codi Admin:");
        lblCodiAdmin.setFont(Estils.FONT_TEXT);
        lblCodiAdmin.setForeground(Estils.COLOR_TEXT);
        lblCodiAdmin.setVisible(false);
        panelPrincipal.add(lblCodiAdmin, gbc);

        gbc.gridx = 1;
        txtCodiAdmin = new JTextField(20);
        Estils.aplicarEstilTextField(txtCodiAdmin);
        txtCodiAdmin.setVisible(false);
        panelPrincipal.add(txtCodiAdmin, gbc);

        // Botons
        gbc.gridy = 8;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        JPanel panelBotons = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        panelBotons.setBackground(Estils.COLOR_SECUNDARI);

        JButton btnRegistrar = new JButton("Registrar-se");
        Estils.aplicarEstilBoto(btnRegistrar, false);
        btnRegistrar.addActionListener(e -> registrarUsuari());
        panelBotons.add(btnRegistrar);

        JButton btnTornar = new JButton("Tornar al Login");
        Estils.aplicarEstilBoto(btnTornar, true);
        btnTornar.addActionListener(e -> ctrlPresentacio.sincronitzacioVistaLogin());
        panelBotons.add(btnTornar);

        panelPrincipal.add(panelBotons, gbc);

        add(panelPrincipal, BorderLayout.CENTER);
    }

    private void actualitzarCampsAdministrador() {
        boolean esAdmin = cmbTipusUsuari.getSelectedItem().equals("Administrador");
        lblCodiAdmin.setVisible(esAdmin);
        txtCodiAdmin.setVisible(esAdmin);
    }

    private void registrarUsuari() {
        String id = txtId.getText().trim();
        String nom = txtNom.getText().trim();
        String email = txtEmail.getText().trim();
        String password = new String(txtPassword.getPassword());
        String confirmarPassword = new String(txtConfirmarPassword.getPassword());
        String tipusUsuari = (String) cmbTipusUsuari.getSelectedItem();

        // Validacions
        if (id.isEmpty() || nom.isEmpty() || email.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Si us plau, omple tots els camps obligatoris.",
                    "Camps buits",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!password.equals(confirmarPassword)) {
            JOptionPane.showMessageDialog(this,
                    "Les contrasenyes no coincideixen.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            txtPassword.setText("");
            txtConfirmarPassword.setText("");
            return;
        }

        try {
            if (tipusUsuari.equals("Administrador")) {
                String codiAdmin = txtCodiAdmin.getText().trim();
                if (codiAdmin.isEmpty()) {
                    JOptionPane.showMessageDialog(this,
                            "El codi d'administrador és obligatori.",
                            "Camp buit",
                            JOptionPane.WARNING_MESSAGE);
                    return;
                }
                ctrlPresentacio.crearAdministrador(id, nom, email, password, codiAdmin);
            } else {
                ctrlPresentacio.crearContestador(id, nom, email, password);
            }

            JOptionPane.showMessageDialog(this,
                    "Usuari creat correctament!\nJa pots iniciar sessió.",
                    "Registre exitós",
                    JOptionPane.INFORMATION_MESSAGE);

            ctrlPresentacio.sincronitzacioVistaLogin();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Error al crear l'usuari: " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    public void ferVisible() {
        // Netejar camps
        txtId.setText("");
        txtNom.setText("");
        txtEmail.setText("");
        txtPassword.setText("");
        txtConfirmarPassword.setText("");
        txtCodiAdmin.setText("");
        cmbTipusUsuari.setSelectedIndex(0);
        actualitzarCampsAdministrador();
        setVisible(true);
    }

    public void ferInvisible() {
        setVisible(false);
    }
}
