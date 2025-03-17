package model;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class RoadTest {
    private Road road;
    
    @Mock
    private Intersection startIntersection;
    
    @Mock
    private Intersection endIntersection;
    
    @Mock
    private TrafficLight trafficLight;
    
    @BeforeEach
    void setUp() {
        // Configure only the necessary mock behavior for length calculation
        when(startIntersection.distanceTo(endIntersection)).thenReturn(141.42);
        
        // Create road with mocked dependencies
        road = new Road(1, "Test Road", startIntersection, endIntersection, 50, 2, trafficLight);
    }
    
    @Test
    void testRoadConstructor() {
        // Test basic properties
        assertEquals(1, road.getId(), "Road ID should be 1");
        assertEquals("Test Road", road.getName(), "Road name should be 'Test Road'");
        assertEquals(startIntersection, road.getStartIntersection(), "Start intersection should match");
        assertEquals(endIntersection, road.getEndIntersection(), "End intersection should match");
        assertEquals(50, road.getMaxSpeed(), "Max speed should be 50");
        assertEquals(2, road.getNumLanes(), "Number of lanes should be 2");
        assertTrue(road.hasTrafficLight(), "Road should have a traffic light");
        
        // Verify interactions with intersections
        verify(startIntersection).addOutgoingRoad(road);
        verify(endIntersection).addIncomingRoad(road);
    }
    
    @Test
    void testGetLength() {
        // Test length calculation
        assertEquals(141.42, road.getLength(), 0.01, "Road length should be correctly calculated");
        verify(startIntersection).distanceTo(endIntersection);
    }
    
    @Test
    void testGetDirection() {
        // Configure mocks for vertical road test
        when(startIntersection.getX()).thenReturn(100);
        when(endIntersection.getX()).thenReturn(100);
        Road verticalRoad = new Road(2, "Vertical Road", startIntersection, endIntersection, 50, 2, trafficLight);
        assertEquals(1, verticalRoad.getDirection(), "Vertical road should return 1");
        
        // Reconfigure mocks for horizontal road test
        when(startIntersection.getX()).thenReturn(0);
        when(endIntersection.getX()).thenReturn(100);
        Road horizontalRoad = new Road(3, "Horizontal Road", startIntersection, endIntersection, 50, 2, trafficLight);
        assertEquals(-1, horizontalRoad.getDirection(), "Horizontal road should return -1");
    }
    
    @Test
    void testEquals() {
        // Test equality with same ID
        Road sameRoad = new Road(1, "Different Name", startIntersection, endIntersection, 60, 3, trafficLight);
        assertTrue(road.equals(sameRoad), "Roads with same ID should be equal");
        
        // Test inequality with different ID
        Road differentRoad = new Road(2, "Test Road", startIntersection, endIntersection, 50, 2, trafficLight);
        assertFalse(road.equals(differentRoad), "Roads with different IDs should not be equal");
        
        // Test with null
        assertFalse(road.equals(null), "Road should not be equal to null");
        
        // Test with different object type
        assertFalse(road.equals("A string"), "Road should not be equal to different object type");
    }
    
    @Test
    void testTrafficLightManagement() {
        // Test traffic light getter
        assertNotNull(road.getTrafficLight(), "Traffic light should not be null");
        assertEquals(trafficLight, road.getTrafficLight(), "Traffic light should match the one set");
        
        // Test traffic light setter
        TrafficLight newTrafficLight = mock(TrafficLight.class);
        road.setTrafficLight(newTrafficLight);
        assertEquals(newTrafficLight, road.getTrafficLight(), "New traffic light should be set correctly");
        
        // Test removing traffic light
        road.setTrafficLight(null);
        assertFalse(road.hasTrafficLight(), "Road should not have traffic light after setting to null");
    }
    
    @Test
    void testLaneWidth() {
        assertEquals(75, road.getLANE_WIDTH(), "Lane width should be 75");
    }
}
