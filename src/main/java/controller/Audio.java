package controller;

import java.io.File;
import java.io.IOException;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;


/**
 * The Audio class provides audio playback functionality: playing, stopping, looping, and adjusting volume of a sound
 */
public class Audio {
    private Clip clip;
    private FloatControl volumeControl;


    /**
     * Loads an audio file from the String path
     *
     * @param path the path to the audio file (wav format)
     */
    public Audio(String path) {
        try {
            AudioInputStream audioInput = AudioSystem.getAudioInputStream(new File(path));
            clip = AudioSystem.getClip();
            clip.open(audioInput);
            volumeControl = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
        } catch (UnsupportedAudioFileException | IOException | LineUnavailableException e) {
            e.printStackTrace();
        }
    }


    /**
     * Plays the loaded audio
     *
     * @param loop if loop == true the audio will loop continuously
     */
    public void play(boolean loop) {
        if (clip != null) {
            clip.setFramePosition(0);
            clip.start();
            if (loop) clip.loop(Clip.LOOP_CONTINUOUSLY);
        }
    }

    /**
     * Stops the audio
     */
    public void stop() {
        if (clip != null) clip.stop();
    }


    /**
     * Sets the volume of the audio
     *
     * @param value a float between 0.0 (minimum volume) and 1.0 (maximum volume)
     */
    public void setVolume(float value) {
        if (volumeControl != null) {
            float min = volumeControl.getMinimum();
            float max = volumeControl.getMaximum();
            volumeControl.setValue(min + (max - min) * value);
        }
    }

}
