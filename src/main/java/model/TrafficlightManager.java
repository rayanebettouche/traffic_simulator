package model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import utils.Direction;

/*
 * Manager all the trafficlight in the intersection.
 * Get all the trafficlight from the incoming road and manage thier time
 */
public class TrafficlightManager implements Serializable{

    private Intersection intersection;// the intersection

    private List<TrafficLight> trafficLights; // the list of the trafficlights from the incoming road

    /*
     * creat the trafficlightmanager
     */
    public TrafficlightManager(Intersection intersection) {
        this.intersection = intersection;
        this.trafficLights = new ArrayList<>();
        initializeTrafficLights();
        intersection.setTrafficlightManager(this);
    }

    /*
     * add all the trafficlight into the list
     */
    private void initializeTrafficLights() {
        for (Road road : intersection.getRoads()) {
            if (road.hasTrafficLight()) {
                for (Lane lane : road.getLanes()) {
                    TrafficLight tr = road.getTrafficLightForLane(lane);
                    if (tr != null && !trafficLights.contains(tr)) {
                        trafficLights.add(tr);
                    }
                }

            }
        }
    }

    /*
     * get the list
     */
    public List<TrafficLight> getTrafficLights() {
        return trafficLights;
    }

    /*
     * get a direction from the incomingroad and set the different state
     * set the direction chose and the direction inverse green
     * and the other is red , the light will change automatique
     */
    public void coordinateInitialState() {
        List<Direction> availableDirections = new ArrayList<>();
        // get all the direction
        for (Road road : intersection.getRoads()) {
            for (Lane lane : road.getLanes()) {
                if (!availableDirections.contains(lane.getDirection())) {
                    availableDirections.add(lane.getDirection());
                }
            }
        }

        // if the incomingroad is null return
        if (availableDirections.isEmpty()) {
            return;
        }

        // choose a direction random
        Random random = new Random();
        Direction chosen = availableDirections.get(random.nextInt(availableDirections.size()));

        boolean hasAnyLeft = trafficLights.stream()
                .flatMap(tl -> tl.getLights().stream())
                .anyMatch(light -> light.getType() == TrafficLight.SignalType.LEFT);

        if (hasAnyLeft) {
            for (TrafficLight tl : trafficLights) {
                for (TrafficLight.Light light : tl.getLights()) {
                    light.setRedDuration(30000);
                }
            }
            return;
        }

        // use switch for the different situation
        switch (chosen) {
            case NORTH:
                // Set NORTH and SOUTH to green and other to red
                for (Road road : intersection.getRoads()) {
                    TrafficLight tl = null;
                    for (Lane lane : road.getLanes()) {
                        if (lane.getEndIntersection() == road.getStartIntersection()) {
                            tl = road.getStartTrafficLight();
                            break;
                        } else if (lane.getEndIntersection() == road.getEndIntersection()) {
                            tl = road.getendTrafficLight();
                            break;
                        }
                    }
                    if (tl != null) {
                        if (road.hasDirection(Direction.NORTH) || road.hasDirection(Direction.SOUTH)) {
                            if (tl.getLights().size() == 2) {
                                for (TrafficLight.Light light : tl.getLights()) {
                                    if (light.getType() == TrafficLight.SignalType.STRAIGHT) {
                                        light.setInitialState(TrafficLight.LightState.GREEN, 13000);
                                    } else {
                                        light.setInitialState(TrafficLight.LightState.RED, 15000);
                                    }
                                }
                            } else {
                                tl.getLights()
                                        .forEach(light -> light.setInitialState(TrafficLight.LightState.GREEN, 13000));
                            }
                        } else {
                            if (tl.getLights().size() == 2) {
                                for (TrafficLight.Light light : tl.getLights()) {
                                    if (light.getType() == TrafficLight.SignalType.STRAIGHT) {
                                        light.setInitialState(TrafficLight.LightState.RED, 15000);
                                    } else {
                                        light.setInitialState(TrafficLight.LightState.RED, 30000);
                                    }
                                }
                            } else {
                                if (hasAnyLeft) {
                                    tl.getLights().forEach(
                                            light -> light.setInitialState(TrafficLight.LightState.RED, 30000));
                                } else {
                                    tl.getLights().forEach(
                                            light -> light.setInitialState(TrafficLight.LightState.RED, 15000));
                                }
                            }
                        }
                    }
                }
                break;

            case SOUTH:
                // SET NORTH AND SOUTH to green
                for (Road road : intersection.getRoads()) {
                    TrafficLight tl = null;
                    for (Lane lane : road.getLanes()) {
                        if (lane.getEndIntersection() == road.getStartIntersection()) {
                            tl = road.getStartTrafficLight();
                            break;
                        } else if (lane.getEndIntersection() == road.getEndIntersection()) {
                            tl = road.getendTrafficLight();
                            break;
                        }
                    }
                    if (tl != null) {
                        if (road.hasDirection(Direction.EAST) || road.hasDirection( Direction.WEST)) {
                            if (tl.getLights().size() == 2) {
                                for (TrafficLight.Light light : tl.getLights()) {
                                    if (light.getType() == TrafficLight.SignalType.STRAIGHT) {
                                        light.setInitialState(TrafficLight.LightState.GREEN, 13000);
                                    } else {
                                        light.setInitialState(TrafficLight.LightState.RED, 15000);
                                    }
                                }
                            } else {
                                tl.getLights()
                                        .forEach(light -> light.setInitialState(TrafficLight.LightState.GREEN, 13000));
                            }
                        } else {
                            if (tl.getLights().size() == 2) {
                                for (TrafficLight.Light light : tl.getLights()) {
                                    if (light.getType() == TrafficLight.SignalType.STRAIGHT) {
                                        light.setInitialState(TrafficLight.LightState.RED, 15000);
                                    } else {
                                        light.setInitialState(TrafficLight.LightState.RED, 30000);
                                    }
                                }
                            } else {
                                if (hasAnyLeft) {
                                    tl.getLights().forEach(
                                            light -> light.setInitialState(TrafficLight.LightState.RED, 30000));
                                } else {
                                    tl.getLights().forEach(
                                            light -> light.setInitialState(TrafficLight.LightState.RED, 15000));
                                }
                            }
                        }
                    }
                }
                break;

            case EAST:
                for (Road road : intersection.getRoads()) {
                    TrafficLight tl = null;
                    for (Lane lane : road.getLanes()) {
                        if (lane.getEndIntersection() == road.getStartIntersection()) {
                            tl = road.getStartTrafficLight();
                            break;
                        } else if (lane.getEndIntersection() == road.getEndIntersection()) {
                            tl = road.getendTrafficLight();
                            break;
                        }
                    }
                    if (tl != null) {
                        if (road.hasDirection( Direction.WEST) || road.hasDirection( Direction.EAST)) {
                            if (tl.getLights().size() == 2) {
                                for (TrafficLight.Light light : tl.getLights()) {
                                    if (light.getType() == TrafficLight.SignalType.STRAIGHT) {
                                        light.setInitialState(TrafficLight.LightState.GREEN, 13000);
                                    } else {
                                        light.setInitialState(TrafficLight.LightState.RED, 15000);
                                    }
                                }
                            } else {
                                tl.getLights()
                                        .forEach(light -> light.setInitialState(TrafficLight.LightState.GREEN, 13000));
                            }
                        } else {
                            if (tl.getLights().size() == 2) {
                                for (TrafficLight.Light light : tl.getLights()) {
                                    if (light.getType() == TrafficLight.SignalType.STRAIGHT) {
                                        light.setInitialState(TrafficLight.LightState.RED, 15000);
                                    } else {
                                        light.setInitialState(TrafficLight.LightState.RED, 30000);
                                    }
                                }
                            } else {
                                if (hasAnyLeft) {
                                    tl.getLights().forEach(
                                            light -> light.setInitialState(TrafficLight.LightState.RED, 30000));
                                } else {
                                    tl.getLights().forEach(
                                            light -> light.setInitialState(TrafficLight.LightState.RED, 15000));
                                }
                            }
                        }
                    }
                }
                break;

            case WEST:
                for (Road road : intersection.getRoads()) {
                    TrafficLight tl = null;
                    for (Lane lane : road.getLanes()) {
                        if (lane.getEndIntersection() == road.getStartIntersection()) {
                            tl = road.getStartTrafficLight();
                            break;
                        } else if (lane.getEndIntersection() == road.getEndIntersection()) {
                            tl = road.getendTrafficLight();
                            break;
                        }
                    }
                    if (tl != null) {
                        if (road.hasDirection( Direction.EAST) || road.hasDirection( Direction.WEST)) {
                            if (tl.getLights().size() == 2) {
                                for (TrafficLight.Light light : tl.getLights()) {
                                    if (light.getType() == TrafficLight.SignalType.STRAIGHT) {
                                        light.setInitialState(TrafficLight.LightState.GREEN, 13000);
                                    } else {
                                        light.setInitialState(TrafficLight.LightState.RED, 15000);
                                    }
                                }
                            } else {
                                tl.getLights()
                                        .forEach(light -> light.setInitialState(TrafficLight.LightState.GREEN, 13000));
                            }
                        } else {
                            if (tl.getLights().size() == 2) {
                                for (TrafficLight.Light light : tl.getLights()) {
                                    if (light.getType() == TrafficLight.SignalType.STRAIGHT) {
                                        light.setInitialState(TrafficLight.LightState.RED, 15000);
                                    } else {
                                        light.setInitialState(TrafficLight.LightState.RED, 30000);
                                    }
                                }
                            } else {
                                if (hasAnyLeft) {
                                    tl.getLights().forEach(
                                            light -> light.setInitialState(TrafficLight.LightState.RED, 30000));
                                } else {
                                    tl.getLights().forEach(
                                            light -> light.setInitialState(TrafficLight.LightState.RED, 15000));
                                }
                            }
                        }
                    }
                }
                break;

            default:
                // other situation
                break;
        }

    }

}
