package gestio.enquestes.presentacio;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class VistaRespondreEnquesta extends JFrame {

    private CtrlPresentacio ctrlPresentacio;
    private int idEnquesta;
    private String emailContestador;
    private List<Map<String, Object>> preguntes;
    private List<Component> inputComponents;

    public VistaRespondreEnquesta(CtrlPresentacio ctrlPresentacio, int idEnquesta, String emailContestador) {
        this.ctrlPresentacio = ctrlPresentacio;
        this.idEnquesta = idEnquesta;
        this.emailContestador = emailContestador;
        this.inputComponents = new ArrayList<>();

        inicialitzarDades();
        inicialitzarComponents();
    }

    private void inicialitzarDades() {
        this.preguntes = ctrlPresentacio.obtenirPreguntesEnquesta(idEnquesta);
    }

    private void inicialitzarComponents() {
        setTitle("Respondre Enquesta - " + emailContestador);
        setSize(600, 800);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        Estils.aplicarIconaFinestra(this);


        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        Estils.aplicarEstilPanel(mainPanel);
        mainPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JScrollPane scrollPane = new JScrollPane(mainPanel);
        scrollPane.setBorder(null);
        setContentPane(scrollPane);

        // Header
        Map<String, Object> infoEnquesta = ctrlPresentacio.obtenirInfoEnquestaActual(idEnquesta);
        JLabel lblTitol = new JLabel((String) infoEnquesta.get("titol"));
        Estils.aplicarEstilLabelTitol(lblTitol);
        lblTitol.setAlignmentX(Component.LEFT_ALIGNMENT);
        mainPanel.add(lblTitol);

        JLabel lblDesc = new JLabel((String) infoEnquesta.get("descripcio"));
        Estils.aplicarEstilLabelSubtitol(lblDesc);
        lblDesc.setAlignmentX(Component.LEFT_ALIGNMENT);
        mainPanel.add(lblDesc);

        mainPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        // Questions
        int index = 1;
        for (Map<String, Object> pregunta : preguntes) {
            afegirPreguntaUI(mainPanel, pregunta, index++);
            mainPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        }

        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        Estils.aplicarEstilPanel(buttonPanel);
        buttonPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton btnCancelar = new JButton("Cancel·lar");
        Estils.aplicarEstilBoto(btnCancelar, true);
        btnCancelar.addActionListener(e -> tancar());

        JButton btnEnviar = new JButton("Enviar Respostes");
        Estils.aplicarEstilBoto(btnEnviar, false);
        btnEnviar.addActionListener(e -> enviarRespostes());

        buttonPanel.add(btnCancelar);
        buttonPanel.add(btnEnviar);
        mainPanel.add(buttonPanel);
    }

    private void afegirPreguntaUI(JPanel panel, Map<String, Object> pregunta, int index) {
        String enunciat = (String) pregunta.get("enunciat");
        String tipus = (String) pregunta.get("tipus");

        JLabel lblEnunciat = new JLabel(index + ". " + enunciat);
        Estils.aplicarEstilLabelText(lblEnunciat);
        lblEnunciat.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(lblEnunciat);

        JComponent inputComponent = null;

        if (pregunta.containsKey("valorMin")) { // Numerica
            int min = (int) pregunta.get("valorMin");
            int max = (int) pregunta.get("valorMax");
            SpinnerNumberModel model = new SpinnerNumberModel(min, min, max, 1);
            JSpinner spinner = new JSpinner(model);
            JComponent editor = spinner.getEditor();
            JFormattedTextField tf = ((JSpinner.DefaultEditor) editor).getTextField();
            Estils.aplicarEstilTextField(tf);
            inputComponent = spinner;

            // Add label for range
            JLabel lblRange = new JLabel("(Min: " + min + ", Max: " + max + ")");
            lblRange.setFont(Estils.FONT_TEXT.deriveFont(Font.ITALIC, 12f));
            panel.add(lblRange);

        } else if (tipus.contains("Unica")) { // Unica Ordenada / No Ordenada
            List<String> opcions = (List<String>) pregunta.get("opcions");
            JComboBox<String> comboBox = new JComboBox<>(opcions.toArray(new String[0]));
            comboBox.setFont(Estils.FONT_TEXT);
            comboBox.setBackground(Estils.COLOR_BLANC);
            inputComponent = comboBox;

        } else if (tipus.contains("Conjunts")) { // Conjunts No Ordenada
            List<String> opcions = (List<String>) pregunta.get("opcions");
            JPanel checkPanel = new JPanel();
            checkPanel.setLayout(new BoxLayout(checkPanel, BoxLayout.Y_AXIS));
            Estils.aplicarEstilPanel(checkPanel);

            List<JCheckBox> checkBoxes = new ArrayList<>();
            for (String opcio : opcions) {
                JCheckBox cb = new JCheckBox(opcio);
                cb.setFont(Estils.FONT_TEXT);
                cb.setBackground(Estils.COLOR_SECUNDARI);
                checkBoxes.add(cb);
                checkPanel.add(cb);
            }
            // Store the list of checkboxes as a client property to retrieve later
            checkPanel.putClientProperty("checkBoxes", checkBoxes);
            inputComponent = checkPanel;

        } else { // Lliure
            JTextArea textArea = new JTextArea(3, 20);
            textArea.setFont(Estils.FONT_TEXT);
            textArea.setLineWrap(true);
            textArea.setWrapStyleWord(true);
            textArea.setBorder(BorderFactory.createLineBorder(Color.GRAY));
            inputComponent = textArea;
        }

        if (inputComponent != null) {
            inputComponent.setAlignmentX(Component.LEFT_ALIGNMENT);
            // Store type for retrieval
            inputComponent.putClientProperty("tipusPregunta", tipus);
            // Store original question data for validation/limits
            inputComponent.putClientProperty("dadesPregunta", pregunta);

            panel.add(inputComponent);
            inputComponents.add(inputComponent);
        }
    }

    private void enviarRespostes() {
        List<Map<String, Object>> respostes = new ArrayList<>();

        for (Component comp : inputComponents) {
            JComponent input = (JComponent) comp;
            String tipus = (String) input.getClientProperty("tipusPregunta");
            Map<String, Object> dadesPregunta = (Map<String, Object>) input.getClientProperty("dadesPregunta");

            Map<String, Object> resposta = new HashMap<>();

            try {
                if (input instanceof JSpinner) {
                    resposta.put("tipus", "PreguntaNumerica");
                    resposta.put("valor", ((JSpinner) input).getValue());
                    resposta.put("valorMin", dadesPregunta.get("valorMin"));
                    resposta.put("valorMax", dadesPregunta.get("valorMax"));

                } else if (input instanceof JComboBox) {
                    int index = ((JComboBox<?>) input).getSelectedIndex() + 1; // Convertir de 0-based a 1-based
                    if (tipus.contains("Ordenada") && !tipus.contains("No")) {
                        resposta.put("tipus", "PreguntaUnicaOrdenada");
                    } else {
                        resposta.put("tipus", "PreguntaUnicaNoOrdenada");
                    }
                    resposta.put("index", index);
                    resposta.put("numOpcions", ((JComboBox<?>) input).getItemCount());

                } else if (input instanceof JPanel && input.getClientProperty("checkBoxes") != null) {
                    resposta.put("tipus", "PreguntaConjuntsNoOrdenada");
                    List<JCheckBox> boxes = (List<JCheckBox>) input.getClientProperty("checkBoxes");
                    List<Integer> indices = new ArrayList<>();
                    for (int i = 0; i < boxes.size(); i++) {
                        if (boxes.get(i).isSelected()) {
                            indices.add(i + 1); // Convertir de 0-based a 1-based
                        }
                    }
                    resposta.put("indices", indices);
                    resposta.put("numOpcions", boxes.size());

                } else if (input instanceof JTextArea) {
                    resposta.put("tipus", "PreguntaLliure");
                    String text = ((JTextArea) input).getText().trim();
                    if (text.isEmpty()) {
                        JOptionPane.showMessageDialog(this, "Si us plau, respon totes les preguntes.", "Error",
                                JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    resposta.put("text", text);
                }

                respostes.add(resposta);

            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error processant resposta: " + e.getMessage(), "Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }
        }

        try {
            ctrlPresentacio.guardarResposta(idEnquesta, emailContestador, respostes);
            JOptionPane.showMessageDialog(this, "Respostes enviades correctament!", "Èxit",
                    JOptionPane.INFORMATION_MESSAGE);
            tancar();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error enviant respostes: " + e.getMessage(), "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void tancar() {
        ctrlPresentacio.sincronitzacioVistaPrincipal();
        dispose();
    }
}
