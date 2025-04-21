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
    private void initializeTrafficLights(){
        for(Road road : intersection.getIncomingRoads()){
            if(road.hasTrafficLight() && intersection.equals(road.getEndIntersection())){
                trafficLights.add(road.getendTrafficLight());
            }
        }
        for(Road road : intersection.getOutgoingRoads()){
            if (road.hasTrafficLight() && intersection.equals(road.getStartIntersection())){
                trafficLights.add(road.getStartTrafficLight());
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
        //get all the direction
        for (Road road : intersection.getIncomingRoads()) {
            if(road.isVertical()){
                Direction d = Direction.NORTH;
                if (!availableDirections.contains(d)) {
                    availableDirections.add(d);
                }
            }else{
                Direction d = Direction.WEST;
                if (!availableDirections.contains(d)) {
                    availableDirections.add(d);
                }
            }
        }
        for (Road road : intersection.getOutgoingRoads()) {
            if(road.isVertical()){
                Direction d = Direction.SOUTH;
                if (!availableDirections.contains(d)) {
                    availableDirections.add(d);
                }
            }else{
                Direction d = Direction.EAST;
                if (!availableDirections.contains(d)) {
                    availableDirections.add(d);
                }
            }
        }
        
        //if the incomingroad is null return
        if(availableDirections.isEmpty()){
            return;
        }

        //choose a direction random
        Random random = new Random();
        Direction chosen = availableDirections.get(random.nextInt(availableDirections.size()));

        //use switch for the different situation
        switch(chosen){
            case NORTH:
                //Set NORTH and SOUTH to green and other to red
                for (Road road : intersection.getIncomingRoads()) {
                    TrafficLight tl = road.getendTrafficLight();
                    if (tl != null) {
                        if (road.isHorizontal()) {
                            if(tl.getLights().size() == 2){
                                for(TrafficLight.Light light : tl.getLights()){
                                    if(light.getType() == TrafficLight.SignalType.STRAIGHT){
                                        light.setInitialState(TrafficLight.LightState.GREEN, 8000);
                                    }else{
                                        light.setInitialState(TrafficLight.LightState.RED, 10000);
                                    }
                                }
                            }else{
                                tl.getLights().forEach(light -> light.setInitialState(TrafficLight.LightState.GREEN, 8000));
                            }
                        } else {
                            if(tl.getLights().size() == 2){
                                for(TrafficLight.Light light : tl.getLights()){
                                    if(light.getType() == TrafficLight.SignalType.STRAIGHT){
                                        light.setInitialState(TrafficLight.LightState.RED, 20000);
                                    }else{
                                        light.setInitialState(TrafficLight.LightState.RED, 30000);
                                    }
                                }
                            }else{
                                tl.getLights().forEach(light -> light.setInitialState(TrafficLight.LightState.RED, 20000));
                            }
                        }
                    }
                }
                for (Road road : intersection.getOutgoingRoads()) {
                    TrafficLight tl = road.getStartTrafficLight();
                    if (tl != null) {
                        if (road.isHorizontal()) {
                            if(tl.getLights().size() == 2){
                                for(TrafficLight.Light light : tl.getLights()){
                                    if(light.getType() == TrafficLight.SignalType.STRAIGHT){
                                        light.setInitialState(TrafficLight.LightState.GREEN, 8000);
                                    }else{
                                        light.setInitialState(TrafficLight.LightState.RED, 10000);
                                    }
                                }
                            }else{
                                tl.getLights().forEach(light -> light.setInitialState(TrafficLight.LightState.GREEN, 8000));
                            }
                        } else {
                            if(tl.getLights().size() == 2){
                                for(TrafficLight.Light light : tl.getLights()){
                                    if(light.getType() == TrafficLight.SignalType.STRAIGHT){
                                        light.setInitialState(TrafficLight.LightState.RED, 20000);
                                    }else{
                                        light.setInitialState(TrafficLight.LightState.RED, 30000);
                                    }
                                }
                            }else{
                                tl.getLights().forEach(light -> light.setInitialState(TrafficLight.LightState.RED, 20000));
                            }
                        }
                    }
                }
                break;

            case SOUTH:
                //SET NORTH AND SOUTH to green
                for (Road road : intersection.getIncomingRoads()) {
                    TrafficLight tl = road.getendTrafficLight();
                    if (tl != null) {
                        if (road.isHorizontal()) {
                            if(tl.getLights().size() == 2){
                                for(TrafficLight.Light light : tl.getLights()){
                                    if(light.getType() == TrafficLight.SignalType.STRAIGHT){
                                        light.setInitialState(TrafficLight.LightState.GREEN, 8000);
                                    }else{
                                        light.setInitialState(TrafficLight.LightState.RED, 10000);
                                    }
                                }
                            }else{
                                tl.getLights().forEach(light -> light.setInitialState(TrafficLight.LightState.GREEN, 8000));
                            }
                        } else {
                            if(tl.getLights().size() == 2){
                                for(TrafficLight.Light light : tl.getLights()){
                                    if(light.getType() == TrafficLight.SignalType.STRAIGHT){
                                        light.setInitialState(TrafficLight.LightState.RED, 20000);
                                    }else{
                                        light.setInitialState(TrafficLight.LightState.RED, 30000);
                                    }
                                }
                            }else{
                                tl.getLights().forEach(light -> light.setInitialState(TrafficLight.LightState.RED, 20000));
                            }
                        }
                    }
                }
                for (Road road : intersection.getOutgoingRoads()) {
                    TrafficLight tl = road.getStartTrafficLight();
                    if (tl != null) {
                        if (road.isHorizontal()) {
                            if(tl.getLights().size() == 2){
                                for(TrafficLight.Light light : tl.getLights()){
                                    if(light.getType() == TrafficLight.SignalType.STRAIGHT){
                                        light.setInitialState(TrafficLight.LightState.GREEN, 8000);
                                    }else{
                                        light.setInitialState(TrafficLight.LightState.RED, 10000);
                                    }
                                }
                            }else{
                                tl.getLights().forEach(light -> light.setInitialState(TrafficLight.LightState.GREEN, 8000));
                            }
                        } else {
                            if(tl.getLights().size() == 2){
                                for(TrafficLight.Light light : tl.getLights()){
                                    if(light.getType() == TrafficLight.SignalType.STRAIGHT){
                                        light.setInitialState(TrafficLight.LightState.RED, 20000);
                                    }else{
                                        light.setInitialState(TrafficLight.LightState.RED, 30000);
                                    }
                                }
                            }else{
                                tl.getLights().forEach(light -> light.setInitialState(TrafficLight.LightState.RED, 20000));
                            }
                        }
                    }
                }
                break;

            case EAST:
                for (Road road : intersection.getIncomingRoads()) {
                    TrafficLight tl = road.getendTrafficLight();
                    if (tl != null) {
                        if (road.isVertical()) {
                            if(tl.getLights().size() == 2){
                                for(TrafficLight.Light light : tl.getLights()){
                                    if(light.getType() == TrafficLight.SignalType.STRAIGHT){
                                        light.setInitialState(TrafficLight.LightState.GREEN, 8000);
                                    }else{
                                        light.setInitialState(TrafficLight.LightState.RED, 10000);
                                    }
                                }
                            }else{
                                tl.getLights().forEach(light -> light.setInitialState(TrafficLight.LightState.GREEN, 8000));
                            }
                        } else {
                            if(tl.getLights().size() == 2){
                                for(TrafficLight.Light light : tl.getLights()){
                                    if(light.getType() == TrafficLight.SignalType.STRAIGHT){
                                        light.setInitialState(TrafficLight.LightState.RED, 20000);
                                    }else{
                                        light.setInitialState(TrafficLight.LightState.RED, 30000);
                                    }
                                }
                            }else{
                                tl.getLights().forEach(light -> light.setInitialState(TrafficLight.LightState.RED, 20000));
                            }
                        }
                    }
                }
                for (Road road : intersection.getOutgoingRoads()) {
                    TrafficLight tl = road.getStartTrafficLight();
                    if (tl != null) {
                        if (road.isVertical()) {
                            if(tl.getLights().size() == 2){
                                for(TrafficLight.Light light : tl.getLights()){
                                    if(light.getType() == TrafficLight.SignalType.STRAIGHT){
                                        light.setInitialState(TrafficLight.LightState.GREEN, 8000);
                                    }else{
                                        light.setInitialState(TrafficLight.LightState.RED, 5000);
                                    }
                                }
                            }else{
                                tl.getLights().forEach(light -> light.setInitialState(TrafficLight.LightState.GREEN, 8000));
                            }
                        } else {
                            if(tl.getLights().size() == 2){
                                for(TrafficLight.Light light : tl.getLights()){
                                    if(light.getType() == TrafficLight.SignalType.STRAIGHT){
                                        light.setInitialState(TrafficLight.LightState.RED, 20000);
                                    }else{
                                        light.setInitialState(TrafficLight.LightState.RED, 30000);
                                    }
                                }
                            }else{
                                tl.getLights().forEach(light -> light.setInitialState(TrafficLight.LightState.RED, 20000));
                            }
                        }
                    }
                }
                break;

            case WEST:
                for (Road road : intersection.getIncomingRoads()) {
                    TrafficLight tl = road.getendTrafficLight();
                    if (tl != null) {
                        if (road.isVertical()) {
                            if(tl.getLights().size() == 2){
                                for(TrafficLight.Light light : tl.getLights()){
                                    if(light.getType() == TrafficLight.SignalType.STRAIGHT){
                                        light.setInitialState(TrafficLight.LightState.GREEN, 8000);
                                    }else{
                                        light.setInitialState(TrafficLight.LightState.RED, 10000);
                                    }
                                }
                            }else{
                                tl.getLights().forEach(light -> light.setInitialState(TrafficLight.LightState.GREEN, 8000));
                            }
                        } else {
                            if(tl.getLights().size() == 2){
                                for(TrafficLight.Light light : tl.getLights()){
                                    if(light.getType() == TrafficLight.SignalType.STRAIGHT){
                                        light.setInitialState(TrafficLight.LightState.RED, 20000);
                                    }else{
                                        light.setInitialState(TrafficLight.LightState.RED, 30000);
                                    }
                                }
                            }else{
                                tl.getLights().forEach(light -> light.setInitialState(TrafficLight.LightState.RED, 20000));
                            }
                        }
                    }
                }
                for (Road road : intersection.getOutgoingRoads()) {
                    TrafficLight tl = road.getStartTrafficLight();
                    if (tl != null) {
                        if (road.isVertical()) {
                            if(tl.getLights().size() == 2){
                                for(TrafficLight.Light light : tl.getLights()){
                                    if(light.getType() == TrafficLight.SignalType.STRAIGHT){
                                        light.setInitialState(TrafficLight.LightState.GREEN, 8000);
                                    }else{
                                        light.setInitialState(TrafficLight.LightState.RED, 10000);
                                    }
                                }
                            }else{
                                tl.getLights().forEach(light -> light.setInitialState(TrafficLight.LightState.GREEN, 8000));
                            }
                        } else {
                            if(tl.getLights().size() == 2){
                                for(TrafficLight.Light light : tl.getLights()){
                                    if(light.getType() == TrafficLight.SignalType.STRAIGHT){
                                        light.setInitialState(TrafficLight.LightState.RED, 20000);
                                    }else{
                                        light.setInitialState(TrafficLight.LightState.RED, 30000);
                                    }
                                }
                            }else{
                                tl.getLights().forEach(light -> light.setInitialState(TrafficLight.LightState.RED, 20000));
                            }
                        }
                    }
                }
                break;

            default:
                //other situation
                break;
        }
            
        

    }


}
