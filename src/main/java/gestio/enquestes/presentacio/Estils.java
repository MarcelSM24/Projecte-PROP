package gestio.enquestes.presentacio;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;


/**
 * Classe d'utilitat estàtica que centralitza tots els paràmetres d'estil i aparença de l'aplicació Swing.
 *
 * Defineix la paleta de colors, les tipografies i proporciona mètodes per aplicar aquests estils
 * de manera coherent als diferents components de la GUI.
 *
 * @author Carles Ramon Fortuny
 */
public class Estils {

    /** Color blau clàssic utilitzat per a elements primaris. */
    public static final Color COLOR_PRIMARI = new Color(0, 102, 204);
    /** Variant fosca del blau primari. */
    public static final Color COLOR_PRIMARI_FOSC = new Color(0, 82, 163);
    /** Color de fons secundari (blanc). */
    public static final Color COLOR_SECUNDARI = Color.WHITE;
    /** Color principal per al text (negre). */
    public static final Color COLOR_TEXT = Color.BLACK;
    /** Color vermell d'accent per a accions destacades o alertes. */
    public static final Color COLOR_ACCENT = new Color(204, 0, 0);
    /** Color blanc pur per a components d'entrada o fons. */
    public static final Color COLOR_BLANC = Color.WHITE;

    /** Font per als títols principals (Arial, Negreta, 24pt). */
    public static final Font FONT_TITOL = new Font("Arial", Font.BOLD, 24);
    /** Font per als subtítols (Arial, Negreta, 18pt). */
    public static final Font FONT_SUBTITOL = new Font("Arial", Font.BOLD, 18);
    /** Font estàndard per a cossos de text (Arial, Plana, 14pt). */
    public static final Font FONT_TEXT = new Font("Arial", Font.PLAIN, 14);
    /** Font específica per al text dins dels botons (Arial, Negreta, 14pt). */
    public static final Font FONT_BOTO = new Font("Arial", Font.BOLD, 14);


    /**
     * Aplica un estil visual consistent a un botó.
     * Configura la tipografia, el cursor i el padding per a millor usabilitat.
     *
     * @param btn El botóal qual s'aplicaran els estils.
     * @param esAccent Indica si s'ha d'aplicar un color d'accent.
     */
    public static void aplicarEstilBoto(JButton btn, boolean esAccent) {
        Color colorBase = Color.LIGHT_GRAY;
        Color colorHover = new Color(220, 220, 220); // Slightly darker gray

        btn.setBackground(colorBase);
        btn.setForeground(Color.BLACK); // Force Black Text
        btn.setFocusPainted(false);
        btn.setFont(FONT_BOTO);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btn.setBorder(new CompoundBorder(
                new LineBorder(Color.GRAY, 1, false), // Square border
                new EmptyBorder(10, 25, 10, 25)));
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

    /**
     * Configura el color de fons d'un panell segons l'estil de l'aplicació.
     *
     * @param panel El JPanel a modificar.
     */
    public static void aplicarEstilPanel(JPanel panel) {
        panel.setBackground(COLOR_SECUNDARI);
    }

    /**
     * Aplica el format de títol a una etiqueta de text.
     *
     * @param label El JPanel a modificar.
     */
    public static void aplicarEstilLabelTitol(JLabel label) {
        label.setForeground(COLOR_TEXT);
        label.setFont(FONT_TITOL);
    }

    /**
     * Aplica el format de subtítol a una etiqueta de text.
     *
     * @param label El JLabel a modificar.
     */
    public static void aplicarEstilLabelSubtitol(JLabel label) {
        label.setForeground(COLOR_TEXT);
        label.setFont(FONT_SUBTITOL);
    }

    /**
     * Aplica el format de text estàndard a una etiqueta de text.
     *
     * @param label El JLabel a modificar.
     */
    public static void aplicarEstilLabelText(JLabel label) {
        label.setForeground(COLOR_TEXT);
        label.setFont(FONT_TEXT);
    }

    /**
     * Configura l'aparença d'un camp de text, incloent vora composta i colors.
     *
     * @param textField El JTextField a modificar.
     */
    public static void aplicarEstilTextField(JTextField textField) {
        textField.setFont(FONT_TEXT);
        textField.setForeground(COLOR_TEXT);
        textField.setBackground(COLOR_BLANC);
        textField.setBorder(new CompoundBorder(
                new LineBorder(Color.GRAY, 1),
                new EmptyBorder(5, 10, 5, 10)));
    }

    /**
     * Estableix la icona personalitzada de l'aplicació a la part superior de la finestra.
     *
     * @param window La finestra  a la qual aplicar la icona.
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
            System.err.println("No s'ha pogut carregar la icona de l'aplicació: " + e.getMessage());
        }
    }
}
