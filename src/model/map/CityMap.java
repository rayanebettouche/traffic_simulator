package model.map;

public class CityMap {
    private final int width, height;
    private final GridCell[][] grid;

    public CityMap(int width, int height) {
        this.width = width;
        this.height = height;
        this.grid = new GridCell[width][height];

        for (int i = 0; i < width; i++) {
            for (int j = 0; j < height; j++) {
                grid[i][j] = new GridCell(i, j);
            }
        }
    }

    public GridCell getCell(int x, int y) {
        if (x < 0 || x >= width || y < 0 || y >= height)
            return null;
        return grid[x][y];
    }

    public void placeIntersection(int x, int y, Intersection i) {
        GridCell cell = getCell(x, y);
        if (cell != null) {
            cell.setIntersection(i);
        }
    }

    public void placeRoadSegment(int x, int y, RoadSegment r) {
        GridCell cell = getCell(x, y);
        if (cell != null) {
            cell.setRoadSegment(r);
        }
    }

    public void placeBuilding(int x, int y, Building b) {
        GridCell cell = getCell(x, y);
        if (cell != null) {
            cell.setBuilding(b);
        }
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }
}
