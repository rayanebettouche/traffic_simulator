package controller;

import java.util.Map;

import model.CityMap;
import view.MapEditor;

public class EditorController {
     private CityMap Originalcity;
    private CityMap updatedCity;
    

    private MapEditor view;

    public EditorController(CityMap city,MapEditor editor){
        this.Originalcity = city;
        if (city == null) {
            this.Originalcity = new CityMap();
        }
        this.view=editor;

    }

    public void copyOriginalintoUpdated() {
        updatedCity.getIntersections().addAll(Originalcity.getIntersections());
        updatedCity.getRoads().addAll(Originalcity.getRoads());
        updatedCity.getVehicles().addAll(Originalcity.getVehicles());
        updatedCity.getResidences().addAll(Originalcity.getResidences());

    }   
    public CityMap getUpdatedCity() {
        return updatedCity;
    }

    public void setUpdatedCity(CityMap updatedCity) {
        this.updatedCity = updatedCity;
    }
}
