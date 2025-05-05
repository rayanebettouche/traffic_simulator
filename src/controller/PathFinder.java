package controller;

import model.map.*;
import java.util.*;

public class PathFinder {

    public List<Lane> findPath(Lane start, Lane goal) {
        System.out.println("Start Lane: " + start.getFrom() + " → " + start.getTo());
        System.out.println("Goal Lane: " + goal.getFrom() + " → " + goal.getTo());
        System.out.println("Start Turn: " + start.getTurnDirection());

        // Dijkstra algorithm
        Map<Lane, Double> distance = new HashMap<>();
        Map<Lane, Lane> previous = new HashMap<>();
        PriorityQueue<Lane> queue = new PriorityQueue<>(Comparator.comparingDouble(distance::get));

        distance.put(start, 0.0);
        queue.add(start);

        while (!queue.isEmpty()) {
            Lane current = queue.poll();

            if (current.equals(goal)) {
                return reconstructPath(previous, goal);
            }

            for (Lane neighbor : getNextLanes(current)) {
                // TODO: weight of the edge can be adjusted based on traffic conditions
                // For now, we assume all edges have equal weight of 1.0
                double alt = distance.get(current) + 1;

                if (alt < distance.getOrDefault(neighbor, Double.POSITIVE_INFINITY)) {
                    distance.put(neighbor, alt);
                    previous.put(neighbor, current);
                    queue.add(neighbor);
                }
            }
        }

        return Collections.emptyList(); // No path found
    }

    // reconstruct the path from start to goal using the previous map
    private List<Lane> reconstructPath(Map<Lane, Lane> previous, Lane goal) {
        List<Lane> path = new LinkedList<>();
        for (Lane at = goal; at != null; at = previous.get(at)) {
            path.add(0, at);
        }
        return path;
    }

    // gets the next lanes from the current lane
    private List<Lane> getNextLanes(Lane current) {
        List<Lane> nextLanes = new ArrayList<>();

        Intersection intersection = current.getTo(); // the end of the current lane
        if (intersection == null)
            return nextLanes;

        List<Lane> outgoing = intersection.getOutgoingLanes();

        for (Lane out : outgoing) {
            // checks if the from
            if (!out.getFrom().equals(intersection))
                continue;

            // checks if the turning direction is correct
            Direction fromDir = Direction.getDirectionBetween(current.getFrom(), current.getTo());
            Direction toDir = Direction.getDirectionBetween(out.getFrom(), out.getTo());
            TurnDirection expected = Direction.calculateTurn(fromDir, toDir);

            System.out.println("Checking from: " + current.getFrom() + " → " + current.getTo());
            System.out.println("Candidate next: " + out.getFrom() + " → " + out.getTo());
            System.out.println("Expected turn: " + expected + " vs current's turn: " + current.getTurnDirection());

            if (current.getTurnDirection() == expected) {
                nextLanes.add(out);
            }
        }

        return nextLanes;
    }

}
