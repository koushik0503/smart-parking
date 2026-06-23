package parking;

import java.util.*;

/**
 * Graph represents the parking lot layout.
 * Nodes = parking slots, Edges = paths between slots with distances.
 * Dijkstra's algorithm finds shortest path from entry (node 0) to any slot.
 */
public class Graph {
    private int totalSlots;
    private Map<Integer, List<int[]>> adjList; // slot -> [[neighbor, distance], ...]

    public Graph(int totalSlots) {
        this.totalSlots = totalSlots;
        this.adjList    = new HashMap<>();
        for (int i = 0; i <= totalSlots; i++) {
            adjList.put(i, new ArrayList<>());
        }
    }

    // Add bidirectional edge (path) between two slots
    public void addEdge(int from, int to, int distance) {
        adjList.get(from).add(new int[]{to, distance});
        adjList.get(to).add(new int[]{from, distance});
    }

    /**
     * Dijkstra's Algorithm
     * Returns shortest distances from entry point (node 0) to ALL slots.
     * Time Complexity: O((V + E) log V)
     */
    public int[] dijkstra(int source) {
        int[] dist = new int[totalSlots + 1];
        Arrays.fill(dist, Integer.MAX_VALUE);
        dist[source] = 0;

        // Priority Queue: [distance, slotId]
        PriorityQueue<int[]> pq = new PriorityQueue<>(Comparator.comparingInt(a -> a[0]));
        pq.offer(new int[]{0, source});

        while (!pq.isEmpty()) {
            int[] curr     = pq.poll();
            int currDist   = curr[0];
            int currSlot   = curr[1];

            if (currDist > dist[currSlot]) continue; // stale entry

            for (int[] neighbor : adjList.getOrDefault(currSlot, new ArrayList<>())) {
                int nextSlot = neighbor[0];
                int weight   = neighbor[1];
                int newDist  = dist[currSlot] + weight;

                if (newDist < dist[nextSlot]) {
                    dist[nextSlot] = newDist;
                    pq.offer(new int[]{newDist, nextSlot});
                }
            }
        }
        return dist;
    }

    // Get shortest path distance from entry to a specific slot
    public int getShortestDistance(int targetSlot) {
        int[] distances = dijkstra(0); // 0 = entry point
        return distances[targetSlot];
    }

    // Print graph layout
    public void printGraph() {
        System.out.println("\n📍 Parking Lot Graph Layout:");
        System.out.println("─".repeat(40));
        for (int i = 0; i <= totalSlots; i++) {
            List<int[]> neighbors = adjList.get(i);
            if (neighbors != null && !neighbors.isEmpty()) {
                System.out.printf("Slot %2d → ", i);
                for (int[] n : neighbors) {
                    System.out.printf("[Slot %d, %dm] ", n[0], n[1]);
                }
                System.out.println();
            }
        }
    }

    public int getTotalSlots()                           { return totalSlots; }
    public Map<Integer, List<int[]>> getAdjList()        { return adjList; }
}
