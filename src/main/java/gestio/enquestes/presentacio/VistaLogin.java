package gestio.enquestes.presentacio;

import javax.swing.*;
import java.awt.*;
import java.util.Map;

/**
 * Vista d'autenticació per a l'accés al sistema.
 * 
 * Responsabilitats:
 * - Capturar les credencials de l'usuari (email i contrasenya).
 * - Validar que els camps no estiguin buits.
 * - Delegar l'autenticació al controlador de presentació.
 * - Proporcionar accés a la vista de registre per a nous usuaris.
 * 
 * Hereta de JFrame per proporcionar la finestra gràfica.
 * 
 * @author Victor Salinas
 */
public class VistaLogin extends JFrame {

    private CtrlPresentacio ctrlPresentacio;
    private JTextField txtEmail;
    private JPasswordField txtPassword;

    /**
     * Constructor de la vista de login.
     * 
     * @param ctrlPresentacio Referència al controlador de presentació.
     */
    public VistaLogin(CtrlPresentacio ctrlPresentacio) {
        this.ctrlPresentacio = ctrlPresentacio;
        inicialitzarComponents();
    }

    /**
     * Inicialitza els components del formulari d'inici de sessió.
     */
    private void inicialitzarComponents() {
        setTitle("Iniciar Sessió - Sistema de Gestió d'Enquestes");
        setSize(500, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        Estils.aplicarIconaFinestra(this);

        // Botó Ajuda 
        JButton btnAjuda = new JButton("") { // Text buit, el pintem manualment
            @Override
            protected void paintComponent(Graphics g) {
                if (getModel().isArmed()) {
                    g.setColor(Color.LIGHT_GRAY);
                } else {
                    g.setColor(getBackground());
                }
                g.fillOval(0, 0, getSize().width - 1, getSize().height - 1);

                // Pintar la ? manualment centrada
                g.setColor(getForeground());
                FontMetrics fm = g.getFontMetrics();
                String text = "?";
                int textWidth = fm.stringWidth(text);
                int textHeight = fm.getAscent();
                // Calcular posició centrada (ajustant visualment)
                int x = (getSize().width - textWidth) / 2;
                int y = (getSize().height + textHeight) / 2 - 2;
                g.drawString(text, x, y);
            }

            @Override
            protected void paintBorder(Graphics g) {
                g.setColor(getForeground());
                // Dibuixem la vora circular normal (1px)
                g.drawOval(0, 0, getSize().width - 1, getSize().height - 1);
            }

            @Override
            public boolean contains(int x, int y) {
                // Per detectar clicks només dins el cercle
                int radius = getSize().width / 2;
                return Math.pow(x - radius, 2) + Math.pow(y - radius, 2) < Math.pow(radius, 2);
            }
        };
        btnAjuda.setFont(new Font("Arial", Font.BOLD, 14));
        btnAjuda.setForeground(Color.BLACK);
        btnAjuda.setBackground(Color.WHITE);
        btnAjuda.setContentAreaFilled(false);
        btnAjuda.setFocusPainted(false);
        btnAjuda.setBorderPainted(false); // Ho fem manualment a paintBorder
        btnAjuda.setPreferredSize(new Dimension(25, 25));
        btnAjuda.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnAjuda.addActionListener(e -> ctrlPresentacio.obrirManualLogin());

        JPanel panelTop = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        Estils.aplicarEstilPanel(panelTop);
        panelTop.add(btnAjuda);
        // Marges per separar-lo mínimament de la vora (el user vol "al maxim", pero 5px
        // queda millor que 0 absolut)
        panelTop.setBorder(BorderFactory.createEmptyBorder(5, 0, 0, 5));
        add(panelTop, BorderLayout.NORTH);

        // Panel Principal
        JPanel panelPrincipal = new JPanel(new GridBagLayout());
        Estils.aplicarEstilPanel(panelPrincipal);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Títol
        JLabel lblTitol = new JLabel("Iniciar Sessió", SwingConstants.CENTER);
        Estils.aplicarEstilLabelTitol(lblTitol);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        panelPrincipal.add(lblTitol, gbc);

        // Subtítol
        JLabel lblSubtitol = new JLabel("Sistema de Gestió d'Enquestes", SwingConstants.CENTER);
        lblSubtitol.setFont(Estils.FONT_TEXT);
        lblSubtitol.setForeground(Estils.COLOR_TEXT);
        gbc.gridy = 1;
        panelPrincipal.add(lblSubtitol, gbc);

        // Email
        gbc.gridwidth = 1;
        gbc.gridy = 2;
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
        gbc.gridy = 3;
        gbc.gridx = 0;
        JLabel lblPassword = new JLabel("Contrasenya:");
        lblPassword.setFont(Estils.FONT_TEXT);
        lblPassword.setForeground(Estils.COLOR_TEXT);
        panelPrincipal.add(lblPassword, gbc);

        gbc.gridx = 1;
        txtPassword = new JPasswordField(20);
        Estils.aplicarEstilTextField(txtPassword);
        panelPrincipal.add(txtPassword, gbc);

        // Botó Iniciar Sessió
        gbc.gridy = 4;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        JButton btnLogin = new JButton("Iniciar Sessió");
        Estils.aplicarEstilBoto(btnLogin, false);
        btnLogin.addActionListener(e -> iniciarSessio());
        panelPrincipal.add(btnLogin, gbc);

        // Listener per Enter
        txtPassword.addActionListener(e -> iniciarSessio());

        // Enllaç de registre
        gbc.gridy = 5;
        JPanel panelRegistre = new JPanel(new FlowLayout(FlowLayout.CENTER));
        panelRegistre.setBackground(Estils.COLOR_SECUNDARI);

        JLabel lblNoTensCompte = new JLabel("No tens compte?");
        lblNoTensCompte.setFont(Estils.FONT_TEXT);
        lblNoTensCompte.setForeground(Estils.COLOR_TEXT);
        panelRegistre.add(lblNoTensCompte);

        JButton btnRegistre = new JButton("Registra't");
        btnRegistre.setFont(Estils.FONT_TEXT);
        btnRegistre.setForeground(Estils.COLOR_ACCENT);
        btnRegistre.setBorderPainted(false);
        btnRegistre.setContentAreaFilled(false);
        btnRegistre.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnRegistre.addActionListener(e -> ctrlPresentacio.sincronitzacioVistaRegistre());
        panelRegistre.add(btnRegistre);

        panelPrincipal.add(panelRegistre, gbc);

        add(panelPrincipal, BorderLayout.CENTER);
    }

    /**
     * Captura les credencials i sol·licita l'autenticació al controlador.
     */
    private void iniciarSessio() {
        String email = txtEmail.getText().trim();
        String password = new String(txtPassword.getPassword());

        if (email.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Si us plau, omple tots els camps.",
                    "Camps buits",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            Map<String, Object> usuari = ctrlPresentacio.autenticarUsuari(email, password);

            // Guardar l'usuari autenticat al controlador
            ctrlPresentacio.setUsuariAutenticat(usuari);

            JOptionPane.showMessageDialog(this,
                    "Benvingut/da, " + usuari.get("nom") + "!",
                    "Inici de sessió correcte",
                    JOptionPane.INFORMATION_MESSAGE);

            // Navegar al menú principal
            ctrlPresentacio.sincronitzacioVistaPrincipal();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Error d'autenticació: " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            txtPassword.setText("");
        }
    }

    /**
     * Fa visible la vista i neteja els camps.
     */
    public void ferVisible() {
        txtEmail.setText("");
        txtPassword.setText("");
        setVisible(true);
    }

    /**
     * Amaga la vista.
     */
    public void ferInvisible() {
        setVisible(false);
    }
}
