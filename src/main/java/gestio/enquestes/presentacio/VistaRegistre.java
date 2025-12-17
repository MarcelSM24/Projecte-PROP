package gestio.enquestes.presentacio;

import javax.swing.*;
import java.awt.*;

/**
 * Vista per al registre de nous usuaris al sistema.
 * 
 * Responsabilitats:
 * - Recollir les dades necessàries per a crear un nou usuari (nom, email,
 * contrasenya, tipus).
 * - Validar l'entrada de l'usuari (camps buits, coincidència de contrasenyes).
 * - Comunicar-se amb el controlador de presentació per efectuar el registre.
 * - Gestionar la navegació de retorn al login.
 * 
 * Hereta de JFrame per proporcionar la finestra gràfica.
 * 
 * @author Victor Salinas
 */
public class VistaRegistre extends JFrame {

    private CtrlPresentacio ctrlPresentacio;
    private JTextField txtNom;
    private JTextField txtEmail;
    private JPasswordField txtPassword;
    private JPasswordField txtConfirmarPassword;
    private JComboBox<String> cmbTipusUsuari;

    /**
     * Constructor de la vista de registre.
     * 
     * @param ctrlPresentacio Referència al controlador de presentació.
     */
    public VistaRegistre(CtrlPresentacio ctrlPresentacio) {
        this.ctrlPresentacio = ctrlPresentacio;
        inicialitzarComponents();
    }

    /**
     * Inicialitza els components del formulari de registre.
     */
    private void inicialitzarComponents() {
        setTitle("Registre - Sistema de Gestió d'Enquestes");
        setSize(550, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        Estils.aplicarIconaFinestra(this);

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
        panelPrincipal.add(cmbTipusUsuari, gbc);

        // Nom
        gbc.gridy = 2;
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
        gbc.gridy = 3;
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
        gbc.gridy = 4;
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
        gbc.gridy = 5;
        gbc.gridx = 0;
        JLabel lblConfirmar = new JLabel("Confirmar:");
        lblConfirmar.setFont(Estils.FONT_TEXT);
        lblConfirmar.setForeground(Estils.COLOR_TEXT);
        panelPrincipal.add(lblConfirmar, gbc);

        gbc.gridx = 1;
        txtConfirmarPassword = new JPasswordField(20);
        Estils.aplicarEstilTextField(txtConfirmarPassword);
        panelPrincipal.add(txtConfirmarPassword, gbc);

        // Botons
        gbc.gridy = 6;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        JPanel panelBotons = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        panelBotons.setBackground(Estils.COLOR_SECUNDARI);

        JButton btnTornar = new JButton("Tornar");
        Estils.aplicarEstilBoto(btnTornar, true);
        btnTornar.addActionListener(e -> ctrlPresentacio.sincronitzacioVistaLogin());
        panelBotons.add(btnTornar);

        JButton btnRegistrar = new JButton("Registrar-se");
        Estils.aplicarEstilBoto(btnRegistrar, false);
        btnRegistrar.addActionListener(e -> registrarUsuari());
        panelBotons.add(btnRegistrar);

        panelPrincipal.add(panelBotons, gbc);

        add(panelPrincipal, BorderLayout.CENTER);
    }

    /**
     * Recull les dades del formulari, les valida i sol·licita el registre al
     * controlador.
     */
    private void registrarUsuari() {
        String nom = txtNom.getText().trim();
        String email = txtEmail.getText().trim();
        String password = new String(txtPassword.getPassword());
        String confirmarPassword = new String(txtConfirmarPassword.getPassword());
        String tipusUsuari = (String) cmbTipusUsuari.getSelectedItem();

        // Validacions
        if (nom.isEmpty() || email.isEmpty() || password.isEmpty()) {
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
                ctrlPresentacio.crearAdministrador(null, nom, email, password);
            } else {
                ctrlPresentacio.crearContestador(null, nom, email, password);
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

    /**
     * Fa visible la vista i neteja els camps del formulari.
     */
    public void ferVisible() {
        // Netejar camps
        txtNom.setText("");
        txtEmail.setText("");
        txtPassword.setText("");
        txtConfirmarPassword.setText("");
        cmbTipusUsuari.setSelectedIndex(0);
        setVisible(true);
    }

    /**
     * Amaga la vista.
     */
    public void ferInvisible() {
        setVisible(false);
    }
}
