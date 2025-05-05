package controller;

import java.io.File;
import java.io.IOException;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import javax.sound.sampled.UnsupportedAudioFileException;


/**
 * The Audio class provides audio playback functionality: playing, stopping, looping, and adjusting volume of a sound
 */
public class Audio {
    private static Clip clickSound;
    private static Clip trafficAudio;

    /**
     * Sets the volume of the audio clip if the control is available
     * 
     * @param clip The clip whose volume needs to be adjusted
     */
    private static void setVolumeControl(Clip clip) {
        // Check if the clip has a volume control
        if (clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
            FloatControl volumeControl = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
            // Set the volume to a default value
            volumeControl.setValue(-10.0f);  // Set volume to -10 dB 
        } else {
            System.out.println("No volume control available for this clip");
        }
    }

    /**
     * Sets the volume of the clip using a scale between 0.0 (min) and 1.0 (max)
     * 
     * @param clip The clip to adjust the volume for
     * @param value A float value between 0.0 (minimum volume) and 1.0 (maximum volume)
     */
    public static void setVolume(Clip clip, float value) {
        if (clip != null && clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
            FloatControl volumeControl = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
            // Calculate the volume in dB
            float min = volumeControl.getMinimum();
            float max = volumeControl.getMaximum();
            float volume = min + (max - min) * value;  // Scale the value between min and max
            volumeControl.setValue(volume);
        }
    }

    /**
     * Gets a compatible audio input stream to ensure proper playback
     * This method ensures that the audio files are compatible with the PCM format
     *
     * @param file The audio file to convert
     * @return A compatible AudioInputStream for playback
     * @throws UnsupportedAudioFileException If the audio file format is not supported
     * @throws IOException If an I/O error occurs
     */
    public static AudioInputStream getCompatibleAudioInputStream(File file) throws UnsupportedAudioFileException, IOException {
        AudioInputStream audioInputStream = AudioSystem.getAudioInputStream(file);
        AudioFormat baseFormat = audioInputStream.getFormat();
        AudioFormat decodedFormat = new AudioFormat(
            AudioFormat.Encoding.PCM_SIGNED,
            baseFormat.getSampleRate(),
            16,  // bits per sample
            baseFormat.getChannels(),
            baseFormat.getChannels() * 2,
            baseFormat.getSampleRate(),
            false  // Big Endian = false (bit storage order)
        );
        return AudioSystem.getAudioInputStream(decodedFormat, audioInputStream);
    }

    /**
     * Initializes the audio clips for different game events
     */
    public static void init() {
        try {
            // Load click sound with PCM conversion
            File clickFile = new File(Audio.class.getResource("/click.wav").toURI());
            AudioInputStream clickAudioStream = getCompatibleAudioInputStream(clickFile);
            clickSound = AudioSystem.getClip();
            clickSound.open(clickAudioStream);
            setVolumeControl(clickSound);

            // Load traffic audio with PCM conversion
            File trafficFile = new File(Audio.class.getResource("/traffic.wav").toURI());
            AudioInputStream trafficAudioStream = getCompatibleAudioInputStream(trafficFile);
            trafficAudio = AudioSystem.getClip();
            trafficAudio.open(trafficAudioStream);
            setVolumeControl(trafficAudio);
            

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Plays the click sound
     */
    public static void playClickSound() {
        if (clickSound != null) {
            clickSound.setFramePosition(0);  // Reset to start
            clickSound.start();  // Play the sound
        }
    }

    /**
     * Plays the traffic background audio once
     */
    public static void playTrafficAudio(){
        if (trafficAudio != null){
            trafficAudio.setFramePosition(0);
            trafficAudio.start();
        }
    }

   /**
     * Stops the traffic sound if it is currently playing
     */
    public static void stopTrafficAudio() {
        if (trafficAudio != null && trafficAudio.isRunning()) {
            trafficAudio.stop();
            trafficAudio.setFramePosition(0); // Reset to start
        }
    }

    /**
     * Plays the traffic sound in continuous loop
     */
    public static void loopTrafficAudio() {
        if (trafficAudio != null) {
            trafficAudio.setFramePosition(0); // Reset to beginning
            trafficAudio.loop(Clip.LOOP_CONTINUOUSLY); // Infinite loop
        }
    }

    public static Clip getTrafficAudio() {
        return trafficAudio;
    }

}
