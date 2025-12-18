package gestio.enquestes.presentacio;

import javax.swing.*;
import java.awt.*;

/**
 * Vista principal per a la gestió d'enquestes.
 * Permet realitzar operacions com crear, importar, exportar, respondre i consultar enquestes
 * segons el rol de l'usuari (Administrador o Contestador).
 *
 * @author Pol Ormad
 */
public class VistaGestioEnquestes extends JFrame {

    private CtrlPresentacio ctrlPresentacio;

    /**
     * Constructor de la vista de gestió d'enquestes.
     *
     * @param ctrlPresentacio Referència al controlador de presentació per comunicar-se amb la capa de domini.
     */
    public VistaGestioEnquestes(CtrlPresentacio ctrlPresentacio) {
        this.ctrlPresentacio = ctrlPresentacio;
        inicialitzarComponents();
    }

    /**
     * Inicialitza els components de la interfície gràfica.
     * Configura la finestra, el panell principal i els botons segons el rol de l'usuari.
     */
    private void inicialitzarComponents() {
        setTitle("Gestió d'Enquestes");
        setSize(500, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        Estils.aplicarIconaFinestra(this);

        JPanel panel = new JPanel(new GridLayout(0, 1, 20, 20));
        Estils.aplicarEstilPanel(panel);
        panel.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));
        setContentPane(panel);

        JLabel lblTitol = new JLabel("Gestió d'Enquestes", SwingConstants.CENTER);
        Estils.aplicarEstilLabelTitol(lblTitol);
        add(lblTitol);

        // Verificar si l'usuari és administrador o contestador
        java.util.Map<String, Object> usuari = ctrlPresentacio.getUsuariAutenticat();
        boolean esContestador = usuari != null && "Contestador".equals(usuari.get("rol"));
        boolean esAdministrador = usuari != null && "Administrador".equals(usuari.get("rol"));

        if (esAdministrador) {
            JButton btnCrear = new JButton("Crear Nova Enquesta");
            Estils.aplicarEstilBoto(btnCrear, false);
            btnCrear.addActionListener(e -> mostrarDialegCrearEnquesta());
            add(btnCrear);

            JButton btnVeure = new JButton("Veure Enquestes Creades");
            Estils.aplicarEstilBoto(btnVeure, false);
            btnVeure.addActionListener(e -> veureEnquestesCreades());
            add(btnVeure);

            JButton btnImportar = new JButton("Importar Enquesta CSV");
            Estils.aplicarEstilBoto(btnImportar, false);
            btnImportar.addActionListener(e -> importarEnquestaCSV());
            add(btnImportar);

            JButton btnExportar = new JButton("Exportar Enquesta CSV");
            Estils.aplicarEstilBoto(btnExportar, false);
            btnExportar.addActionListener(e -> exportarEnquesta());
            add(btnExportar);
        }

        if (esContestador) {
            JButton btnRespondre = new JButton("Respondre Enquesta");
            Estils.aplicarEstilBoto(btnRespondre, false);
            btnRespondre.addActionListener(e -> respondreEnquesta());
            add(btnRespondre);

            JButton btnVeureRespostes = new JButton("Les Meves Respostes");
            Estils.aplicarEstilBoto(btnVeureRespostes, false);
            btnVeureRespostes.addActionListener(e -> veureEnquestesContestades());
            add(btnVeureRespostes);
        }

