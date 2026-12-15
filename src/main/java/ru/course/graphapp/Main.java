package ru.course.graphapp;
import ru.course.graphapp.view.MainFrame;
import javax.swing.SwingUtilities;
public class Main {
    public static void main(String[] args) {
        System.setProperty("org.graphstream.ui", "swing");
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}