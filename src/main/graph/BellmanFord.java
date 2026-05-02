package xyz.hnd.dsa.graph;

import xyz.hnd.dsa.app.ConsoleUI;
import java.util.*;

public class BellmanFord {

    public Map<String, Integer> shortestPath(Graph graph, String source) {
        return shortestPathWithSteps(graph, source, false);
    }


    public Map<String, Integer> shortestPathWithSteps(Graph graph, String source) {
        return shortestPathWithSteps(graph, source, true);
    }

    private Map<String, Integer> shortestPathWithSteps(Graph graph, String source, boolean logSteps) {
        Map<String, Integer> dist = new HashMap<>();
        for (String node : graph.getAdjacencyList().keySet()) {
            dist.put(node, Integer.MAX_VALUE);
        }
        dist.put(source, 0);

        int V = graph.getAdjacencyList().size();
        int iteration = 0;

        if (logSteps) {
            ConsoleUI.printInfo("Initialize: dist[" + source + "] = 0");
        }

        for (int i = 1; i <= V - 1; i++) {
            boolean updated = false;
            iteration++;

            if (logSteps) {
                ConsoleUI.printInfo("Iteration " + iteration + ":");
            }

            for (String u : graph.getAdjacencyList().keySet()) {
                if (dist.get(u) == Integer.MAX_VALUE) continue;
                for (Graph.Edge e : graph.getAdjacencyList().get(u)) {
                    int newDist = dist.get(u) + e.weight;
                    if (newDist < dist.get(e.to)) {
                        dist.put(e.to, newDist);
                        updated = true;
                        if (logSteps) {
                            ConsoleUI.printInfo("  Relax edge " + u + " → " + e.to + ": distance updated to " + newDist);
                        }
                    }
                }
            }

            if (!updated) {
                if (logSteps) {
                    ConsoleUI.printInfo("  No updates → early termination");
                }
                break;
            }
        }


        return dist;
    }
}