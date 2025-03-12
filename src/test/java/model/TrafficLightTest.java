package model;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class TrafficLightTest {
    
    private TrafficLight trafficLight; // Assuming TrafficLight is the class to be tested
    private Road mockRoad; // Mock for the Road class

    @BeforeEach
    public void setUp() {
        mockRoad = mock(Road.class); // Create a mock Road object
        when(mockRoad.getId()).thenReturn(1); // Assuming getId() returns an integer ID
        trafficLight = new TrafficLight(1, mockRoad, 5000, 5000, 2000); // Initialize the TrafficLight object
    }

    @Test
    public void testInitialLightColor() {
        assertEquals(TrafficLight.LightState.RED, trafficLight.getCurrentState()); // Check initial state
    }

    @Test
    public void testChangeLightColor() {
        trafficLight.switchState(); // Manually switch state for testing
        assertEquals(TrafficLight.LightState.GREEN, trafficLight.getCurrentState());
    }

    @Test
    public void testTrafficLightWithMock() {
        TrafficLight mockTrafficLight = mock(TrafficLight.class);
        when(mockTrafficLight.getCurrentState()).thenReturn(TrafficLight.LightState.YELLOW);
        
        assertEquals(TrafficLight.LightState.YELLOW, mockTrafficLight.getCurrentState());
        verify(mockTrafficLight).getCurrentState(); // Verify that getCurrentState was called
    }
}
