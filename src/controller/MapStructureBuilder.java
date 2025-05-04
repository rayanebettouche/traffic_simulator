package controller;

import model.map.*;
import model.traffic.LightPhase;
import model.traffic.TrafficLightManager;

import java.util.*;

public class MapStructureBuilder {
    private final CityMap cityMap;

    public MapStructureBuilder(CityMap map) {
        this.cityMap = map;
    }

    public void build() {
        assignTurnDirectionNextLaneAndGroup();
        generateTrafficLightPhases();
    }

    // === Step 1: Infer TurnDirection, assign nextLane, and categorize into
    // LaneGroup ===
    private void assignTurnDirectionNextLaneAndGroup() {
        for (Intersection intersection : cityMap.getIntersections()) {
            // Reset incoming LaneGroups
            for (Direction dir : Direction.values()) {
                intersection.getIncoming().put(dir, new LaneGroup());
            }

            // Clear and prepare outgoing lanes list
            intersection.clearOutgoingLanes();

            // Scan connected roads and group lanes
            for (Road road : intersection.getConnectedRoads()) {
                Intersection other = (road.getA() == intersection) ? road.getB() : road.getA();
                Direction dirToOther = getDirectionBetween(intersection, other);
                if (dirToOther == null)
                    continue;

                for (Lane lane : road.getLanesBtoA()) {
                    if (lane.getTo() == intersection) {
                        intersection.getIncoming().get(dirToOther).addStraightLane(lane);
                    }
                }
                for (Lane lane : road.getLanesAtoB()) {
                    if (lane.getFrom() == intersection) {
                        intersection.addOutgoingLane(lane);
                    }
                }
            }

            List<Lane> outgoingLanes = intersection.getOutgoingLanes();
            Set<Lane> usedOutLanes = new HashSet<>();

            // Determine if reuse is allowed
            int totalIncoming = intersection.getIncoming().values().stream().mapToInt(g -> g.getAllLanes().size())
                    .sum();
            boolean allowReuse = totalIncoming > outgoingLanes.size();

            // For each incoming lane, determine its turn and next lane
            for (Direction fromDir : Direction.values()) {
                LaneGroup incomingGroup = intersection.getIncoming().get(fromDir);
                if (incomingGroup == null)
                    continue;

                for (Lane inLane : incomingGroup.getAllLanes()) {
                    // Track TurnDirection assignment
                    Set<TurnDirection> turnDirectionsAssigned = new HashSet<>();

                    for (Lane outLane : outgoingLanes) {
                        // Skip already used outgoing lanes if not allowed to reuse
                        if (!allowReuse && usedOutLanes.contains(outLane))
                            continue;

                        Direction toDir = getDirectionBetween(intersection, outLane.getTo());
                        TurnDirection turn = calculateTurn(fromDir, toDir);

                        // If TurnDirection is already assigned for this direction, continue
                        if (turn != null && !turnDirectionsAssigned.contains(turn)) {
                            inLane.setTurnDirection(turn);
                            inLane.setNextLane(outLane);
                            usedOutLanes.add(outLane);
                            turnDirectionsAssigned.add(turn);

                            // Assign into proper group by turn
                            LaneGroup group = intersection.getIncoming().get(fromDir);
                            switch (turn) {
                                case LEFT -> group.addLeftTurnLane(inLane);
                                case STRAIGHT -> group.addStraightLane(inLane);
                                case RIGHT -> group.addRightTurnLane(inLane);
                            }
                            break; // Only assign one turn direction per lane
                        }
                    }
                }
            }
        }
    }

    private Direction getDirectionBetween(Intersection from, Intersection to) {
        GridCell a = from.getLocation();
        GridCell b = to.getLocation();
        int dx = b.getX() - a.getX();
        int dy = b.getY() - a.getY();

        if (dx == 0 && dy > 0)
            return Direction.SOUTH;
        if (dx == 0 && dy < 0)
            return Direction.NORTH;
        if (dy == 0 && dx > 0)
            return Direction.EAST;
        if (dy == 0 && dx < 0)
            return Direction.WEST;

        return null;
    }

    private TurnDirection calculateTurn(Direction from, Direction to) {
        if (from == null || to == null)
            return null;

        int diff = (to.ordinal() - from.ordinal() + 4) % 4;
        return switch (diff) {
            case 0 -> TurnDirection.STRAIGHT;
            case 1 -> TurnDirection.RIGHT;
            case 3 -> TurnDirection.LEFT;
            default -> null; // invalid (e.g., U-turn)
        };
    }

    // === Step 2: Generate traffic light phases ===
    private void generateTrafficLightPhases() {
        for (Intersection intersection : cityMap.getIntersections()) {
            TrafficLightManager tlm = new TrafficLightManager(); // Create a new TrafficLightManager for each
                                                                 // intersection

            // Generate phases based on incoming lanes
            for (Direction fromDir : Direction.values()) {
                LaneGroup incomingGroup = intersection.getIncoming().get(fromDir);
                if (incomingGroup == null)
                    continue;

                // Create LightPhase for Left Turn
                LightPhase leftTurnPhase = new LightPhase();
                leftTurnPhase.description = "Left Turn Phase from " + fromDir;
                leftTurnPhase.greenLanes = new HashSet<>(incomingGroup.getLeftTurnLanes());
                tlm.addPhase(leftTurnPhase);

                // Create LightPhase for Straight
                LightPhase straightPhase = new LightPhase();
                straightPhase.description = "Straight Phase from " + fromDir;
                straightPhase.greenLanes = new HashSet<>(incomingGroup.getStraightLanes());
                tlm.addPhase(straightPhase);

                // Create LightPhase for Right Turn
                LightPhase rightTurnPhase = new LightPhase();
                rightTurnPhase.description = "Right Turn Phase from " + fromDir;
                rightTurnPhase.greenLanes = new HashSet<>(incomingGroup.getRightTurnLanes());
                tlm.addPhase(rightTurnPhase);
            }

            // Store TrafficLightManager in Intersection or some global state if needed
            intersection.setTrafficLightManager(tlm);
        }
    }

}
