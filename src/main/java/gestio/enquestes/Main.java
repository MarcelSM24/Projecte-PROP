package gestio.enquestes;

import gestio.enquestes.presentacio.CtrlPresentacio;

import javax.swing.*;

/**
 * Classe principal per executar l'aplicació de gestió d'enquestes.
 * És el punt d'entrada del programa, encarregat d'inicialitzar l'entorn de la
 * interfície gràfica d'usuari (GUI) en un fil d'execució segur.
 *
 * @author Carles Ramon Fortuny
 */
public class Main {

    /**Mètode principal que s'executa en iniciar l'aplicació.*/
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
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
