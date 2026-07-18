package com.mygdx.game;

import com.badlogic.gdx.utils.TimeUtils;
import com.mygdx.game.managers.MemoryManager;

import java.util.ArrayList;

public class GameSession {

    public GameState state;
    int destructedTrashNumber;
    private int score;

    long sessionStartTime;
    long nextTrashSpawnTime;

    private Difficulty difficulty;

    public GameSession(Difficulty difficulty) {
        this.difficulty = difficulty;
        this.state = GameState.PLAYING;
        this.sessionStartTime = TimeUtils.millis();
        this.destructedTrashNumber = 0;
        this.score = 0;
    }

    public void startGame() {
        sessionStartTime = TimeUtils.millis();
        nextTrashSpawnTime = sessionStartTime + difficulty.getSpawnPeriod(); // начальный период
        state = GameState.PLAYING;
        destructedTrashNumber = 0;
        score = 0;
    }

    public void pauseGame() {
        state = GameState.PAUSED;
    }

    public void resumeGame() {
        state = GameState.PLAYING;
    }

    public void destructionRegistration() {
        destructedTrashNumber += 1;
    }

    public void updateScore() {
        score = (int) (TimeUtils.millis() - sessionStartTime) / 100 + destructedTrashNumber * 100;
    }

    public int getScore() {
        return score;
    }

    public void endGame() {
        updateScore();
        state = GameState.ENDED;
        ArrayList<Integer> recordsTable = MemoryManager.loadRecordsTable();
        if (recordsTable == null) {
            recordsTable = new ArrayList<>();
        }

        int foundIdx = 0;
        for (; foundIdx < recordsTable.size(); foundIdx++) {
            if (recordsTable.get(foundIdx) < getScore()) break;
        }
        recordsTable.add(foundIdx, getScore());
        MemoryManager.saveTableOfRecords(recordsTable);
    }

    public boolean shouldSpawnTrash() {
        if (nextTrashSpawnTime <= TimeUtils.millis()) {
            long period = (long) (difficulty.getSpawnPeriod() * getTrashPeriodCoolDown());
            nextTrashSpawnTime = TimeUtils.millis() + period;
            return true;
        }
        return false;
    }

    private float getTrashPeriodCoolDown() {
        return (float) Math.exp(-0.001 * (TimeUtils.millis() - sessionStartTime) / 1000);
    }
}