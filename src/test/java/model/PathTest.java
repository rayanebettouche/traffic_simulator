package model;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

public class PathTest {
    private Path path;
    private Point startPoint;
    private Point stopPoint;
    private List<Road> roads;

    @BeforeEach
    public void setUp() {
        startPoint = mock(Point.class);
        stopPoint = mock(Point.class);
        roads = Arrays.asList(mock(Road.class), mock(Road.class));
        path = new Path(startPoint, stopPoint, roads);
    }

    @Test
    public void testGetStartPoint() {
        assertEquals(startPoint, path.getStartPoint());
    }

    @Test
    public void testGetStopPoint() {
        assertEquals(stopPoint, path.getStopPoint());
    }

    @Test
    public void testGetPath() {
        assertEquals(roads, path.getPath());
    }

    @Test
    public void testNextPath() {
        path.setActualPathIndex(0);
        path.nextPath();
        assertEquals(1, path.getActualPathIndex());
    }

    @Test
    public void testIsEndOfPath() {
        path.setActualPathIndex(1); // Set to the last index
        when(stopPoint.getX()).thenReturn(5.0);
        when(stopPoint.getY()).thenReturn(5.0);
        assertTrue(path.isEndOfPath(5.0, 5.0));
    }

    @Test
    public void testGetActualRoad() {
        path.setActualPathIndex(0);
        assertEquals(roads.get(0), path.getActualRoad());
    }

    @Test
    public void testGetNextRoad() {
        path.setActualPathIndex(0);
        assertEquals(roads.get(1), path.getNextRoad());
    }
}
