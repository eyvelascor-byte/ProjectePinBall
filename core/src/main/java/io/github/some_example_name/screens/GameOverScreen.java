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

public class GameOverScreen implements Screen {
    private static final float WIDTH = 9f;
    private static final float HEIGHT = 18f;

    private final Main game;
    private final int score;
    private final int highScore;

    private OrthographicCamera camera;
    private Viewport viewport;
    private Viewport bgViewport;
    private SpriteBatch batch;
    private ShapeRenderer shapeRenderer;
    private BitmapFont font;
    private GlyphLayout layout;

    private boolean disposed = false;

    public GameOverScreen(Main game, int score, int highScore) {
        this.game = game;
        this.score = score;
        this.highScore = highScore;

        camera = new OrthographicCamera();
        viewport = new FitViewport(WIDTH, HEIGHT, camera);
        bgViewport = new StretchViewport(WIDTH, HEIGHT, camera);

        viewport.apply(true);
        camera.position.set(WIDTH / 2f, HEIGHT / 2f, 0);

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
        if (disposed) return;

        if (Gdx.input.justTouched()) {
            game.setScreen(new MenuScreen(game));
            return;
        }

        Gdx.gl.glClearColor(0, 0, 0, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        camera.update();

        bgViewport.apply();
        batch.setProjectionMatrix(bgViewport.getCamera().combined);
        batch.begin();
        batch.draw(game.getBackgroundTexture(), 0, 0, WIDTH, HEIGHT);
        batch.end();

        Gdx.gl.glEnable(GL20.GL_BLEND);
        shapeRenderer.setProjectionMatrix(bgViewport.getCamera().combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(0, 0, 0, 0.6f);
        shapeRenderer.rect(0, 0, WIDTH, HEIGHT);
        shapeRenderer.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);

        viewport.apply();
        batch.setProjectionMatrix(viewport.getCamera().combined);
        batch.begin();
        drawCentered("GAME OVER", HEIGHT - 4f, 0.08f, Color.RED);
        drawCentered("PUNTOS: " + score, HEIGHT - 7f, 0.05f, Color.WHITE);

        if (score >= highScore && score > 0) {
            drawCentered("NUEVO RECORD!", HEIGHT - 9f, 0.05f, Color.GOLD);
        } else {
            drawCentered("RECORD: " + highScore, HEIGHT - 9f, 0.05f, Color.GRAY);
        }

        drawCentered("[ TOCAR PARA VOLVER ]", 5f, 0.05f, Color.GREEN);
        batch.end();
    }

    @Override
    public void resize(int width, int height) {
        if (disposed) return;
        viewport.update(width, height, true);
        bgViewport.update(width, height, true);
    }

    @Override public void show() {}
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {
        dispose();
    }

    @Override
    public void dispose() {
        if (disposed) return;
        disposed = true;
        batch.dispose();
        shapeRenderer.dispose();
        font.dispose();
    }
}
