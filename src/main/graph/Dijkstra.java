package xyz.hnd.dsa.graph;

import xyz.hnd.dsa.app.ConsoleUI;
import java.util.*;

public class Dijkstra {

    public Map<String, Integer> shortestPath(Graph graph, String source) {
        return shortestPathWithSteps(graph, source, false);
    }

    public Map<String, Integer> shortestPathWithSteps(Graph graph, String source) {
        return shortestPathWithSteps(graph, source, true);
    }

    private Map<String, Integer> shortestPathWithSteps(Graph graph, String source, boolean logSteps) {
        Map<String, Integer> dist = new HashMap<>();
        PriorityQueue<NodeDist> pq = new PriorityQueue<>((a, b) -> a.dist - b.dist);

        for (String node : graph.getAdjacencyList().keySet()) {
            dist.put(node, Integer.MAX_VALUE);
        }
        dist.put(source, 0);
        pq.add(new NodeDist(source, 0));

        if (logSteps) {
            ConsoleUI.printInfo("Initialize: dist[" + source + "] = 0");
        }

        while (!pq.isEmpty()) {
            NodeDist current = pq.poll();
            String u = current.node;
            int d = current.dist;

            if (d > dist.get(u)) continue;

            if (logSteps) {
                ConsoleUI.printInfo("Visit node: " + u + " (current distance: " + d + ")");
            }

            for (Graph.Edge e : graph.getAdjacencyList().get(u)) {
                int newDist = dist.get(u) + e.weight;
                if (newDist < dist.get(e.to)) {
                    dist.put(e.to, newDist);
                    pq.add(new NodeDist(e.to, newDist));
                    if (logSteps) {
                        ConsoleUI.printInfo("  Relax edge " + u + " → " + e.to + ": distance updated to " + newDist);
                    }
                }
            }
        }
        return dist;
    }

    private static class NodeDist {
        String node;
        int dist;

        NodeDist(String node, int dist) {
            this.node = node;
            this.dist = dist;
        }
    }
}