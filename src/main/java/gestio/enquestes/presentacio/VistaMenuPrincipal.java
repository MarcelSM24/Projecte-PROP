package gestio.enquestes.presentacio;

import javax.swing.*;
import java.awt.*;

/**
 * Vista del menú principal de l'aplicació.
 * 
 * Responsabilitats:
 * - Actuar com a punt central de navegació del sistema.
 * - Mostrar opcions diferenciades segons el rol de l'usuari autenticat
 * (Administrador vs Contestador).
 * - Gestionar l'accés a les funcionalitats principals: Gestió d'Enquestes,
 * Categories, Usuaris i Clustering.
 * - Permetre la modificació del perfil propi i el tancament de sessió.
 * 
 * Hereta de JFrame per proporcionar la finestra gràfica.
 * 
 * @author Victor Salinas
 */
public class VistaMenuPrincipal extends JFrame {

    private CtrlPresentacio ctrlPresentacio;
    private JLabel lblBenvinguda;

    /**
     * Constructor de la vista del menú principal.
     * 
     * @param ctrlPresentacio Referència al controlador de presentació.
     */
    public VistaMenuPrincipal(CtrlPresentacio ctrlPresentacio) {
        this.ctrlPresentacio = ctrlPresentacio;
        inicialitzarComponents();
    }

    /**
     * Inicialitza els components del menú, adaptant les opcions segons el rol de
     * l'usuari.
     */
    private void inicialitzarComponents() {
        setTitle("Sistema de Gestió d'Enquestes");
        setSize(500, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        Estils.aplicarIconaFinestra(this);

        // Panel principal amb BoxLayout per gestionar dinàmicament els botons
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        Estils.aplicarEstilPanel(panel);
        panel.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));

        // Títol
        JLabel lblTitol = new JLabel("Menú Principal", SwingConstants.CENTER);
        Estils.aplicarEstilLabelTitol(lblTitol);
        lblTitol.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(lblTitol);
        panel.add(Box.createRigidArea(new Dimension(0, 20)));

        // Missatge de benvinguda
        lblBenvinguda = new JLabel("", SwingConstants.CENTER);
        lblBenvinguda.setFont(Estils.FONT_TEXT);
        lblBenvinguda.setForeground(Estils.COLOR_TEXT);
        lblBenvinguda.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(lblBenvinguda);
        panel.add(Box.createRigidArea(new Dimension(0, 20)));

        // Verificar si l'usuari és administrador
        java.util.Map<String, Object> usuari = ctrlPresentacio.getUsuariAutenticat();
        boolean esAdministrador = usuari != null && "Administrador".equals(usuari.get("rol"));

        // Botons
        JButton btnGestioEnquestes = new JButton("Gestió d'Enquestes");
        Estils.aplicarEstilBoto(btnGestioEnquestes, false);
        btnGestioEnquestes.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnGestioEnquestes.setMaximumSize(new Dimension(300, 50));
        btnGestioEnquestes.addActionListener(e -> ctrlPresentacio.sincronitzacioVistaGestioEnquestes());
        panel.add(btnGestioEnquestes);
        panel.add(Box.createRigidArea(new Dimension(0, 15)));

        JButton btnGestioCategories = new JButton(esAdministrador ? "Gestió de Categories" : "Consultar Categories");
        Estils.aplicarEstilBoto(btnGestioCategories, false);
        btnGestioCategories.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnGestioCategories.setMaximumSize(new Dimension(300, 50));
        btnGestioCategories.addActionListener(e -> ctrlPresentacio.sincronitzacioVistaGestioCategories());
        panel.add(btnGestioCategories);
        panel.add(Box.createRigidArea(new Dimension(0, 15)));

        // Només mostrar Gestió d'Usuaris per administradors
        if (esAdministrador) {
            JButton btnGestioUsuaris = new JButton("Gestió d'Usuaris");
            Estils.aplicarEstilBoto(btnGestioUsuaris, false);
            btnGestioUsuaris.setAlignmentX(Component.CENTER_ALIGNMENT);
            btnGestioUsuaris.setMaximumSize(new Dimension(300, 50));
            btnGestioUsuaris.addActionListener(e -> ctrlPresentacio.sincronitzacioVistaGestioUsuaris());
            panel.add(btnGestioUsuaris);
            panel.add(Box.createRigidArea(new Dimension(0, 15)));
        }

