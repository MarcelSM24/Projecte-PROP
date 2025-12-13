package gestio.enquestes.presentacio;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class Estils {

    // Classic Color Palette
    public static final Color COLOR_PRIMARI = new Color(0, 102, 204); // Classic Blue
    public static final Color COLOR_PRIMARI_FOSC = new Color(0, 82, 163); // Darker Blue
    public static final Color COLOR_SECUNDARI = Color.WHITE; // White Background
    public static final Color COLOR_TEXT = Color.BLACK; // Black Text
    public static final Color COLOR_ACCENT = new Color(204, 0, 0); // Red Accent
    public static final Color COLOR_ACCENT_FOSC = new Color(153, 0, 0); // Darker Red
    public static final Color COLOR_BLANC = Color.WHITE;

    // Fonts
    public static final Font FONT_TITOL = new Font("Arial", Font.BOLD, 24);
    public static final Font FONT_SUBTITOL = new Font("Arial", Font.BOLD, 18);
    public static final Font FONT_TEXT = new Font("Arial", Font.PLAIN, 14);
    public static final Font FONT_BOTO = new Font("Arial", Font.BOLD, 14);

    public static void aplicarEstilBoto(JButton btn, boolean esAccent) {
        // Classic buttons: Light Gray background, Black text
        Color colorBase = Color.LIGHT_GRAY;
        Color colorHover = new Color(220, 220, 220); // Slightly darker gray

        btn.setBackground(colorBase);
        btn.setForeground(Color.BLACK); // Force Black Text
        btn.setFocusPainted(false);
        btn.setFont(FONT_BOTO);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Padding and Border
        btn.setBorder(new CompoundBorder(
                new LineBorder(Color.GRAY, 1, false), // Square border
                new EmptyBorder(10, 25, 10, 25)));

        // Hover Effect
        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(colorHover);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                btn.setBackground(colorBase);
            }
        });
    }

    public static void aplicarEstilPanel(JPanel panel) {
        panel.setBackground(COLOR_SECUNDARI);
    }

    public static void aplicarEstilLabelTitol(JLabel label) {
        label.setForeground(COLOR_TEXT);
        label.setFont(FONT_TITOL);
    }

    public static void aplicarEstilLabelSubtitol(JLabel label) {
        label.setForeground(COLOR_TEXT);
        label.setFont(FONT_SUBTITOL);
    }

    public static void aplicarEstilLabelText(JLabel label) {
        label.setForeground(COLOR_TEXT);
        label.setFont(FONT_TEXT);
    }

    public static void aplicarEstilTextField(JTextField textField) {
        textField.setFont(FONT_TEXT);
        textField.setForeground(COLOR_TEXT);
        textField.setBackground(COLOR_BLANC);
        textField.setBorder(new CompoundBorder(
                new LineBorder(Color.GRAY, 1),
                new EmptyBorder(5, 10, 5, 10)));
    }

    /**
     * Aplica la icona personalitzada de l'aplicació (logoprop.PNG) a la finestra proporcionada.
     * Si la imatge no es pot carregar, no fa res (mantindrà la icona per defecte).
     * @param window La finestra (JFrame o JDialog) a la qual aplicar la icona
     */
    public static void aplicarIconaFinestra(java.awt.Window window) {
        try {
            java.net.URL iconURL = Estils.class.getResource("/extres/logoprop.PNG");
            if (iconURL != null) {
                ImageIcon icon = new ImageIcon(iconURL);
                if (window instanceof JFrame) {
                    ((JFrame) window).setIconImage(icon.getImage());
                } else if (window instanceof JDialog) {
                    ((JDialog) window).setIconImage(icon.getImage());
                }
            }
        } catch (Exception e) {
            // Si hi ha algun error carregant la imatge, simplement no fem res
            System.err.println("No s'ha pogut carregar la icona de l'aplicació: " + e.getMessage());
        }
    }
}
