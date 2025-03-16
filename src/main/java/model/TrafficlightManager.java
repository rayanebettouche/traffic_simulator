package model;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import utils.Direction;


/*
 * Manager all the trafficlight in the intersection.
 * Get all the trafficlight from the incoming road and manage thier time
 */
public class TrafficlightManager{

    private Intersection intersection;// the intersection 

    private List<TrafficLight> trafficLights; // the list of the trafficlights from the incoming road

    /*
     * creat the trafficlightmanager
     */
    public TrafficlightManager(Intersection intersection) {
        this.intersection = intersection;
        this.trafficLights = new ArrayList<>();
        initializeTrafficLights();
    }

    /*
     * add all the trafficlight into the list
     */
    private void initializeTrafficLights(){
        for(Road road : intersection.getIncomingRoads()){
            if (road.hasTrafficLight()){
                trafficLights.add(road.getTrafficLight());
            }
        }
    }

    /*
     * get the list
     */
    public List<TrafficLight> getTrafficLights() {
        return trafficLights;
    }


}
