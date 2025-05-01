package model.map;

public class CityMap {
    private final GridCell[][] grid;

    public CityMap(int rows, int cols) {
        grid = new GridCell[rows][cols];
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                grid[i][j] = new GridCell();
            }
        }
    }

    public int getRows() {
        return grid.length;
    }

    public int getCols() {
        return grid[0].length;
    }

    public GridCell getCell(int row, int col) {
        return grid[row][col];
    }
}
