package ru.course.graphapp;
import org.junit.jupiter.api.Test;
import ru.course.graphapp.exception.GraphGenerationException;
import ru.course.graphapp.exception.InvalidGraphParametersException;
import ru.course.graphapp.service.GraphGenerator;
import static org.junit.jupiter.api.Assertions.*;
class GraphGeneratorTest {
    private final GraphGenerator generator = new GraphGenerator();
    @Test
    void generatesCorrectNodeCount() throws Exception {
        var graph = generator.generate(10, 0);
        assertEquals(10, graph.getNodeCount());
    }
    @Test
    void rejectsNegativeNodes() {
        assertThrows(InvalidGraphParametersException.class,
                () -> generator.generate(-5, 2));
    }
    @Test
    void rejectsNegativeLoops() {
        assertThrows(InvalidGraphParametersException.class,
                () -> generator.generate(10, -3));
    }
    @Test
    void rejectsImpossibleLoops() {
        assertThrows(GraphGenerationException.class,
                () -> generator.generate(2, 100));
    }
}
