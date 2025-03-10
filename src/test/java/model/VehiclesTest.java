package model;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import model.Vehicules.*;

import utils.Direction;

public class VehiclesTest {

    @Mock
    private Road mockRoad;
    
    @Mock
    private Path mockPath;
    
    @Mock
    private Intersection startIntersection;
    
    @Mock
    private Intersection endIntersection;
    
    @Mock
    private Point mockPoint;

    private Car testCar;
    private Ambulance testAmbulance;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        
        // Setup mock road with different start and end intersections
        when(mockRoad.getMaxSpeed()).thenReturn(50);
        when(mockRoad.getStartIntersection()).thenReturn(startIntersection);
        when(mockRoad.getEndIntersection()).thenReturn(endIntersection);
        
        // Configure start intersection (100, 100)
        when(startIntersection.getX()).thenReturn(100);
        when(startIntersection.getY()).thenReturn(100);
        
        // Configure end intersection (100, 80) for vertical road going north
        when(endIntersection.getX()).thenReturn(100);
        when(endIntersection.getY()).thenReturn(80);
        
        // Create test vehicles
        testCar = new Car(mockRoad);
        testAmbulance = new Ambulance(mockRoad);
    }

    @Test
    public void testAccelerate() {
        testCar.accelerate(60);
        assertEquals(60.0, testCar.getSpeed(), 0.01, "Speed should be 60");
        
        testCar.accelerate(120);
        assertEquals(120.0, testCar.getSpeed(), 0.01, "Speed should be 120");
    }

    @Test
    public void testStop() {
        testCar.accelerate(50);
        testCar.stop();
        assertEquals(0.0, testCar.getSpeed(), 0.01, "Speed should be 0");
    }

    @Test
    public void testFollowMode() {
        // Setup mock path
        when(mockPath.isEndOfPath(anyDouble(), anyDouble())).thenReturn(false);
        
        assertFalse(testCar.isFollowMode(), "Follow mode should be initially disabled");
        
        testCar.setFollowVehicles(testAmbulance, mockPath);
        assertTrue(testCar.isFollowMode(), "Follow mode should be enabled");
        assertSame(testAmbulance, testCar.getFollowVehicles(), "The followed vehicle should be the ambulance");
        
        testCar.desactiveFollowVehicles();
        assertFalse(testCar.isFollowMode(), "Follow mode should be disabled");
        assertNull(testCar.getFollowVehicles(), "No vehicle should be followed");
    }

    @Test
    public void testRoll() {
        // Setup mock path and point
        Point mockPoint = mock(Point.class);
        when(mockPoint.getRoad()).thenReturn(mockRoad);
        when(mockPoint.getX()).thenReturn(100.0);  // Same X as start (vertical road)
        when(mockPoint.getY()).thenReturn(80.0);   // 20 units south
        
        when(mockPath.isEndOfPath(anyDouble(), anyDouble())).thenReturn(false);
        when(mockPath.getActualRoad()).thenReturn(mockRoad);
        when(mockPath.getStopPoint()).thenReturn(mockPoint);
        when(mockRoad.getMaxSpeed()).thenReturn(5);  // Set road speed limit
        
        // Use TestVehicle instead of Car to configure direction
        TestVehicle testVehicle = new TestVehicle(mockRoad);
        testVehicle.setDirections(Direction.SOUTH, Direction.SOUTH);  // Vehicle moves southward
        testVehicle.setPath(mockPath);
        
        // Change road to set speed limit and position
        testVehicle.changeRoad(mockRoad);
        
        // Test 1: Speed less than distance
        testVehicle.accelerate(5);  // Speed: 5 units/s, Distance: 20 units
        assertTrue(testVehicle.roll(), "Vehicle should be able to roll");
        assertEquals(100.0, testVehicle.getX(), 0.01, "X position should not change");
        assertEquals(95.0, testVehicle.getY(), 0.01, "Y position should decrease by 5 when moving south");
        
        // Test 2: Speed greater than distance
        testVehicle.changeRoad(mockRoad);  // Reset position to (100, 100)
        when(mockRoad.getMaxSpeed()).thenReturn(30);  // Set road speed limit
        testVehicle.accelerate(30);  // Speed: 30 units/s, Distance: 20 units
        assertTrue(testVehicle.roll(), "Vehicle should be able to roll");
        assertEquals(100.0, testVehicle.getX(), 0.01, "X position should not change");
        assertEquals(80.0, testVehicle.getY(), 0.01, "Y position should match stop point");
        assertEquals(0.0, testVehicle.getSpeed(), 0.01, "Vehicle should stop at destination");
        
        // Test 3: Follow mode
        testVehicle.changeRoad(mockRoad);  // Reset position to (100, 100)
        when(mockPath.isEndOfPath(anyDouble(), anyDouble())).thenReturn(false);
        TestVehicle leadVehicle = new TestVehicle(mockRoad);
        when(mockRoad.getMaxSpeed()).thenReturn(10);  // Set road speed limit
        leadVehicle.accelerate(10);  // Lead vehicle speed: 10 units/s
        testVehicle.setFollowVehicles(leadVehicle, mockPath);
        assertTrue(testVehicle.roll(), "Vehicle should be able to roll in follow mode");
        assertEquals(100.0, testVehicle.getX(), 0.01, "X position should not change");
        assertEquals(90.0, testVehicle.getY(), 0.01, "Y position should decrease by 10 when moving south");
    }

    @Test
    public void testDistanceCalculations() {
        // Configure mock for both vehicles
        Road otherMockRoad = mock(Road.class);
        when(otherMockRoad.getStartIntersection()).thenReturn(startIntersection);
        when(otherMockRoad.getEndIntersection()).thenReturn(endIntersection);
        
        Vehicles otherCar = new Car(otherMockRoad);
        otherCar.changeRoad(otherMockRoad);
        
        // Test distance to another vehicle
        double distance = testCar.distanceTo(otherCar);
        assertTrue(distance >= 0, "Distance between vehicles should be positive");
        
        // Test distance to stop intersection
        double distanceToStop = testCar.distanceToStopIntersection();
        assertTrue(distanceToStop >= 0, "Distance to intersection should be positive");
    }

    @Test
    public void testDirectionAndTurning() {
        // Test straight movement
        TestVehicle testVehicle = new TestVehicle(mockRoad);
        testVehicle.setDirections(Direction.NORTH, Direction.NORTH);
        
        assertTrue(testVehicle.isGoingStraight(), "Vehicle should be going straight");
        assertFalse(testVehicle.TurnLeft(), "Vehicle should not be turning left");
        
        // Test left turn
        testVehicle.setDirections(Direction.NORTH, Direction.WEST);
        assertTrue(testVehicle.TurnLeft(), "Vehicle should be turning left");
        assertFalse(testVehicle.isGoingStraight(), "Vehicle should not be going straight");
    }

    @Test
    public void testVehiclePriority() {
        // Test ambulance priority
        assertTrue(testAmbulance.AmbulanceVehicle(), "Ambulance should have priority");
        assertFalse(testCar.AmbulanceVehicle(), "Car should not have priority");
        
        // Test coming from right
        TestVehicle testVehicle1 = new TestVehicle(mockRoad);
        TestVehicle testVehicle2 = new TestVehicle(mockRoad);
        
        testVehicle1.setDirections(Direction.NORTH, Direction.NORTH);
        testVehicle2.setDirections(Direction.WEST, Direction.WEST);
        
        assertTrue(testVehicle1.isComingFromRight(testVehicle2), "Vehicle should be coming from the right");
    }

    @Test
    public void testChangeRoad() {
        testCar.changeRoad(mockRoad);
        assertSame(mockRoad, testCar.getCurrentRoad(), "Current road should be the new road");
        assertEquals(startIntersection.getX(), testCar.getX(), 0.01, "X position should match intersection");
        assertEquals(startIntersection.getY(), testCar.getY(), 0.01, "Y position should match intersection");
    }
    
    // Helper class for testing protected fields
    private class TestVehicle extends Vehicles {
        public TestVehicle(Road road) {
            super();
            this.currentRoad = road;
        }
        
        public void setDirections(Direction current, Direction turn) {
            this.currentDirection = current;
            this.turnDirection = turn;
        }
        
        @Override
        public void accelerate(double speedTarget) {
            speed = speedTarget;
            System.out.println("TestVehicle accélère à " + speed + " unités/s");
        }

        @Override
        protected void move(double speed) {
            System.out.println("TestVehicle en mouvement - Position actuelle: (" + x + "," + y + ")");
            super.move(speed);
        }
    }
}
