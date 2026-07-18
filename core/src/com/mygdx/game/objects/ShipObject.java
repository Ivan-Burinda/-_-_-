package com.mygdx.game.objects;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.physics.box2d.World;
import com.badlogic.gdx.utils.TimeUtils;
import com.mygdx.game.GameSettings;

public class ShipObject extends GameObject {

    private static final float MAX_SPEED = 12f;
    private static final float ACCELERATION = 6f;

    private long lastShotTime;
    int livesLeft;

    public ShipObject(int x, int y, int width, int height, String texturePath, World world, int lives) {
        super(texturePath, x, y, width, height, GameSettings.SHIP_BIT, world);
        body.setLinearDamping(10);
        lastShotTime = 0;
        livesLeft = lives;
    }

    public int getLivesLeft() {
        return livesLeft;
    }

    public boolean needToShoot() {
        if (TimeUtils.millis() - lastShotTime >= GameSettings.SHOOTING_COOL_DOWN) {
            lastShotTime = TimeUtils.millis();
            return true;
        }
        return false;
    }

    public void move(Vector3 touchPos) {
        float fx = (touchPos.x - getX()) * GameSettings.SHIP_FORCE_RATIO;
        float fy = (touchPos.y - getY()) * GameSettings.SHIP_FORCE_RATIO;
        body.applyForceToCenter(new Vector2(fx, fy), true);
    }

    @Override
    public void hit() {
        livesLeft -= 1;
    }

    public boolean isAlive() {
        return livesLeft > 0;
    }
}