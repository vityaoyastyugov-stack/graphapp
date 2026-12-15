package ru.course.graphapp.service;
import ru.course.graphapp.exception.GraphGenerationException;
import ru.course.graphapp.exception.InvalidGraphParametersException;
import ru.course.graphapp.model.DirectedGraph;
import java.util.ArrayList;
import java.util.List;
public class GraphGenerator {
    private static final long MAX_PATHS = 1_000_000_000L;
    private static final int MAX_NODES = 30;
    private static final int MAX_LOOPS = 100_000;
    public DirectedGraph generate(int nodeCount, int loopCount)
            throws InvalidGraphParametersException, GraphGenerationException {
        validateParameters(nodeCount, loopCount);
        var graph = createNodes(nodeCount);
        connectChain(graph, 0, nodeCount);
        if (loopCount > 0) {
            checkPossibleLoops(nodeCount, loopCount);
            addEdgesUntilLoopCount(graph, nodeCount, loopCount);
        }
        verifyLoopCount(graph, loopCount);
        return graph;
    }
    private void validateParameters(int nodeCount, int loopCount)
            throws InvalidGraphParametersException {

        if (nodeCount <= 0) {
            throw new InvalidGraphParametersException(
                    "Количество узлов должно быть положительным числом");
        }
        if (loopCount < 0) {
            throw new InvalidGraphParametersException(
                    "Количество петель не может быть отрицательным");
        }
        if (nodeCount > MAX_NODES) {
            throw new InvalidGraphParametersException(
                    "Слишком много узлов: максимум " + MAX_NODES);
        }
        if (loopCount > MAX_LOOPS) {
            throw new InvalidGraphParametersException(
                    "Слишком много петель: максимум " + MAX_LOOPS);
        }
    }
    private DirectedGraph createNodes(int nodeCount) {
        var graph = new DirectedGraph();
        for (int i = 0; i < nodeCount; i++) {
            graph.addNode(i);
        }
        return graph;
    }
    private void connectChain(DirectedGraph graph, int from, int nodeCount) {
        for (int i = from; i < nodeCount - 1; i++) {
            graph.addEdge(i, i + 1);
        }
    }
    private void checkPossibleLoops(int nodeCount, int loopCount)
            throws GraphGenerationException {
        if (loopCount > maxPossibleLoops(nodeCount)) {
            throw new GraphGenerationException(
                    "Невозможно построить граф с " + loopCount +
                            " петлями при " + nodeCount + " узлах");
        }
    }
    private void addEdgesUntilLoopCount(DirectedGraph graph, int nodeCount, int loopCount)
            throws GraphGenerationException {
        long currentLoops = 0;
        List<int[]> candidates = buildCandidates(nodeCount);
        while (currentLoops < loopCount) {
            int[] edge = findBestEdge(graph, candidates, currentLoops, loopCount);
            if (edge == null) {
                throw new GraphGenerationException(
                        "Не удалось построить граф с " + loopCount +
                                " петлями при " + nodeCount + " узлах");
            }
            long added = countSimplePaths(graph, edge[1], edge[0]);
            graph.addEdge(edge[0], edge[1]);
            currentLoops += added;
        }
    }
    private int[] findBestEdge(DirectedGraph graph, List<int[]> candidates,
                               long currentLoops, int targetLoops) {
        int[] bestEdge = null;
        long bestAdded = -1;
        for (int[] edge : candidates) {
            if (hasEdge(graph, edge[0], edge[1])) {
                continue;
            }
            long added = countSimplePaths(graph, edge[1], edge[0]);
            if (added == 0) {
                continue;
            }
            if (currentLoops + added <= targetLoops && added > bestAdded) {
                bestAdded = added;
                bestEdge = edge;
            }
        }
        return bestEdge;
    }
    private List<int[]> buildCandidates(int nodeCount) {
        List<int[]> candidates = new ArrayList<>();
        for (int u = 0; u < nodeCount; u++) {
            for (int v = 0; v < nodeCount; v++) {
                if (u != v) {
                    candidates.add(new int[]{u, v});
                }
            }
        }
        candidates.sort((a, b) -> {
            boolean aToZero = a[1] == 0;
            boolean bToZero = b[1] == 0;
            if (aToZero != bToZero) return aToZero ? -1 : 1;

            boolean aBack = a[0] > a[1];
            boolean bBack = b[0] > b[1];
            if (aBack != bBack) return aBack ? -1 : 1;

            return Integer.compare(b[0] - b[1], a[0] - a[1]);
        });
        return candidates;
    }
    private boolean hasEdge(DirectedGraph graph, int from, int to) {
        for (int[] edge : graph.getEdges()) {
            if (edge[0] == from && edge[1] == to) {
                return true;
            }
        }
        return false;
    }
    private long countSimplePaths(DirectedGraph graph, int from, int to) {
        boolean[] visited = new boolean[graph.getNodeCount()];
        return countPathsDfs(graph, from, to, visited);
    }
    private long countPathsDfs(DirectedGraph graph, int current, int target, boolean[] visited) {
        if (current == target) {
            return 1;
        }
        visited[current] = true;
        long total = 0;

        for (int next : graph.getNeighbors(current)) {
            if (!visited[next]) {
                total += countPathsDfs(graph, next, target, visited);
                if (total >= MAX_PATHS) {
                    return MAX_PATHS;
                }
            }
        }

        visited[current] = false;
        return total;
    }
    private long maxPossibleLoops(int nodeCount) {
        if (nodeCount <= 1) {
            return 0;
        }
        long total = 0;
        long factorial = 1;
        for (int k = 2; k <= nodeCount; k++) {
            factorial *= (k - 1);
            total += binomial(nodeCount, k) * factorial;
            if (total < 0 || total > Long.MAX_VALUE / 2) {
                return Long.MAX_VALUE / 2;
            }
        }
        return total;
    }
    private long binomial(int n, int k) {
        long result = 1;
        for (int i = 1; i <= k; i++) {
            result = result * (n - k + i) / i;
        }
        return result;
    }
    private void verifyLoopCount(DirectedGraph graph, int expected)
            throws GraphGenerationException {
        var counter = new CycleCounter();
        int actual = counter.countLoops(graph);
        if (actual != expected) {
            throw new GraphGenerationException(
                    "Сгенерированный граф содержит " + actual +
                            " петель вместо ожидаемых " + expected);
        }
    }
}