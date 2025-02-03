package models;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class CityMap {
    private final int width ;
    private final int height;
    private final List<Mapelement> [][] grid; // create grid for all the elements.

    @SuppressWarnings("unchecked")
    public CityMap(int width, int height) {
        this.width = width;
        this.height = height;
        this.grid = new ArrayList[width][height];

        for (int x = 0; x < width; x++){
            for (int y = 0; y < height; y++){
                grid[x][y] = new ArrayList<>();
            }
        }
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

    

    private boolean isgrid(int x,int y){
        return x >= 0 && x < width && y >= 0 && y < height;
    }

    //add element in the map
    public void addElement(int x,int y, Mapelement element){
        if(isgrid(x,y)){
            grid[x][y].add(element);
        }
    }

    // get the element
    public List<Mapelement> getElements(int x,int y){
        if(isgrid(x,y)){
            return grid[x][y];
        }
        return new ArrayList<>();
    }

    public int getWidth(){return width;}
    public int getHeight(){return height;}
}