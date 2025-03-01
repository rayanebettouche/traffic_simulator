package model;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class PointTest {
    private Point point;
    
    @Mock
    private Road road;
    
    @Mock
    private Intersection startIntersection;
    
    @Mock
    private Intersection endIntersection;
    
    @BeforeEach
    void setUp() {
        when(road.getStartIntersection()).thenReturn(startIntersection);
        when(road.getEndIntersection()).thenReturn(endIntersection);
        when(startIntersection.getX()).thenReturn(0);
        when(startIntersection.getY()).thenReturn(0);
        when(endIntersection.getX()).thenReturn(100);
        when(endIntersection.getY()).thenReturn(100);
        
        point = new Point(1, 50, 50, road);
    }
    
    @Test
    void testConstructorValidPoint() {
        assertNotNull(point);
        assertEquals(1, point.getId());
        assertEquals(50, point.getX());
        assertEquals(50, point.getY());
        assertEquals(road, point.getRoad());
    }
    
    @Test
    void testConstructorInvalidPoint() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Point(2, 0, 50, road);
        });
    }
    
    @Test
    void testIsOnRoad() {
        assertTrue(point.isOnRoad(50, 50, road));
        
        assertFalse(point.isOnRoad(0, 50, road));
    }
    
    @Test
    void testGetters() {
        assertEquals(1, point.getId());
        assertEquals(50, point.getX());
        assertEquals(50, point.getY());
        assertEquals(road, point.getRoad());
    }
}
