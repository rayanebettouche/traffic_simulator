package model;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

import main.java.model.Intersection;
import main.java.model.Point;
import main.java.model.Road;

/*Based on wenxiang's idea, I've reconstructed the map.
 *now has only three lists to store everything. 
 *List of intersections and roads
 *and a list of stop point for the car */

public class CityMap {
    private List<Intersection> intersections;//list of intersections
    private List<Road> roads;//list of roads
    private List<Point> stopPoints;// list of stop points; 

    /*
     * Constructs of the CityMap
     */

    public CityMap() {
        this.intersections = new ArrayList<>();
        this.roads = new ArrayList<>();
    }

    /*
     * add intersection to the list
     */

    public void addIntersection(Intersection intersection){
        intersections.add(intersection);
    }

    /*
     * add road to the list
     */

    public void addRoad(Road road){
        roads.add(road);
    }

    /*
     * find a intersection by id
     */

    public Intersection findIntersectionBYid(int id){
        for(Intersection intersection : intersections){
            if(intersection.getId() == id){
                return intersection;
            }
        }
        return null;
    }

    /*
     * two getter for two list
     */

    public List<Intersection> getIntersections(){
        return intersections;
    }

    public List<Road> getRoads(){
        return roads;
    }
    public static CityMap makeExample(){
        try{
            BufferedReader br = new BufferedReader(new FileReader("src/models/citymap.txt"));
            String line;
            int numRows = 0;
            int numCols = 0;

            List<String> lines = new ArrayList<>();
            while ((line  = br.readLine()) != null) {
                lines.add(line);
                numRows ++;
                numCols = Math.max(numCols, line.length());
            }
            br.close();

            char[][] cityGrid = new char[numRows][numCols];
            for(int i = 0; i < numRows; i++){
                String row = lines.get(i);
                for(int j = 0; j < numCols; j++){
                    cityGrid[i][j] = row.charAt(j);
                }
            }

            CityMap citymap = new CityMap(numCols, numRows);
            for(int y = 0; y < numRows; y++){
                for(int x = 0; x < numCols; x++){
                    switch (cityGrid[y][x]) {
                        case 'H':
                            citymap.addElement(x, y, new House(x,y));
                            break;
                        default:
                            break;
                    }
                }
            }
            
            return citymap;
        } catch (IOException e){
            e.printStackTrace();
        }
        return null;
    }

    
}