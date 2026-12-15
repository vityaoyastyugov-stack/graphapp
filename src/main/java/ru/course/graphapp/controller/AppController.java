package ru.course.graphapp.controller;
import ru.course.graphapp.exception.GraphGenerationException;
import ru.course.graphapp.exception.InvalidGraphParametersException;
import ru.course.graphapp.model.CalculationResult;
import ru.course.graphapp.model.DirectedGraph;
import ru.course.graphapp.service.CycleCounter;
import ru.course.graphapp.service.GraphGenerator;
import ru.course.graphapp.service.PerformanceTimer;
import ru.course.graphapp.view.MainFrame;
import java.awt.event.ActionEvent;
public class AppController {
    private final MainFrame frame;
    private final GraphGenerator generator = new GraphGenerator();
    private final CycleCounter counter = new CycleCounter();
    private final PerformanceTimer timer = new PerformanceTimer();
    public AppController(MainFrame frame) {
        this.frame = frame;
    }
    public void bind() {
        frame.getGenerateButton().addActionListener(this::onGenerateAndCalculate);
    }
    private void onGenerateAndCalculate(ActionEvent event) {
        clearError();
        resetResult();
        try {
            int nodeCount = parseField(frame.getNodeField().getText(), "узлов");
            int loopCount = parseField(frame.getLoopField().getText(), "петель");
            runCalculation(nodeCount, loopCount);
        } catch (NumberFormatException e) {
            showError("Введите целое число");
        } catch (InvalidGraphParametersException | GraphGenerationException e) {
            showError(e.getMessage());
        } catch (RuntimeException e) {
            showError("Ошибка при работе приложения: " + e.getMessage());
        }
    }
    private void runCalculation(int nodeCount, int loopCount)
            throws InvalidGraphParametersException, GraphGenerationException {
        DirectedGraph graph = generator.generate(nodeCount, loopCount);
        frame.getGraphPanel().setGraph(graph);
        timer.start();
        var analysis = counter.analyze(graph);
        timer.stop();
        var result = new CalculationResult(
                graph,
                analysis.loopCount(),
                analysis.masonDeterminant(),
                timer.getElapsedMillis());
        updateResultLabel(result);
    }
    private void updateResultLabel(CalculationResult result) {
        frame.getResultLabel().setText(String.format(
                "Найдено петель: %d (Δ = %.1f). Время расчета: %.3f мс",
                result.loopCount(), result.masonDelta(), result.elapsedMillis()));
    }
    private void resetResult() {
        frame.getResultLabel().setText("Найдено петель: —. Время расчета: —");
    }
    private int parseField(String text, String fieldName) {
        if (text == null || text.trim().isEmpty()) {
            throw new NumberFormatException("Пустое поле: " + fieldName);
        }
        return Integer.parseInt(text.trim());
    }
    private void showError(String message) {
        frame.getErrorArea().setText(message);
    }
    private void clearError() {
        frame.getErrorArea().setText("");
    }
}