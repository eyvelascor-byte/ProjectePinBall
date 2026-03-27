package io.github.some_example_name.entities;

import com.badlogic.gdx.physics.box2d.Body;
import com.badlogic.gdx.physics.box2d.BodyDef;
import com.badlogic.gdx.physics.box2d.Fixture;
import com.badlogic.gdx.physics.box2d.FixtureDef;
import com.badlogic.gdx.physics.box2d.PolygonShape;
import com.badlogic.gdx.physics.box2d.joints.RevoluteJoint;
import com.badlogic.gdx.physics.box2d.joints.RevoluteJointDef;
import com.badlogic.gdx.physics.box2d.World;

public class Flipper {
    public static final float WIDTH = 2.2f;
    public static final float HEIGHT = 0.4f;
    public static final float ANGLE = 30f; // angulo de inclinacion

    private final Body body;
    private final RevoluteJoint joint;//para anclar
    private final boolean left;
    private boolean wasPressed = false;

    public Flipper(World world, float pivotX, float pivotY, boolean isLeft) {
        this.left = isLeft;

        float angleRad = (float)Math.toRadians(ANGLE);
        float centerX, centerY;
        float initialAngle;

        if (isLeft) {
            initialAngle = -angleRad; // Empieza hacia abajo
            centerX = pivotX + (WIDTH * 0.5f) * (float)Math.cos(initialAngle);
            centerY = pivotY + (WIDTH * 0.5f) * (float)Math.sin(initialAngle);
        } else {
            initialAngle = angleRad;  // Empieza hacia abajo
            centerX = pivotX - (WIDTH * 0.5f) * (float)Math.cos(initialAngle);
            centerY = pivotY - (WIDTH * 0.5f) * (float)Math.sin(initialAngle);
        }

        BodyDef bodyDef = new BodyDef();
        bodyDef.type = BodyDef.BodyType.DynamicBody;
        bodyDef.position.set(centerX, centerY);
        bodyDef.angle = initialAngle;
        body = world.createBody(bodyDef);

        PolygonShape shape = new PolygonShape();
        shape.setAsBox(WIDTH * 0.5f, HEIGHT * 0.5f);

        FixtureDef fixtureDef = new FixtureDef();
        fixtureDef.shape = shape;
        fixtureDef.density = 3.0f;
        fixtureDef.restitution = 0.1f;
        fixtureDef.friction = 0.5f;

        Fixture fixture = body.createFixture(fixtureDef);
        fixture.setUserData("flipper");

        shape.dispose();

        BodyDef anchorDef = new BodyDef();
        anchorDef.type = BodyDef.BodyType.StaticBody;
        anchorDef.position.set(pivotX, pivotY);
        Body anchor = world.createBody(anchorDef);

        RevoluteJointDef jointDef = new RevoluteJointDef();
        jointDef.bodyA = anchor;
        jointDef.bodyB = body;
        jointDef.localAnchorA.set(0, 0);
        jointDef.localAnchorB.set(isLeft ? -WIDTH * 0.5f : WIDTH * 0.5f, 0);
        jointDef.enableLimit = true;
        jointDef.enableMotor = true;
        jointDef.maxMotorTorque = 500f;
//posicionamiento pues diagonal y que pulsafo este --------
        if (isLeft) {
            jointDef.lowerAngle = -angleRad;
            jointDef.upperAngle = 0.05f;
        } else {
            jointDef.lowerAngle = -0.05f;
            jointDef.upperAngle = angleRad;
        }

        joint = (RevoluteJoint) world.createJoint(jointDef);
    }

    public boolean isLeft() {
        return left;
    }

    public boolean setPressed(boolean pressed) {
        boolean justPressed = pressed && !wasPressed;
        wasPressed = pressed;

        if (left) {
            // Para ir a 0 (horizontal) desde -30, necesitamos velocidad positiva
            joint.setMotorSpeed(pressed ? 25f : -20f);
        } else {
            // Para ir a 0 (horizontal) desde 30, necesitamos velocidad negativa
            joint.setMotorSpeed(pressed ? -25f : 20f);
        }

        return justPressed;
    }

    public Body getBody() {
        return body;
    }
}
