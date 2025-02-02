package model;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

// Doesnt work currently, will fix later
@Deprecated
public class RoadIntersectionTest {

    private RoadIntersection roadIntersection;

    @BeforeEach
    public void setUp() {
        roadIntersection = new RoadIntersection();
    }

    @Test
    public void testAddRoad() {
        Road road = new Road("Main Street");
        roadIntersection.addRoad(road);
        assertTrue(roadIntersection.getRoads().contains(road));
    }

    @Test
    public void testRemoveRoad() {
        Road road = new Road("Main Street");
        roadIntersection.addRoad(road);
        roadIntersection.removeRoad(road);
        assertFalse(roadIntersection.getRoads().contains(road));
    }

    @Test
    public void testGetRoads() {
        Road road1 = new Road("Main Street");
        Road road2 = new Road("Second Street");
        roadIntersection.addRoad(road1);
        roadIntersection.addRoad(road2);
        assertEquals(2, roadIntersection.getRoads().size());
    }
}
