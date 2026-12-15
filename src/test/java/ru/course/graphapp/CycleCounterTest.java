package ru.course.graphapp;
import org.junit.jupiter.api.Test;
import ru.course.graphapp.model.DirectedGraph;
import ru.course.graphapp.service.CycleCounter;
import static org.junit.jupiter.api.Assertions.assertEquals;
class CycleCounterTest {
    private final CycleCounter counter = new CycleCounter();
    @Test
    void emptyGraphHasNoLoops() {
        assertEquals(0, counter.countLoops(new DirectedGraph()));
    }
    @Test
    void singleLoopCountedOnce() {
        var graph = new DirectedGraph();
        graph.addNode(0);
        graph.addNode(1);
        graph.addEdge(0, 1);
        graph.addEdge(1, 0);
        assertEquals(1, counter.countLoops(graph));
    }
    @Test
    void twoIndependentLoops() {
        var graph = new DirectedGraph();
        for (int i = 0; i < 4; i++) graph.addNode(i);
        graph.addEdge(0, 1);
        graph.addEdge(1, 0);
        graph.addEdge(2, 3);
        graph.addEdge(3, 2);
        assertEquals(2, counter.countLoops(graph));
    }
}