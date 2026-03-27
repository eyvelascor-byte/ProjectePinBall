package io.github.some_example_name.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.physics.box2d.Body;
import com.badlogic.gdx.physics.box2d.BodyDef;
import com.badlogic.gdx.physics.box2d.Contact;
import com.badlogic.gdx.physics.box2d.ContactImpulse;
import com.badlogic.gdx.physics.box2d.ContactListener;
import com.badlogic.gdx.physics.box2d.EdgeShape;
import com.badlogic.gdx.physics.box2d.FixtureDef;
import com.badlogic.gdx.physics.box2d.Manifold;
import com.badlogic.gdx.physics.box2d.World;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.StretchViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

import io.github.some_example_name.Main;
import io.github.some_example_name.audio.SoundManager;
import io.github.some_example_name.entities.Ball;
import io.github.some_example_name.entities.Bumper;
import io.github.some_example_name.entities.Flipper;

public class GameScreen implements Screen {

    private static final float WIDTH = 9f;
    private static final float HEIGHT = 18f;

    private final Main game;
    private final OrthographicCamera camera;
    private final Viewport viewport;   // Para el juego (proporcional)
    private final Viewport bgViewport; // Para el fondo (completo)
    private final World world;

    private final SpriteBatch batch;
    private final ShapeRenderer shapeRenderer;
    private final BitmapFont font;

    private final Ball ball;
    private final Texture ballSpriteSheet;

    private final Flipper leftFlipper;
    private final Flipper rightFlipper;
    private final Array<Bumper> bumpers = new Array<>();

    private int score = 0;
    private int lives = 3;
    private boolean ballLaunched = false;
    private final SoundManager soundManager;

    public GameScreen(Main game) {
        this.game = game;

        camera = new OrthographicCamera();
        viewport = new FitViewport(WIDTH, HEIGHT, camera);
        bgViewport = new StretchViewport(WIDTH, HEIGHT, camera);

        viewport.apply(true);
        camera.position.set(WIDTH / 2f, HEIGHT / 2f, 0);

        batch = new SpriteBatch();
        shapeRenderer = new ShapeRenderer();
        font = new BitmapFont();
        font.setUseIntegerPositions(false);
        font.getData().setScale(0.04f);

        ballSpriteSheet = new Texture("asteroid1.png");
        soundManager = new SoundManager();

        // Gravedad
        world = new World(new Vector2(0, -12f), true);
        world.setContactListener(new ContactListener() {
            @Override
            public void beginContact(Contact contact) {
                Object a = contact.getFixtureA().getUserData();
                Object b = contact.getFixtureB().getUserData();

                Bumper bumper = null;
                if (a instanceof Bumper) bumper = (Bumper)a;
                else if (b instanceof Bumper) bumper = (Bumper)b;

                if (bumper != null) {
                    bumper.hit();
                    score += bumper.getPoints();
                    ball.flash();
                    ball.applyRandomBounce(2f, 4f);
                    soundManager.playBumper(bumper.getType());
                }
            }

            @Override public void endContact(Contact contact) {}
            @Override public void preSolve(Contact contact, Manifold oldManifold) {}
            @Override public void postSolve(Contact contact, ContactImpulse impulse) {}
        });

        createWalls();
        createBumpers();

        float flipperY = 3.8f;
        float pivotOffset = 2.0f;
        leftFlipper = new Flipper(world, pivotOffset, flipperY, true);
        rightFlipper = new Flipper(world, WIDTH - pivotOffset, flipperY, false);

        ball = new Ball(world, WIDTH/2f, HEIGHT - 2f);
        ball.loadSpriteSheet(ballSpriteSheet, 7, 7);
    }

    private void createWalls() {
        float offset = 0.2f;
        createWall(offset, 1f, offset, HEIGHT - offset);
        createWall(WIDTH - offset, 1f, WIDTH - offset, HEIGHT - offset);
        createWall(offset, HEIGHT - offset, WIDTH - offset, HEIGHT - offset);
        createWall(offset, 7f, 2.0f, 3.8f);
        createWall(WIDTH - offset, 7f, WIDTH - 2.0f, 3.8f);
        createWall(0, 0, WIDTH, 0);
    }

    private void createWall(float x1, float y1, float x2, float y2) {
        BodyDef def = new BodyDef();
        def.type = BodyDef.BodyType.StaticBody;
        Body body = world.createBody(def);
        EdgeShape edge = new EdgeShape();
        edge.set(x1, y1, x2, y2);
        FixtureDef fd = new FixtureDef();
        fd.shape = edge;
        fd.restitution = 0.8f;
        fd.friction = 0.1f;
        body.createFixture(fd);
        edge.dispose();
    }

    private void createBumpers() {//funcion para que en caso de querer añadir mas sea sencillo
        float midY = HEIGHT / 2f;
        bumpers.add(new Bumper(world, WIDTH/2f, midY + 4f, Bumper.Type.SUPER));
        bumpers.add(new Bumper(world, 2f, midY + 1f, Bumper.Type.POP));
        bumpers.add(new Bumper(world, WIDTH - 2f, midY + 1f, Bumper.Type.POP));
        bumpers.add(new Bumper(world, WIDTH/2f, midY - 1.5f, Bumper.Type.STANDARD));
    }

