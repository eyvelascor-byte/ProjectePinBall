package io.github.some_example_name;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.graphics.Texture;
import io.github.some_example_name.screens.MenuScreen;

public class Main extends Game {
    private Music backgroundMusic;
    private Texture backgroundTexture;

    @Override
    public void create() {
        // Carga global de musicc
        backgroundMusic = Gdx.audio.newMusic(Gdx.files.internal("music.mp3"));
        backgroundMusic.setLooping(true);
        backgroundMusic.setVolume(0.3f);
        backgroundMusic.play();

        // Carga global de fondo para todas las pantallas
        backgroundTexture = new Texture("pinball.jpg");

        setScreen(new MenuScreen(this));
    }

    public Texture getBackgroundTexture() {
        return backgroundTexture;
    }

    @Override
    public void dispose() {
        super.dispose();
        if (backgroundMusic != null) backgroundMusic.dispose();
        if (backgroundTexture != null) backgroundTexture.dispose();
    }
}
