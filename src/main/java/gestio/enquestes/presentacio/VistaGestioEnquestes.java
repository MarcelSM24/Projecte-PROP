package gestio.enquestes.presentacio;

import javax.swing.*;
import java.awt.*;

public class VistaGestioEnquestes extends JFrame {

    private CtrlPresentacio ctrlPresentacio;

    public VistaGestioEnquestes(CtrlPresentacio ctrlPresentacio) {
        this.ctrlPresentacio = ctrlPresentacio;
        inicialitzarComponents();
    }

    private void inicialitzarComponents() {
        setTitle("Gestió d'Enquestes");
        setSize(500, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridLayout(6, 1, 20, 20));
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

            JButton btnImportar = new JButton("Importar Enquesta CSV");
            Estils.aplicarEstilBoto(btnImportar, false);
            btnImportar.addActionListener(e -> importarEnquestaCSV());
            add(btnImportar);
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

    private void mostrarDialegCrearEnquesta() {
        JTextField txtTitol = new JTextField();
        Estils.aplicarEstilTextField(txtTitol);
        JTextField txtDescripcio = new JTextField();
        Estils.aplicarEstilTextField(txtDescripcio);
        JTextField txtCategoria = new JTextField();
        Estils.aplicarEstilTextField(txtCategoria);

        Object[] message = {
                "Títol:", txtTitol,
                "Descripció:", txtDescripcio,
                "Categoria:", txtCategoria
        };

        int option = JOptionPane.showConfirmDialog(this, message, "Crear Nova Enquesta", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            try {
                // Obtenir email de l'administrador actual automàticament
                String emailCreador = (String) ctrlPresentacio.getUsuariAutenticat().get("email");

                ctrlPresentacio.crearEnquesta(
                        txtTitol.getText(),
                        txtDescripcio.getText(),
                        txtCategoria.getText(),
                        emailCreador);
                JOptionPane.showMessageDialog(this, "Enquesta creada correctament!");
                ctrlPresentacio.sincronitzacioVistaEnquestaActual();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error creant l'enquesta: " + ex.getMessage(), "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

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

            // Create array for selection
            String[] opcions = enquestes.stream()
                    .map(e -> e.get("id") + ": " + e.get("titol") + " (" + e.get("categoria") + ")")
                    .toArray(String[]::new);

            String seleccio = (String) JOptionPane.showInputDialog(
                    this,
                    "Selecciona l'enquesta a respondre:",
                    "Respondre Enquesta",
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    opcions,
                    opcions[0]);

            if (seleccio != null) {
                // Parse ID
                int id = Integer.parseInt(seleccio.split(":")[0]);
                ctrlPresentacio.sincronitzacioVistaRespondreEnquesta(id, email);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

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

            String[] opcions = enquestes.stream()
                    .map(e -> e.get("id") + ": " + e.get("titol") + " (" + e.get("categoria") + ")")
                    .toArray(String[]::new);

            String seleccio = (String) JOptionPane.showInputDialog(
                    this,
                    "Selecciona una enquesta per veure les teves respostes:",
                    "Enquestes Contestades",
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    opcions,
                    opcions[0]);

            if (seleccio != null) {
                int id = Integer.parseInt(seleccio.split(":")[0]);
                mostrarDetallRespostes(id, email, seleccio);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error recuperant enquestes: " + ex.getMessage(), "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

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

            JOptionPane.showMessageDialog(this, scrollPane, "Detall de Respostes", JOptionPane.INFORMATION_MESSAGE);

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error recuperant respostes: " + ex.getMessage(), "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    public void ferVisible() {
        setVisible(true);
    }

    public void ferInvisible() {
        setVisible(false);
    }
}
