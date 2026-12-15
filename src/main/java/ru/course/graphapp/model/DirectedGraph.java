package ru.course.graphapp.model;
import java.util.*;
public class DirectedGraph {
    private final Set<Integer> nodes = new TreeSet<>();
    private final Map<Integer, List<Integer>> adjacency = new HashMap<>();
    public void addNode(int id) {
        nodes.add(id);
        adjacency.putIfAbsent(id, new ArrayList<>());
    }
    public void addEdge(int from, int to) {
        if (!nodes.contains(from) || !nodes.contains(to)) {
            throw new IllegalArgumentException(
                    "Нельзя добавить дугу " + from + " -> " + to + ": узел не существует");
        }
        List<Integer> neighbors = adjacency.get(from);
        if (!neighbors.contains(to)) {
            neighbors.add(to);
        }
    }
    public Set<Integer> getNodes() {
        return new TreeSet<>(nodes);
    }
    public List<int[]> getEdges() {
        List<int[]> edges = new ArrayList<>();
        for (Map.Entry<Integer, List<Integer>> entry : adjacency.entrySet()) {
            for (int to : entry.getValue()) {
                edges.add(new int[]{entry.getKey(), to});
            }
        }
        return edges;
    }
    public List<Integer> getNeighbors(int node) {
        return new ArrayList<>(adjacency.getOrDefault(node, Collections.emptyList()));
    }
    public int getNodeCount() {
        return nodes.size();
    }
}