    @Override
    public void render(float delta) {
        update(delta);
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
        renderWalls();
        renderBumpers();
        renderFlippers();
        renderBall();
        renderUI();
    }

    private void update(float delta) {
        handleInput();
        world.step(1f/60f, 6, 2);
        ball.update(delta);
        for (Bumper b : bumpers) b.update(delta);

        if (ball != null && ball.getPosition().y < 0.5f) {
            lives--;
            if (lives <= 0) {
                game.setScreen(new GameOverScreen(game, score, score));
                return;
            }
            ball.respawn(WIDTH/2f, HEIGHT - 2f);
            ballLaunched = false;
        }
    }

    private void handleInput() {
        boolean leftPressed = false;
        boolean rightPressed = false;

        if (Gdx.input.isKeyPressed(com.badlogic.gdx.Input.Keys.LEFT)) leftPressed = true;
        if (Gdx.input.isKeyPressed(com.badlogic.gdx.Input.Keys.RIGHT)) rightPressed = true;

        for (int i = 0; i < 5; i++) {
            if (!Gdx.input.isTouched(i)) continue;
            Vector3 pos = viewport.unproject(new Vector3(Gdx.input.getX(i), Gdx.input.getY(i), 0));
            if (pos.x < WIDTH / 2f) leftPressed = true;
            else rightPressed = true;
        }

        if (leftFlipper.setPressed(leftPressed)) soundManager.playFlipper();
        if (rightFlipper.setPressed(rightPressed)) soundManager.playFlipper();

        if (!ballLaunched && Gdx.input.justTouched()) ballLaunched = true;
    }

    private void renderWalls() {
        shapeRenderer.setProjectionMatrix(viewport.getCamera().combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        shapeRenderer.setColor(Color.CYAN);
        float offset = 0.2f;
        shapeRenderer.line(offset, 1f, offset, HEIGHT - offset);
        shapeRenderer.line(WIDTH - offset, 1f, WIDTH - offset, HEIGHT - offset);
        shapeRenderer.line(offset, HEIGHT - offset, WIDTH - offset, HEIGHT - offset);
        shapeRenderer.line(offset, 7f, 2.0f, 3.8f);
        shapeRenderer.line(WIDTH - offset, 7f, WIDTH - 2.0f, 3.8f);
        shapeRenderer.setColor(Color.RED);
        shapeRenderer.line(0, 0.1f, WIDTH, 0.1f);
        shapeRenderer.end();
    }

    private void renderBumpers() {
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        for (Bumper b : bumpers) {
            Vector2 pos = b.getBody().getPosition();
            float r = b.getRadius() * b.getPulseScale();
            shapeRenderer.setColor(b.getCurrentColor());
            shapeRenderer.circle(pos.x, pos.y, r, 30);
        }
        shapeRenderer.end();
    }

    private void renderFlippers() {
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(Color.ORANGE);
        renderFlipper(leftFlipper);
        renderFlipper(rightFlipper);
        shapeRenderer.end();
    }

    private void renderFlipper(Flipper f) {
        Body body = f.getBody();
        float angle = body.getAngle() * 57.29578f;
        float halfW = Flipper.WIDTH * 0.5f;
        float halfH = Flipper.HEIGHT * 0.5f;
        Vector2 pivot = body.getWorldPoint(new Vector2(f.isLeft() ? -halfW : halfW, 0));
        if (f.isLeft()) {
            shapeRenderer.rect(pivot.x, pivot.y - halfH, 0, halfH, Flipper.WIDTH, Flipper.HEIGHT, 1f, 1f, angle);
        } else {
            shapeRenderer.rect(pivot.x - Flipper.WIDTH, pivot.y - halfH, Flipper.WIDTH, halfH, Flipper.WIDTH, Flipper.HEIGHT, 1f, 1f, angle);
        }
    }

    private void renderBall() {//caso imagen nanau
        batch.begin();
        if (ball.isFlashing()) {
            batch.setColor(Color.YELLOW);
        } else {
            batch.setColor(Color.WHITE);
        }
        ball.draw(batch);
        batch.setColor(Color.WHITE);
        batch.end();
    }

    private void renderUI() {
        batch.begin();
        font.setColor(Color.GOLD);
        font.draw(batch, "PUNTOS: " + score, 0.5f, HEIGHT - 0.5f);
        font.draw(batch, "BOLAS: " + lives, WIDTH - 3f, HEIGHT - 0.5f);
        batch.end();
    }

    @Override public void show() {}
    @Override public void resize(int width, int height) {
        viewport.update(width, height, true);
        bgViewport.update(width, height, true);
    }
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}

    @Override
    public void dispose() {
        world.dispose();
        batch.dispose();
        shapeRenderer.dispose();
        font.dispose();
        ballSpriteSheet.dispose();
        ball.dispose();
        soundManager.dispose();
    }
}
