package model;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;


/**
 * Class to start and stop autosaving of the citymap
 * Uses a ScheduledExecutorService to periodically save the current state of the citymap
 */
public class Autosave {
    /**
     * Single-threaded scheduler that handles the periodic autosave
     */
    private static final ScheduledExecutorService schedule = Executors.newSingleThreadScheduledExecutor();

    /**
     * Starts the autosave, it will save the citymap every second
     *
     * @param cityMap the citymap to be saved every second
     */
    public static void startAutoSave(CityMap cityMap) {
        schedule.scheduleAtFixedRate(() -> {
            Save.save(cityMap);
        }, 0, 1, TimeUnit.SECONDS);
        System.out.println("autosaving");
    }

    /**
     * Stops the autosave by shutting down the scheduler
     */
    public static void stopAutoSave() {
        schedule.shutdown();
        System.out.println("stop autosaving");
    }
}