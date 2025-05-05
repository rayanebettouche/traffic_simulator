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
        System.out.println("构建中，当前路口数量：" + cityMap.getIntersections().size());

        // === Step 0: Reset all incoming maps and outgoing lists ===
        for (Intersection intersection : cityMap.getIntersections()) {
            for (Direction dir : Direction.values()) {
                intersection.getIncoming().put(dir, new LaneGroup());
            }
            intersection.clearOutgoingLanes();
        }

        // === Step 0.5: Re-assign incoming lanes into intersections ===
        for (Lane lane : cityMap.getLanes()) {
            Intersection to = lane.getTo();
            Intersection from = lane.getFrom();
            if (to == null || from == null)
                continue;

            Direction dir = Direction.getDirectionBetween(from, to);
            if (dir == null)
                continue;

            LaneGroup group = to.getIncoming().get(dir);
            if (group != null) {
                group.addStraightLane(lane); // 初始加入，后续按 turn 分类重分
            }
        }

        // === Step 1: 构建 outgoing lanes ===
        for (Intersection intersection : cityMap.getIntersections()) {
            for (Road road : intersection.getConnectedRoads()) {
                for (Lane lane : road.getLanesAtoB()) {
                    if (lane.getFrom() == intersection) {
                        intersection.addOutgoingLane(lane);
                    }
                }
                for (Lane lane : road.getLanesBtoA()) {
                    if (lane.getFrom() == intersection) {
                        intersection.addOutgoingLane(lane);
                    }
                }
            }
        }

        // === Step 2: 计算 turnDirection、nextLane 并分类 ===
        for (Intersection intersection : cityMap.getIntersections()) {
            List<Lane> outgoingLanes = intersection.getOutgoingLanes();
            Set<Lane> usedOutLanes = new HashSet<>();

            int totalIncoming = intersection.getIncoming().values().stream()
                    .mapToInt(g -> g.getAllLanes().size()).sum();
            boolean allowReuse = totalIncoming > outgoingLanes.size();

            for (Direction fromDir : Direction.values()) {
                LaneGroup incomingGroup = intersection.getIncoming().get(fromDir);
                if (incomingGroup == null)
                    continue;

                for (Lane inLane : new ArrayList<>(incomingGroup.getAllLanes())) {
                    Set<TurnDirection> assignedTurns = new HashSet<>();

                    for (Lane outLane : outgoingLanes) {
                        if (!allowReuse && usedOutLanes.contains(outLane))
                            continue;

                        Direction toDir = Direction.getDirectionBetween(intersection, outLane.getTo());
                        TurnDirection turn = Direction.calculateTurn(fromDir, toDir);

                        if (turn != null && !assignedTurns.contains(turn)) {
                            inLane.setTurnDirection(turn);
                            inLane.setNextLane(outLane);
                            usedOutLanes.add(outLane);
                            assignedTurns.add(turn);

                            // 重新分组
                            switch (turn) {
                                case LEFT -> incomingGroup.addLeftTurnLane(inLane);
                                case STRAIGHT -> incomingGroup.addStraightLane(inLane);
                                case RIGHT -> incomingGroup.addRightTurnLane(inLane);
                            }
                            break;
                        }
                    }
                }
            }
        }
    }

    // === Step 2: Generate traffic light phases ===
    private void generateTrafficLightPhases() {
        // TODO:Later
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
