package gestio.enquestes;

import gestio.enquestes.presentacio.CtrlPresentacio;

import javax.swing.*;

/**
 * Classe principal per executar l'aplicació de gestió d'enquestes.
 * Inicia la interfície gràfica d'usuari (GUI).
 */
public class Main {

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
