package model.traffic;

import java.util.Set;

import model.map.Lane;

public class LightPhase {
    public Set<Lane> greenLanes; // Set of lanes that are allowed to pass in this phase
    public String description; // Description of this phase (e.g., "Left Turn Phase")
}
//