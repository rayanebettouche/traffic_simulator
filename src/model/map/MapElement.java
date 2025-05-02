package model.map;

public abstract class MapElement {
    protected GridCell location;

    public void setLocation(GridCell cell) {
        this.location = cell;
    }

    public GridCell getLocation() {
        return location;
    }

    public int getX() {
        return location != null ? location.getX() : -1;
    }

    public int getY() {
        return location != null ? location.getY() : -1;
    }

    public abstract String getType();
}
