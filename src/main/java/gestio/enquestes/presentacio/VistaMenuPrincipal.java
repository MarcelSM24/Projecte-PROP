package gestio.enquestes.presentacio;

import javax.swing.*;
import java.awt.*;

public class VistaMenuPrincipal extends JFrame {

    private CtrlPresentacio ctrlPresentacio;

    public VistaMenuPrincipal(CtrlPresentacio ctrlPresentacio) {
        this.ctrlPresentacio = ctrlPresentacio;
        inicialitzarComponents();
    }

    private void inicialitzarComponents() {
        setTitle("Sistema de Gestió d'Enquestes");
        setSize(500, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridLayout(7, 1, 20, 20));
        Estils.aplicarEstilPanel(panel);
        panel.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));
        setContentPane(panel);

        JLabel lblTitol = new JLabel("Menú Principal", SwingConstants.CENTER);
        Estils.aplicarEstilLabelTitol(lblTitol);
        add(lblTitol);

        JButton btnGestioEnquestes = new JButton("Gestió d'Enquestes");
        Estils.aplicarEstilBoto(btnGestioEnquestes, false);
        btnGestioEnquestes.addActionListener(e -> ctrlPresentacio.sincronitzacioVistaGestioEnquestes());
        add(btnGestioEnquestes);

        JButton btnGestioCategories = new JButton("Gestió de Categories");
        Estils.aplicarEstilBoto(btnGestioCategories, false);
        btnGestioCategories.addActionListener(e -> ctrlPresentacio.sincronitzacioVistaGestioCategories());
        add(btnGestioCategories);

        JButton btnGestioUsuaris = new JButton("Gestió d'Usuaris");
        Estils.aplicarEstilBoto(btnGestioUsuaris, false);
        btnGestioUsuaris.addActionListener(e -> ctrlPresentacio.sincronitzacioVistaGestioUsuaris());
        add(btnGestioUsuaris);

        JButton btnClustering = new JButton("Clustering");
        Estils.aplicarEstilBoto(btnClustering, false);
        btnClustering.addActionListener(e -> ctrlPresentacio.sincronitzacioVistaClustering());
        add(btnClustering);

        JButton btnSortir = new JButton("Sortir");
        Estils.aplicarEstilBoto(btnSortir, true); // Accent Red for Exit
        btnSortir.addActionListener(e -> System.exit(0));
        add(btnSortir);
    }

    public void ferVisible() {
        setVisible(true);
    }

    public void ferInvisible() {
        setVisible(false);
    }
}
