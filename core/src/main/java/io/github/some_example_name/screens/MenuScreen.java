package io.github.some_example_name.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.StretchViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

import io.github.some_example_name.Main;

public class MenuScreen implements Screen {
    private static final float WIDTH = 9f;
    private static final float HEIGHT = 18f;

    private final Main game;
    private final OrthographicCamera camera;
    private final Viewport viewport;
    private final Viewport bgViewport; // fondo neon
    private final SpriteBatch batch;
    private final ShapeRenderer shapeRenderer;
    private final BitmapFont font;
    private final GlyphLayout layout;

    public MenuScreen(Main game) {
        this.game = game;

        camera = new OrthographicCamera();
        viewport = new FitViewport(WIDTH, HEIGHT, camera);
        bgViewport = new StretchViewport(WIDTH, HEIGHT, camera);

        batch = new SpriteBatch();
        shapeRenderer = new ShapeRenderer();
        font = new BitmapFont();
        font.setUseIntegerPositions(false);
        layout = new GlyphLayout();
    }

    private void drawCentered(String text, float y, float scale, Color color) {
        font.getData().setScale(scale);
        font.setColor(color);
        layout.setText(font, text);
        font.draw(batch, text, (WIDTH - layout.width) / 2f, y);
    }

    @Override
    public void render(float delta) {
        if (Gdx.input.justTouched()) {
            game.setScreen(new GameScreen(game));
            return;
        }

        Gdx.gl.glClearColor(0, 0, 0, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        //dibujar Fondo que ocupe toda la pantalla (StretchViewport)
        bgViewport.apply();
        batch.setProjectionMatrix(bgViewport.getCamera().combined);
        batch.begin();
        batch.draw(game.getBackgroundTexture(), 0, 0, WIDTH, HEIGHT);
        batch.end();


        Gdx.gl.glEnable(GL20.GL_BLEND);//se ve myu doloroso a la vista sin filtro
        shapeRenderer.setProjectionMatrix(bgViewport.getCamera().combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(0, 0, 0, 0.6f);
        shapeRenderer.rect(0, 0, WIDTH, HEIGHT);
        shapeRenderer.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);

        // dibujar Texto proporcioanlmente
        viewport.apply();
        batch.setProjectionMatrix(viewport.getCamera().combined);
        batch.begin();
        drawCentered("PINBALL", HEIGHT - 4f, 0.08f, Color.GOLD);
        drawCentered("Yurena Velasco", HEIGHT - 5.5f, 0.045f, Color.WHITE);

        drawCentered("[ TOCAR PARA JUGAR ]", 6f, 0.055f, Color.GREEN);
        batch.end();
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
        bgViewport.update(width, height, true);
    }

    @Override public void show() {}
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}

    @Override
    public void dispose() {
        batch.dispose();
        shapeRenderer.dispose();
        font.dispose();
    }
}
