package com.mygdx.game;

public enum Difficulty {
    EASY(5, 2500, 30),
    MEDIUM(3, 2000, 50),
    HARD(1, 1500, 80);

    private final int lives;
    private final int spawnPeriod;
    private final float trashSpeed;

    Difficulty(int lives, int spawnPeriod, float trashSpeed) {
        this.lives = lives;
        this.spawnPeriod = spawnPeriod;
        this.trashSpeed = trashSpeed;
    }

    public int getLives() {
        return lives;
    }

    public int getSpawnPeriod() {
        return spawnPeriod;
    }

    public float getTrashSpeed() {
        return trashSpeed;
    }
}