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

        JButton btnCrear = new JButton("Crear Nova Enquesta");
        Estils.aplicarEstilBoto(btnCrear, false);
        btnCrear.addActionListener(e -> mostrarDialegCrearEnquesta());
        add(btnCrear);

        JButton btnImportar = new JButton("Importar Enquesta CSV");
        Estils.aplicarEstilBoto(btnImportar, false);
        btnImportar.addActionListener(e -> importarEnquestaCSV());
        add(btnImportar);

        JButton btnRespondre = new JButton("Respondre Enquesta");
        Estils.aplicarEstilBoto(btnRespondre, false);
        btnRespondre.addActionListener(e -> respondreEnquesta());
        add(btnRespondre);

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
        JTextField txtCreador = new JTextField();
        Estils.aplicarEstilTextField(txtCreador);

        Object[] message = {
                "Títol:", txtTitol,
                "Descripció:", txtDescripcio,
                "Categoria:", txtCategoria,
                "Creador (email):", txtCreador
        };

        int option = JOptionPane.showConfirmDialog(this, message, "Crear Nova Enquesta", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            try {
                ctrlPresentacio.crearEnquesta(
                        txtTitol.getText(),
                        txtDescripcio.getText(),
                        txtCategoria.getText(),
                        txtCreador.getText());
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
        JTextField txtId = new JTextField();
        Estils.aplicarEstilTextField(txtId);
        JTextField txtEmail = new JTextField();
        Estils.aplicarEstilTextField(txtEmail);

        Object[] message = {
                "ID Enquesta:", txtId,
                "Email Contestador:", txtEmail
        };

        int option = JOptionPane.showConfirmDialog(this, message, "Respondre Enquesta", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            try {
                int id = Integer.parseInt(txtId.getText());
                String email = txtEmail.getText();
                ctrlPresentacio.sincronitzacioVistaRespondreEnquesta(id, email);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "ID ha de ser un número.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public void ferVisible() {
        setVisible(true);
    }

    public void ferInvisible() {
        setVisible(false);
    }
}