        if (esAdministrador) {
            JButton btnClustering = new JButton("Clustering");
            Estils.aplicarEstilBoto(btnClustering, false);
            btnClustering.setAlignmentX(Component.CENTER_ALIGNMENT);
            btnClustering.setMaximumSize(new Dimension(300, 50));
            btnClustering.addActionListener(e -> ctrlPresentacio.sincronitzacioVistaClustering());
            panel.add(btnClustering);
            panel.add(Box.createRigidArea(new Dimension(0, 15)));
        }

        JButton btnModificarPerfil = new JButton("Modificar Perfil");
        Estils.aplicarEstilBoto(btnModificarPerfil, false);
        btnModificarPerfil.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnModificarPerfil.setMaximumSize(new Dimension(300, 50));
        btnModificarPerfil.addActionListener(e -> mostrarDialegModificarPerfil());
        panel.add(btnModificarPerfil);
        panel.add(Box.createRigidArea(new Dimension(0, 15)));

        JButton btnTancarSessio = new JButton("Tancar Sessió");
        Estils.aplicarEstilBoto(btnTancarSessio, false);
        btnTancarSessio.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnTancarSessio.setMaximumSize(new Dimension(300, 50));
        btnTancarSessio.addActionListener(e -> {
            int confirmacio = JOptionPane.showConfirmDialog(this,
                    "Estàs segur que vols tancar la sessió?",
                    "Tancar Sessió", JOptionPane.YES_NO_OPTION);
            if (confirmacio == JOptionPane.YES_OPTION) {
                ctrlPresentacio.tancarSessioUsuari();
            }
        });
        panel.add(btnTancarSessio);
        panel.add(Box.createRigidArea(new Dimension(0, 15)));

        JButton btnAjuda = new JButton("Ajuda");
        Estils.aplicarEstilBoto(btnAjuda, false);
        btnAjuda.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnAjuda.setMaximumSize(new Dimension(300, 50));
        btnAjuda.addActionListener(e -> ctrlPresentacio.obrirManualRol());
        panel.add(btnAjuda);
        panel.add(Box.createRigidArea(new Dimension(0, 15)));

        JButton btnSortir = new JButton("Sortir");
        Estils.aplicarEstilBoto(btnSortir, true);
        btnSortir.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnSortir.setMaximumSize(new Dimension(300, 50));
        btnSortir.addActionListener(e -> System.exit(0));
        panel.add(btnSortir);

        add(panel, BorderLayout.CENTER);
    }

    /**
     * Mostra un diàleg per modificar el perfil de l'usuari actual.
     */
    private void mostrarDialegModificarPerfil() {
        java.util.Map<String, Object> usuari = ctrlPresentacio.getUsuariAutenticat();
        if (usuari == null)
            return;

        String nomActual = (String) usuari.get("nom");
        String emailActual = (String) usuari.get("email");
        // Password no es mostra per seguretat

        JTextField txtNom = new JTextField(nomActual);
        Estils.aplicarEstilTextField(txtNom);
        JTextField txtEmail = new JTextField(emailActual);
        Estils.aplicarEstilTextField(txtEmail);
        JPasswordField txtPassword = new JPasswordField();
        Estils.aplicarEstilTextField(txtPassword);

        Object[] message = {
                "Nom:", txtNom,
                "Email:", txtEmail,
                "Nova Contrasenya (deixar en blanc per no canviar):", txtPassword
        };

        int option = JOptionPane.showConfirmDialog(this, message, "Modificar Perfil", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            try {
                String nouPassword = new String(txtPassword.getPassword());
                if (nouPassword.isEmpty()) {
                    nouPassword = null; // No canviar
                }

                // Utilitzem l'email actual com a requestor i com a target
                ctrlPresentacio.modificarUsuari(emailActual, emailActual,
                        txtNom.getText(), txtEmail.getText(), nouPassword);

                JOptionPane.showMessageDialog(this, "Perfil actualitzat correctament! Cal tornar a iniciar sessió.");
                ctrlPresentacio.tancarSessioUsuari();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
     * Fa visible la vista i actualitza el missatge de benvinguda.
     */
    public void ferVisible() {
        // Actualitzar missatge de benvinguda
        java.util.Map<String, Object> usuari = ctrlPresentacio.getUsuariAutenticat();
        if (usuari != null) {
            String nom = (String) usuari.get("nom");
            String rol = (String) usuari.get("rol");
            lblBenvinguda.setText("Benvingut/da, " + nom + " (" + rol + ")");
        }
        setVisible(true);
    }

    /**
     * Amaga la vista.
     */
    public void ferInvisible() {
        setVisible(false);
    }
}
