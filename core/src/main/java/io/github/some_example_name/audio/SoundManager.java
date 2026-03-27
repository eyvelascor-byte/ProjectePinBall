package io.github.some_example_name.audio;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.utils.Disposable;
import java.util.HashMap;

import io.github.some_example_name.entities.Bumper;

public class SoundManager implements Disposable {
    private final HashMap<String, Sound> sounds = new HashMap<>();
    private final float masterVolume = 0.2f;

    public SoundManager() {
        load("flipper", "golpetazo.mp3");
        load("bumper", "cling.mp3");
    }

    private void load(String name, String path) {
        try {
            if (Gdx.files.internal(path).exists()) {
                sounds.put(name, Gdx.audio.newSound(Gdx.files.internal(path)));
            }
        } catch (Exception ignored) {}
    }

    public void play(String name) {
        Sound s = sounds.get(name);
        if (s != null) s.play(masterVolume);
    }

    public void play(String name, float pitch) {
        Sound s = sounds.get(name);
        if (s != null) s.play(masterVolume, pitch, 0);
    }

    public void playBumper(Bumper.Type type) {
        float pitch = 1.0f;
        if (type == Bumper.Type.SUPER) pitch = 1.2f;
        else if (type == Bumper.Type.POP) pitch = 1.1f;
        play("bumper", pitch);
    }

    public void playFlipper() {
        play("flipper");
    }

    @Override
    public void dispose() {
        for (Sound s : sounds.values()) s.dispose();
    }
}
