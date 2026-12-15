package ru.course.graphapp.model;
public record CalculationResult(
        DirectedGraph graph,
        int loopCount,
        double masonDelta,
        double elapsedMillis
) {
}