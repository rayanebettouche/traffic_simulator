package model;

import model.Vehicules.*;
import java.io.*;
import java.util.*;

/**
 * Class responsible for loading a citymap from a structured text file
 */
public class CityMapLoader {
    
    /**
     * Loads a citymap instance from a given file
     * The file must contain properly formatted sections for intersections, roads, and vehicles
     * This method parses the file line by line and reconstructs the map's structure and entities
     *
     * @param file the file to load the city map from
     * @return a fully constructed citymap instance containing intersections, roads, and vehicles
     * @throws IOException if an I/O error occurs while reading the file
     */
    public static CityMap loadFromFile(File file) throws IOException {
        CityMap cityMap = new CityMap();
        Map<Integer, Intersection> intersectionMap = new HashMap<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            String section = "";

            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;

                // update section
                if (line.equalsIgnoreCase("INTERSECTIONS") ||
                    line.equalsIgnoreCase("ROADS") ||
                    line.equalsIgnoreCase("VEHICLES")) {
                    section = line.toUpperCase();
                    continue;
                }

                String[] parts = line.split(",");

                switch (section) {
                    case "INTERSECTIONS": {
                        if (parts.length < 4) {
                            System.err.println("intersections line unvalid " + Arrays.toString(parts));
                            break;
                        }
                        int id = Integer.parseInt(parts[0]);
                        String name = parts[1];
                        int x = Integer.parseInt(parts[2]);
                        int y = Integer.parseInt(parts[3]);

                        Intersection intersection = new Intersection(id, name, x, y);
                        intersectionMap.put(id, intersection);
                        cityMap.addIntersection(intersection);
                        break;
                    }

                    case "ROADS": {
                        if (parts.length < 6) {
                            System.err.println("roads line unvalid " + Arrays.toString(parts));
                            break;
                        }
                        int id = Integer.parseInt(parts[0]);
                        String name = parts[1];
                        int startId = Integer.parseInt(parts[2]);
                        int endId = Integer.parseInt(parts[3]);
                        int maxSpeed = Integer.parseInt(parts[4]);
                        int numLanes = Integer.parseInt(parts[5]);

                        Intersection start = intersectionMap.get(startId);
                        Intersection end = intersectionMap.get(endId);

                        if (start == null || end == null) {
                            System.err.println("intersection missing for road " + id);
                            break;
                        }

                        // Adapte ici en fonction de la structure réelle de Road
                        Road road = new Road(id, name, start, end, maxSpeed, numLanes, 1, null);
                        cityMap.addRoad(road);
                        break;
                    }

                    case "VEHICLES": {
                        if (parts.length < 3) {
                            System.err.println("vehicles line unvalid " + Arrays.toString(parts));
                            break;
                        }
                        String type = parts[0];
                        int x = Integer.parseInt(parts[1]);
                        int y = Integer.parseInt(parts[2]);
                        int roadId  = Integer.parseInt(parts[3]);
                        int laneId = Integer.parseInt(parts[4]);
                        Road road = cityMap.findRoadById(roadId);
                        if (road == null) {
                            System.err.println("road not found for vehicle: " + roadId);
                            break;
                        }
                        List<Lane> lanes = road.getLanes();
                        if (laneId < 0 || laneId >= lanes.size()) {
                            System.err.println("lane index out of bounds for vehicle: " + laneId);
                            break;
                        }
                        Lane lane = lanes.get(laneId);

                        Vehicles v = switch (type) {
                            case "Car" -> new Car((int) x, (int) y, lane, road);
                            case "Truck" -> new Truck((int) x, (int) y, lane, road);
                            case "SportCar" -> new SportCar((int) x, (int) y, lane, road);
                            default -> {
                                System.err.println("unknown vehicle type " + type);
                                yield null;
                            }
                        };

                        if (v != null) cityMap.addVehicle(v);
                        break;
                    }

                    default:
                        System.err.println("unknown section " + section);
                }
            }
        }

        return cityMap;
    }
}
