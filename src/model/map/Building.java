package model.map;

public class Building extends MapElement {
    private String buildingType; // "Residential", "Commercial", ...

    public Building(String type) {
        this.buildingType = type;
    }

    public String getBuildingType() {
        return buildingType;
    }

    @Override
    public String getType() {
        return "Building";
    }
}