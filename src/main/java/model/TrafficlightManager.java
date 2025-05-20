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
    private List<TrafficLight> trafficLights2;

    /*
     * creat the trafficlightmanager
     */
    public TrafficlightManager(Intersection intersection) {
        this.intersection = intersection;
        this.trafficLights = new ArrayList<>();
        this.trafficLights2 = new ArrayList<>();
        initializeTrafficLights();
        intersection.setTrafficlightManager(this);
    }

    /*
     * add all the trafficlight into the list
     */
    private void initializeTrafficLights() {
        for (Road road : intersection.getRoads()) {
            if (road.hasTrafficLight()) {
                TrafficLight tl = null;
                if (intersection.equals(road.getStartIntersection())) {
                    tl = road.getStartTrafficLight();
                } else if (intersection.equals(road.getEndIntersection())) {
                    tl = road.getendTrafficLight();
                }

                if (tl != null) {
                    if (road.isHorizontal()) {
                        if (!trafficLights.contains(tl)) {
                            trafficLights.add(tl);
                        }
                    }else if (road.isVertical()) {
                        if (!trafficLights2.contains(tl)) {
                            trafficLights2.add(tl);
                        }
                    }
                }
            }
        }
    }

    /*
     * get the list
     */
    public List<TrafficLight> gethorizonTrafficLights() {
        return trafficLights;
    }

    public List<TrafficLight> getverticalTrafficLights() {
        return trafficLights2;
    }

    /*
     * get a direction from the incomingroad and set the different state
     * set the direction chose and the direction inverse green
     * and the other is red , the light will change automatique
     */
    public void coordinateInitialState() {
        boolean horizontalGoesGreen = new Random().nextBoolean();

        TrafficLight.LightState horizState = horizontalGoesGreen? TrafficLight.LightState.GREEN : TrafficLight.LightState.RED;
        TrafficLight.LightState vertState = horizontalGoesGreen? TrafficLight.LightState.RED : TrafficLight.LightState.GREEN;


        for (TrafficLight tl : trafficLights) {
            for (TrafficLight.Light light : tl.getLights()) {
                if (horizontalGoesGreen) {
                    if (light.getType() == TrafficLight.SignalType.STRAIGHT) {
                        light.setInitialState(TrafficLight.LightState.GREEN, 3000);
                    }else{
                        light.setInitialState(TrafficLight.LightState.RED,5000);
                    }
                }else{
                    if (light.getType() == TrafficLight.SignalType.STRAIGHT) {
                        light.setInitialState(TrafficLight.LightState.RED, 10000);
                    }
                    else{
                        light.setInitialState(TrafficLight.LightState.RED,15000);
                    }
                }
            }
        }

        for (TrafficLight tl : trafficLights2) {
            for (TrafficLight.Light light : tl.getLights()) {
               if (!horizontalGoesGreen) {
                    if (light.getType() == TrafficLight.SignalType.STRAIGHT) {
                        light.setInitialState(TrafficLight.LightState.GREEN, 3000);
                    }else{
                        light.setInitialState(TrafficLight.LightState.RED,5000);
                    }
               }else{
                    if (light.getType() == TrafficLight.SignalType.STRAIGHT) {
                        light.setInitialState(TrafficLight.LightState.RED, 10000);
                    }
                    else{
                        light.setInitialState(TrafficLight.LightState.RED,15000);
                    }
                }
            }
        }

    }

}
