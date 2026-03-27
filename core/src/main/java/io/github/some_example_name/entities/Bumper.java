package io.github.some_example_name.entities;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.physics.box2d.Body;
import com.badlogic.gdx.physics.box2d.BodyDef;
import com.badlogic.gdx.physics.box2d.CircleShape;
import com.badlogic.gdx.physics.box2d.Fixture;
import com.badlogic.gdx.physics.box2d.FixtureDef;
import com.badlogic.gdx.physics.box2d.World;

public class Bumper {
    // Tamaños varios para diferentes tipos de bumpers :9
    public static final float RADIUS_SMALL = 0.25f;
    public static final float RADIUS_MEDIUM = 0.4f;
    public static final float RADIUS_LARGE = 0.65f;

    public enum Type {
        STANDARD(100, Color.RED, RADIUS_MEDIUM, 1.0f),
        SUPER(300, Color.GOLD, RADIUS_LARGE, 1.2f),
        POP(200, Color.MAGENTA, RADIUS_MEDIUM, 1.4f);

        public final int points;
        public final Color color;
        public final float radius;
        public final float restitution;

        Type(int points, Color color, float radius, float restitution) {
            this.points = points;
            this.color = color;
            this.radius = radius;
            this.restitution = restitution;
        }
    }

    private final Body body;
    private final Type type;
    private float pulse = 0f;

    public Bumper(World world, float x, float y, Type type) {
        this.type = type;

        BodyDef bodyDef = new BodyDef();
        bodyDef.type = BodyDef.BodyType.StaticBody;
        bodyDef.position.set(x, y);
        body = world.createBody(bodyDef);

        CircleShape shape = new CircleShape();
        shape.setRadius(type.radius);

        FixtureDef fixtureDef = new FixtureDef();
        fixtureDef.shape = shape;
        fixtureDef.restitution = type.restitution;
        fixtureDef.friction = 0.2f;

        Fixture fixture = body.createFixture(fixtureDef);
        fixture.setUserData(this);

        shape.dispose();
    }

    public void hit() {
        pulse = 1.0f;
    }

    public void update(float delta) {
        if (pulse > 0) pulse -= delta * 4f;
        if (pulse < 0) pulse = 0;
    }

    public int getPoints() {
        return type.points;
    }

    public Color getCurrentColor() {
        if (pulse > 0) {
            return Color.WHITE.cpy().lerp(type.color, 0.5f);
        }
        return type.color;
    }

    public float getPulseScale() {
        return 1f + pulse * 0.3f;
    }

    public Type getType() {
        return type;
    }

    public Body getBody() {
        return body;
    }

    public float getRadius() {
        return type.radius;
    }
}
