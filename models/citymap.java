package models;

public class citymap {
    private final int width ;
    private final int height;
    private final Mapelement [][] grid;

    public citymap(int width, int height) {
        this.width = width;
        this.height = height;
        this.grid = new Mapelement[width][height];
    }

    private boolean isgrid(int x,int y){
        return x >= 0 && x <= width && y >= 0 && y <= height;
    }

    public void setElement(int x,int y, Mapelement element){
        if(isgrid(x,y)){
            grid[x][y] = element;
        }
    }

    public Mapelement getelements(int x,int y){
        if(isgrid(x,y)){
            return grid[x][y];
        }
        return null;
    }

    public int getWidth(){return width;}
    public int getHeight(){return height;}
}