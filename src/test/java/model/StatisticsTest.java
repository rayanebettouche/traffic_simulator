package model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class StatisticsTest {
    
    private Statistics statistics;

    @BeforeEach
    public void setUp() {
        statistics = new Statistics(); // Initialize your Statistics class
    }

    @Test
    public void testAddTravelDistance() {
        statistics.addTravelDistance(100.0);
        assertEquals(100.0, statistics.getTotalTravelDistance());
    }

    @Test
    public void testAddTravelTime() {
        statistics.addTravelTime(50.0);
        assertEquals(50.0, statistics.getTotalTravelTime());
    }

    @Test
    public void testAddFuelConsumption() {
        statistics.addFuelConsumption(10.0);
        assertEquals(10.0, statistics.getTotalFuelConsumption());
    }

    @Test
    public void testAddWaitingTime() {
        statistics.addWaitingTime(30.0);
        assertEquals(30.0, statistics.getAverageWaitingTime());
    }

    @Test
    public void testGetAverageWaitingTime_NoVehicles() {
        assertEquals(0.0, statistics.getAverageWaitingTime());
    }
}
