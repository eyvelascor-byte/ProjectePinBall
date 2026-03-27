package io.github.some_example_name.entities;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Body;
import com.badlogic.gdx.physics.box2d.BodyDef;
import com.badlogic.gdx.physics.box2d.CircleShape;
import com.badlogic.gdx.physics.box2d.Fixture;
import com.badlogic.gdx.physics.box2d.FixtureDef;
import com.badlogic.gdx.physics.box2d.World;
import com.badlogic.gdx.utils.Array;

public class Ball {
    public static final float RADIUS = 0.22f;

    private final Body body;
    private boolean active = true;
    private float flashTime = 0f;

    // Animación
    private Array<TextureRegion> frames;
    private int currentFrame = 0;
    private float animationTimer = 0f;
    private float animationSpeed = 0.1f;
    private float rotation = 0f;

    public Ball(World world, float x, float y) {
        BodyDef bodyDef = new BodyDef();
        bodyDef.type = BodyDef.BodyType.DynamicBody;
        bodyDef.position.set(x, y);
        bodyDef.bullet = true;
        bodyDef.linearDamping = 0.6f;
        bodyDef.angularDamping = 0.8f;
        body = world.createBody(bodyDef);

        CircleShape shape = new CircleShape();
        shape.setRadius(RADIUS);

        FixtureDef fixtureDef = new FixtureDef();
        fixtureDef.shape = shape;
        fixtureDef.density = 1.0f;
        fixtureDef.restitution = 0.4f;
        fixtureDef.friction = 0.4f;

        Fixture fixture = body.createFixture(fixtureDef);
        fixture.setUserData("ball");

        shape.dispose();


        frames = new Array<>();
    }


    public void loadSpriteSheet(Texture spriteSheet, int cols, int rows) {
        frames.clear();

        int frameWidth = spriteSheet.getWidth() / cols;
        int frameHeight = spriteSheet.getHeight() / rows;

        // Extraer cada frame del sprite sheet
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                TextureRegion region = new TextureRegion(
                    spriteSheet,
                    col * frameWidth,
                    row * frameHeight,
                    frameWidth,
                    frameHeight
                );
                frames.add(region);
            }
        }
    }



    public void applyRandomBounce(float minForce, float maxForce) {

        float angleVariation = (float)(Math.random() * Math.PI/4 - Math.PI/8);
        float force = minForce + (float)Math.random() * (maxForce - minForce);

        float impulseX = (float)Math.cos(angleVariation) * force;
        float impulseY = (float)Math.sin(angleVariation) * force * 0.3f;

        if (Math.random() > 0.5f) impulseX = -impulseX;

        body.applyLinearImpulse(impulseX, impulseY,
            body.getWorldCenter().x, body.getWorldCenter().y, true);
    }

    public void update(float delta) {
        if (flashTime > 0) flashTime -= delta;

        // Limitar velocidad aunq en verdad nunca llega pero cuando no tenia la aletoriaridad de rebote pues estaba loco
        Vector2 vel = body.getLinearVelocity();
        float maxSpeed = 40f;
        if (vel.len() > maxSpeed) {
            vel.nor().scl(maxSpeed);
            body.setLinearVelocity(vel);
        }

        // Evitar atascamiento vertical
        if (Math.abs(vel.x) < 0.3f && Math.abs(vel.y) > 1f) {
            body.applyForce(Math.random() > 0.5f ? 2f : -2f, 0,
                body.getWorldCenter().x, body.getWorldCenter().y, true);
        }

        // Animación basada en velocidad
        float speed = vel.len();
        if (speed > 0.5f && frames.size > 0) {
            // Más rápido = animación más rápida
            animationSpeed = 0.2f / (speed * 0.5f + 0.5f);
            animationTimer += delta;
            if (animationTimer >= animationSpeed) {
                animationTimer = 0f;
                currentFrame = (currentFrame + 1) % frames.size;
            }
            // Rotar en dirección del movimiento
            rotation = (float)Math.toDegrees(Math.atan2(vel.y, vel.x)) - 90f;
        }
    }

    public void draw(SpriteBatch batch) {
        if (frames.size == 0) return;
        draw(batch, frames.get(currentFrame));
    }

    public void draw(SpriteBatch batch, TextureRegion region) {
        Vector2 pos = body.getPosition();
        float size = RADIUS * 5.5f;

        batch.draw(region,
            pos.x - size/2, pos.y - size/2, // posición
            size/2, size/2,                 // origen rotación (centro)
            size, size,                     // tamaño
            1f, 1f,                         // escala
            rotation,                       // rotación
            false);                         // flip
    }

    public void flash() {
        flashTime = 0.15f;
    }

    public boolean isFlashing() {
        return flashTime > 0;
    }



    public void respawn(float x, float y) {
        body.setLinearVelocity(0f, 0f);
        body.setAngularVelocity(0f);
        body.setTransform(x, y, 0f);
        active = true;
        body.setActive(true);
        currentFrame = 0;
        animationTimer = 0f;
        rotation = 0f;
    }


    public Vector2 getPosition() {
        return body.getPosition();
    }


    public void dispose() {
        frames.clear();
    }
}