        JButton btnTornar = new JButton("Tornar al Menú Principal");
        Estils.aplicarEstilBoto(btnTornar, true); // Accent Red for Back/Exit
        btnTornar.addActionListener(e -> ctrlPresentacio.sincronitzacioVistaPrincipal());
        add(btnTornar);
    }

    /**
     * Mostra un diàleg per crear una nova enquesta.
     * Sol·licita títol, descripció i categoria a l'usuari.
     */
    private void mostrarDialegCrearEnquesta() {
        JTextField txtTitol = new JTextField();
        Estils.aplicarEstilTextField(txtTitol);
        JTextField txtDescripcio = new JTextField();
        Estils.aplicarEstilTextField(txtDescripcio);
        // Obtenir categories existents
        java.util.List<java.util.Map<String, Object>> categories = ctrlPresentacio.obtenirTotesCategories();
        String[] nomsCategories = categories.stream()
                .map(c -> (String) c.get("nom"))
                .toArray(String[]::new);

        JComboBox<String> cmbCategoria = new JComboBox<>(nomsCategories);
        cmbCategoria.setEditable(true); // Permetre escriure noves categories o seleccionar-ne
        cmbCategoria.setFont(Estils.FONT_TEXT);

        Object[] message = {
                "Títol:", txtTitol,
                "Descripció:", txtDescripcio,
                "Categoria:", cmbCategoria
        };

        int option = JOptionPane.showConfirmDialog(this, message, "Crear Nova Enquesta", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            String titol = txtTitol.getText().trim();
            if (titol.isEmpty()) {
                JOptionPane.showMessageDialog(this, "El títol no pot estar buit", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            try {
                // Obtenir email de l'administrador actual automàticament
                String emailCreador = (String) ctrlPresentacio.getUsuariAutenticat().get("email");

                ctrlPresentacio.crearEnquesta(
                        titol,
                        txtDescripcio.getText(),
                        (String) cmbCategoria.getSelectedItem(),
                        emailCreador);
                JOptionPane.showMessageDialog(this, "Enquesta creada correctament!");
                ctrlPresentacio.sincronitzacioVistaEnquestaActual(true);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error creant l'enquesta: " + ex.getMessage(), "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
     * Gestiona la importació d'una enquesta des d'un fitxer CSV.
     * Obre un selector de fitxers i delega la importació al controlador.
     */
    private void importarEnquestaCSV() {
        JFileChooser fileChooser = new JFileChooser();
        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            try {
                ctrlPresentacio.importarEnquestaCSV(fileChooser.getSelectedFile().getAbsolutePath());
                JOptionPane.showMessageDialog(this, "Enquesta importada correctament!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error important enquesta: " + ex.getMessage(), "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }

    }

    /**
     * Gestiona l'exportació d'una enquesta a un fitxer CSV.
     * Mostra una llista per seleccionar l'enquesta i un selector de fitxers per guardar-la.
     */
    private void exportarEnquesta() {
        try {
            java.util.List<java.util.Map<String, Object>> enquestes = ctrlPresentacio.obtenirTotesEnquestes();

            if (enquestes.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No hi ha cap enquesta per exportar.", "Informació",
                        JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            VistaSeleccioEnquesta dialog = new VistaSeleccioEnquesta(this, "Exportar Enquesta", enquestes);
            dialog.setVisible(true);
            Integer id = dialog.getIdSeleccionat();

            if (id != null) {
                JFileChooser fileChooser = new JFileChooser();
                fileChooser.setDialogTitle("Exportar Enquesta a CSV");
                int result = fileChooser.showSaveDialog(this);
                if (result == JFileChooser.APPROVE_OPTION) {
                    String path = fileChooser.getSelectedFile().getAbsolutePath();
                    if (!path.endsWith(".csv")) {
                        path += ".csv";
                    }
                    ctrlPresentacio.exportarEnquestaCSV(id, path);
                    JOptionPane.showMessageDialog(this, "Enquesta exportada correctament!");
                }
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error exportant enquesta: " + ex.getMessage(), "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Gestiona el procés de respondre una enquesta per part de l'usuari contestador.
     * Permet respondre manualment o importar respostes des d'un CSV.
     */
    private void respondreEnquesta() {
        try {
            // Obtenir email de l'usuari actual automàticament
            String email = (String) ctrlPresentacio.getUsuariAutenticat().get("email");

            // Obtenir només les enquestes NO contestades per aquest usuari
            java.util.List<java.util.Map<String, Object>> enquestes = ctrlPresentacio
                    .obtenirEnquestesNoContestades(email);

            if (enquestes.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No tens enquestes pendents de respondre.", "Informació",
                        JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            VistaSeleccioEnquesta dialog = new VistaSeleccioEnquesta(this, "Respondre Enquesta", enquestes);
            dialog.setVisible(true);
            Integer id = dialog.getIdSeleccionat();

            if (id != null) {
                Object[] options = { "Respondre Manualment", "Importar Respostes CSV", "Cancel·lar" };
                int choice = JOptionPane.showOptionDialog(this,
                        "Com vols respondre l'enquesta?",
                        "Opcions de Resposta",
                        JOptionPane.YES_NO_CANCEL_OPTION,
                        JOptionPane.QUESTION_MESSAGE,
                        null,
                        options,
                        options[0]);

                if (choice == 0) { // Respondre Manualment
                    ctrlPresentacio.sincronitzacioVistaRespondreEnquesta(id, email);
                } else if (choice == 1) { // Importar Respostes CSV
                    JFileChooser fileChooser = new JFileChooser();
                    int result = fileChooser.showOpenDialog(this);
                    if (result == JFileChooser.APPROVE_OPTION) {
                        try {
                            ctrlPresentacio.importarMevaRespostaCSV(id, email,
                                    fileChooser.getSelectedFile().getAbsolutePath());
                            JOptionPane.showMessageDialog(this, "La teva resposta s'ha importat correctament!");
                        } catch (Exception ex) {
                            JOptionPane.showMessageDialog(this, "Error important respostes: " + ex.getMessage(),
                                    "Error",
                                    JOptionPane.ERROR_MESSAGE);
                        }
                    }
                }
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Mostra les enquestes que l'usuari contestador ja ha respost.
     * Permet seleccionar una enquesta per veure'n els detalls.
     */
    private void veureEnquestesContestades() {
        try {
            String email = (String) ctrlPresentacio.getUsuariAutenticat().get("email");
            java.util.List<java.util.Map<String, Object>> enquestes = ctrlPresentacio
                    .obtenirEnquestesContestades(email);

            if (enquestes.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No has contestat cap enquesta.", "Informació",
                        JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            VistaSeleccioEnquesta dialog = new VistaSeleccioEnquesta(this, "Enquestes Contestades", enquestes);
            dialog.setVisible(true);
            Integer id = dialog.getIdSeleccionat();

            if (id != null) {
                // Find title for display
                String titol = "Enquesta " + id;
                for (java.util.Map<String, Object> e : enquestes) {
                    if (e.get("id").equals(id)) {
                        titol = (String) e.get("titol");
                        break;
                    }
                }
                mostrarDetallRespostes(id, email, titol);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error recuperant enquestes: " + ex.getMessage(), "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Mostra el detall de les respostes d'un usuari a una enquesta específica.
     *
     * @param idEnquesta    Identificador de l'enquesta.
     * @param email         Correu electrònic de l'usuari.
     * @param titolEnquesta Títol de l'enquesta per mostrar a la capçalera.
     */
    private void mostrarDetallRespostes(int idEnquesta, String email, String titolEnquesta) {
        try {
            java.util.List<java.util.Map<String, Object>> respostes = ctrlPresentacio.obtenirRespostaUsuari(idEnquesta,
                    email);

            StringBuilder sb = new StringBuilder();
            sb.append("Respostes per a: ").append(titolEnquesta).append("\n\n");

            int i = 1;
            for (java.util.Map<String, Object> resp : respostes) {
                sb.append("Pregunta ").append(i).append(": ");
                // Intentem obtenir enunciat si existeix, si no mostrem index
                if (resp.containsKey("enunciat")) {
                    sb.append(resp.get("enunciat"));
                } else if (resp.containsKey("pregunta")) {
                    sb.append(resp.get("pregunta"));
                } else {
                    sb.append("(Sense enunciat)");
                }
                sb.append("\n");

                sb.append("Resposta: ");
                if (resp.containsKey("valor")) {
                    sb.append(resp.get("valor"));
                } else if (resp.containsKey("resposta")) {
                    sb.append(resp.get("resposta"));
                } else {
                    // Fallback: mostrar tot el mapa
                    sb.append(resp.toString());
                }
                sb.append("\n\n");
                i++;
            }

            JTextArea textArea = new JTextArea(sb.toString());
            textArea.setEditable(false);
            textArea.setLineWrap(true);
            textArea.setWrapStyleWord(true);
            textArea.setFont(new Font("SansSerif", Font.PLAIN, 14));

            JScrollPane scrollPane = new JScrollPane(textArea);
            scrollPane.setPreferredSize(new Dimension(500, 400));

            Object[] options = { "Tancar", "Exportar Respostes CSV" };
            int choice = JOptionPane.showOptionDialog(this,
                    scrollPane,
                    "Detall de Respostes",
                    JOptionPane.DEFAULT_OPTION,
                    JOptionPane.INFORMATION_MESSAGE,
                    null,
                    options,
                    options[0]);

            if (choice == 1) { // Exportar Respostes CSV
                JFileChooser fileChooser = new JFileChooser();
                fileChooser.setDialogTitle("Exportar Respostes a CSV");
                int result = fileChooser.showSaveDialog(this);
                if (result == JFileChooser.APPROVE_OPTION) {
                    try {
                        String path = fileChooser.getSelectedFile().getAbsolutePath();
                        if (!path.endsWith(".csv")) {
                            path += ".csv";
                        }
                        ctrlPresentacio.exportarRespostaContestadorCSV(idEnquesta, email, path);
                        JOptionPane.showMessageDialog(this, "Respostes exportades correctament!");
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(this, "Error exportant respostes: " + ex.getMessage(), "Error",
                                JOptionPane.ERROR_MESSAGE);
                    }
                }
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error recuperant respostes: " + ex.getMessage(), "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Mostra les enquestes creades pel sistema (fer servir només per administradors).
     * Permet seleccionar una enquesta per gestionar-la.
     */
    private void veureEnquestesCreades() {
        try {
            java.util.List<java.util.Map<String, Object>> enquestes = ctrlPresentacio.obtenirTotesEnquestes();

            if (enquestes.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No hi ha cap enquesta creada.", "Informació",
                        JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            VistaSeleccioEnquesta dialog = new VistaSeleccioEnquesta(this, "Enquestes Creades", enquestes);
            dialog.setVisible(true);
            Integer id = dialog.getIdSeleccionat();

            if (id != null) {
                ctrlPresentacio.setIdEnquestaActual(id);
                ctrlPresentacio.sincronitzacioVistaEnquestaActual(false);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error recuperant enquestes: " + ex.getMessage(), "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Fa visible la finestra de gestió d'enquestes.
     */
    public void ferVisible() {
        setVisible(true);
    }

    /**
     * Amaga la finestra de gestió d'enquestes.
     */
    public void ferInvisible() {
        setVisible(false);
    }
}
