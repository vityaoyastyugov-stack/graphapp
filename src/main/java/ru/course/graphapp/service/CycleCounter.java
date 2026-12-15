package ru.course.graphapp.service;
import ru.course.graphapp.model.DirectedGraph;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
public class CycleCounter {
    private static final int MAX_LOOPS_FOR_L2 = 3000;
    public record Analysis(int loopCount, double masonDeterminant) {
    }
    public Analysis analyze(DirectedGraph graph) {
        EnumerationResult res = enumerate(graph, true);
        double delta = 1.0 - res.loopCount;
        if (res.cycles != null && res.loopCount <= MAX_LOOPS_FOR_L2) {
            for (int i = 0; i < res.cycles.size(); i++) {
                for (int j = i + 1; j < res.cycles.size(); j++) {
                    if (disjoint(res.cycles.get(i), res.cycles.get(j))) {
                        delta += 1.0;
                    }
                }
            }
        }

        int loops = (int) Math.min(Integer.MAX_VALUE, res.loopCount);
        return new Analysis(loops, delta);
    }
    public int countLoops(DirectedGraph graph) {
        return (int) Math.min(Integer.MAX_VALUE, enumerate(graph, false).loopCount);
    }
    public double calculateMasonDeterminant(DirectedGraph graph) {
        return analyze(graph).masonDeterminant();
    }
    private boolean disjoint(Set<Integer> a, Set<Integer> b) {
        for (int node : a) {
            if (b.contains(node)) {
                return false;
            }
        }
        return true;
    }
    private static class EnumerationResult {
        long loopCount;
        List<Set<Integer>> cycles;
    }
    private EnumerationResult enumerate(DirectedGraph graph, boolean storeCycles) {
        EnumerationResult result = new EnumerationResult();
        if (graph.getNodeCount() == 0 || graph.getEdges().isEmpty()) {
            if (storeCycles) {
                result.cycles = new ArrayList<>();
            }
            return result;
        }
        if (storeCycles) {
            result.cycles = new ArrayList<>();
        }
        for (int start : graph.getNodes()) {
            boolean[] visited = new boolean[graph.getNodeCount()];
            visited[start] = true;
            List<Integer> path = new ArrayList<>();
            path.add(start);
            dfs(graph, start, start, visited, start, path, result, storeCycles);
        }
        return result;
    }
    private void dfs(DirectedGraph graph, int start, int current,
                     boolean[] visited, int minNode, List<Integer> path,
                     EnumerationResult result, boolean storeCycles) {
        for (int next : graph.getNeighbors(current)) {
            if (next == start) {
                result.loopCount++;
                if (storeCycles) {
                    if (result.loopCount <= MAX_LOOPS_FOR_L2) {
                        result.cycles.add(new HashSet<>(path));
                    } else if (!result.cycles.isEmpty()) {
                        result.cycles.clear();
                    }
                }
            } else if (next > minNode && !visited[next]) {
                visited[next] = true;
                path.add(next);
                dfs(graph, start, next, visited, minNode, path, result, storeCycles);
                path.remove(path.size() - 1);
                visited[next] = false;
            }
        }
    }
}