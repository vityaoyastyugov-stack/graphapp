package ru.course.graphapp.view;
import ru.course.graphapp.controller.AppController;
import javax.swing.*;
import java.awt.*;
public class MainFrame extends JFrame {
    private final JTextField nodeField = new JTextField(5);
    private final JTextField loopField = new JTextField(5);
    private final JButton generateAndCalculateButton = new JButton("Сгенерировать и рассчитать");
    private final JLabel resultLabel = new JLabel("Найдено петель: —. Время расчета: —");
    private final GraphPanel graphPanel = new GraphPanel();
    private final JTextArea errorArea = new JTextArea(2, 30);
    public MainFrame() {
        setTitle("Расчёт петель графа (формула Мейсона)");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(900, 650);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(5, 5));
        add(buildTopPanel(), BorderLayout.NORTH);
        add(graphPanel, BorderLayout.CENTER);
        add(buildErrorPanel(), BorderLayout.SOUTH);
        new AppController(this).bind();
    }
    private JPanel buildTopPanel() {
        var panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        panel.add(new JLabel("Узлов:"));
        panel.add(nodeField);
        panel.add(new JLabel("Петель:"));
        panel.add(loopField);
        panel.add(generateAndCalculateButton);
        panel.add(resultLabel);
        return panel;
    }
    private JPanel buildErrorPanel() {
        var panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(0, 10, 8, 10));
        errorArea.setEditable(false);
        errorArea.setForeground(Color.RED);
        panel.add(new JScrollPane(errorArea), BorderLayout.CENTER);
        return panel;
    }
    public JTextField getNodeField() {
        return nodeField;
    }
    public JTextField getLoopField() {
        return loopField;
    }
    public JButton getGenerateButton() {
        return generateAndCalculateButton;
    }
    public JLabel getResultLabel() {
        return resultLabel;
    }
    public GraphPanel getGraphPanel() {
        return graphPanel;
    }
    public JTextArea getErrorArea() {
        return errorArea;
    }
}