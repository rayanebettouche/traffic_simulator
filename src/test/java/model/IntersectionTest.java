package model;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;

@ExtendWith(MockitoExtension.class)
public class IntersectionTest {

    private Intersection intersection;

    @Mock
    private Road mockRoad;

    @BeforeEach
    public void setUp() {
        intersection = new Intersection(1, "Test Intersection", 0, 0);
    }

    @Test
    public void testAddRoad() {
        intersection.addIncomingRoad(mockRoad);
        assertTrue(intersection.getIncomingRoads().contains(mockRoad));
    }

    @Test
    public void testRemoveRoad() {
        intersection.addIncomingRoad(mockRoad);
        int initialSize = intersection.getIncomingRoads().size();
        intersection.getIncomingRoads().remove(mockRoad);
        assertEquals(initialSize - 1, intersection.getIncomingRoads().size());
    }

    @Test
    public void testGetRoads() {
        Road mockRoad2 = mock(Road.class);
        
        intersection.addIncomingRoad(mockRoad);
        intersection.addIncomingRoad(mockRoad2);
        
        List<Road> incomingRoads = intersection.getIncomingRoads();
        assertEquals(2, incomingRoads.size());
        assertTrue(incomingRoads.contains(mockRoad));
        assertTrue(incomingRoads.contains(mockRoad2));
    }

    @Test
    public void testGetId() {
        assertEquals(1, intersection.getId());
    }

    @Test
    public void testGetName() {
        assertEquals("Test Intersection", intersection.getName());
    }

    @Test
    public void testGetCoordinates() {
        assertEquals(0, intersection.getX());
        assertEquals(0, intersection.getY());
    }

    @Test
    public void testDistanceTo() {
        Intersection other = new Intersection(2, "Other Intersection", 3, 4);
        assertEquals(5.0, intersection.distanceTo(other), 0.001);
    }

    @Test
    public void testAddOutgoingRoad() {
        Road mockOutgoingRoad = mock(Road.class);
        
        intersection.addOutgoingRoad(mockOutgoingRoad);
        assertTrue(intersection.getOutgoingRoads().contains(mockOutgoingRoad));
    }

    @Test
    public void testGetOutgoingRoads() {
        Road mockOutgoingRoad1 = mock(Road.class);
        Road mockOutgoingRoad2 = mock(Road.class);
        
        intersection.addOutgoingRoad(mockOutgoingRoad1);
        intersection.addOutgoingRoad(mockOutgoingRoad2);
        
        List<Road> outgoingRoads = intersection.getOutgoingRoads();
        assertEquals(2, outgoingRoads.size());
        assertTrue(outgoingRoads.contains(mockOutgoingRoad1));
        assertTrue(outgoingRoads.contains(mockOutgoingRoad2));
    }

    @Test
    public void testHandlePriorityWithNoWaitingCars() {
        intersection.handlePriority();
        assertTrue(intersection.getWaitingcar().isEmpty());
    }
}
