package gestio.enquestes.drivers;

import gestio.enquestes.presentacio.CtrlPresentacio;

import javax.swing.*;

/**
 * Driver principal per executar la capa de presentació (Interfície Gràfica).
 */
public class PresentacioDriver {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                // Intentem posar l'estil del sistema operatiu perquè es vegi més natiu
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                System.out.println("No s'ha pogut carregar el LookAndFeel del sistema: " + e.getMessage());
            }

            System.out.println("Iniciant la capa de presentació...");
            CtrlPresentacio ctrlPresentacio = new CtrlPresentacio();
            ctrlPresentacio.inicialitzarPresentacio();
        });
    }
}
