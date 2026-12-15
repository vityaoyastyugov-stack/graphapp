package ru.course.graphapp.view;
import org.graphstream.graph.Graph;
import org.graphstream.graph.implementations.SingleGraph;
import org.graphstream.ui.swing_viewer.SwingViewer;
import org.graphstream.ui.view.View;
import org.graphstream.ui.view.Viewer;
import ru.course.graphapp.model.DirectedGraph;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.util.List;
public class GraphPanel extends JPanel {
    private static final String STYLESHEET =
            "graph { padding: 25px; fill-color: #f7f7f7; } " +
                    "node { " +
                    "    size: 26px; " +
                    "    fill-color: #cfe8f5; " +
                    "    stroke-mode: plain; " +
                    "    stroke-color: #2c3e50; " +
                    "    stroke-width: 1.5px; " +
                    "    text-color: #000000; " +
                    "    text-size: 12px; " +
                    "    text-alignment: center; " +
                    "} " +
                    "edge { " +
                    "    fill-color: #555555; " +
                    "    size: 1px; " +
                    "    arrow-size: 8px; " +
                    "    arrow-shape: arrow; " +
                    "}";
    private final Graph gsGraph;
    private final Viewer viewer;
    private final View view;
    public GraphPanel() {
        setLayout(new BorderLayout());
        setBackground(new Color(247, 247, 247));
        System.setProperty("org.graphstream.ui", "swing");
        gsGraph = new SingleGraph("DirectedGraph");
        viewer = new SwingViewer(gsGraph, Viewer.ThreadingModel.GRAPH_IN_GUI_THREAD);
        view = viewer.addDefaultView(false);
        if (view instanceof Component) {
            add((Component) view, BorderLayout.CENTER);
        }
    }
    public void setGraph(DirectedGraph graph) {
        gsGraph.clear();
        gsGraph.setAttribute("ui.stylesheet", STYLESHEET);
        List<Integer> nodes = List.copyOf(graph.getNodes());
        int count = nodes.size();
        double radius = 170.0;
        double centerX = 250.0;
        double centerY = 250.0;
        for (int i = 0; i < count; i++) {
            int nodeId = nodes.get(i);
            double angle = -Math.PI / 2 + 2.0 * Math.PI * i / Math.max(1, count);
            double x = centerX + radius * Math.cos(angle);
            double y = centerY - radius * Math.sin(angle);
            var node = gsGraph.addNode(String.valueOf(nodeId));
            node.setAttribute("ui.label", String.valueOf(nodeId));
            // В GraphStream 2.0 координаты задаются одним атрибутом "xy"
            node.setAttribute("xy", x, y);
        }
        for (int[] edge : graph.getEdges()) {
            String edgeId = edge[0] + "-" + edge[1];
            if (gsGraph.getEdge(edgeId) == null) {
                gsGraph.addEdge(edgeId, String.valueOf(edge[0]), String.valueOf(edge[1]), true);
            }
        }
        view.getCamera().setAutoFitView(true);
    }
}