package com.jade;

import org.lwjgl.BufferUtils;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.UnsupportedAudioFileException;
import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;

import static org.lwjgl.openal.AL10.*;
import static org.lwjgl.system.MemoryStack.*;

public class Sound {
    private int bufferPointer;
    private int sourcePointer;
    private IntBuffer sourceState = stackMallocInt(1);

    private boolean isPlaying = false;

    public Sound(String filepath, boolean loops) {
        bufferPointer = alGenBuffers();
        load(filepath);

        // Generate the source pointer to play the sound
        sourcePointer = alGenSources();

        //Assign our buffer to the source
        alSourcei(sourcePointer, AL_BUFFER, bufferPointer);
        alSourcei(sourcePointer, AL_LOOPING, loops ? 1 : 0);
        alSourcei(sourcePointer, AL_POSITION, 0);
    }

    /** Reads a 16-bit mono or stereo WAV file into this sound's buffer. */
    private void load(String filepath) {
        try (AudioInputStream stream = AudioSystem.getAudioInputStream(new File(filepath))) {
            AudioFormat audio = stream.getFormat();
            byte[] bytes = stream.readAllBytes();
            ByteBuffer data = BufferUtils.createByteBuffer(bytes.length);
            data.put(bytes).flip();
            int format = audio.getChannels() == 1 ? AL_FORMAT_MONO16 : AL_FORMAT_STEREO16;
            alBufferData(bufferPointer, format, data, (int) audio.getSampleRate());
        } catch (IOException | UnsupportedAudioFileException e) {
            System.err.println("Could not load sound " + filepath + ": " + e.getMessage());
        }
    }

    public void delete() {
        alDeleteBuffers(bufferPointer);
    }

    public void play() {
        int state = alGetSourcei(sourcePointer, AL_SOURCE_STATE);
        if (state == AL_STOPPED) {
            isPlaying = false;
            alSourcei(sourcePointer, AL_POSITION, 0);
        }

        if (!isPlaying) {
            alSourcePlay(sourcePointer);
            isPlaying = true;
        }
    }

    public void stop() {
        if (isPlaying) {
            alSourceStop(sourcePointer);
            isPlaying = false;
        }
    }
}
