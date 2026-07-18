package com.mygdx.game.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.ScreenUtils;
import com.mygdx.game.ButtonView;
import com.mygdx.game.Difficulty;
import com.mygdx.game.GameResources;
import com.mygdx.game.ImageView;
import com.mygdx.game.MovingBackgroundView;
import com.mygdx.game.MyGdxGame;
import com.mygdx.game.TextView;
import com.mygdx.game.managers.MemoryManager;

import java.util.ArrayList;

public class SettingsScreen extends ScreenAdapter {

    MyGdxGame myGdxGame;
    MovingBackgroundView backgroundView;
    TextView titleTextView;
    ImageView blackoutImageView;
    ButtonView returnButton;
    TextView musicSettingView;
    TextView soundSettingView;
    TextView clearSettingView;


    private TextView easySettingView;
    private TextView mediumSettingView;
    private TextView hardSettingView;

    public SettingsScreen(MyGdxGame myGdxGame) {
        this.myGdxGame = myGdxGame;

        backgroundView = new MovingBackgroundView(GameResources.BACKGROUND_IMG_PATH);
        titleTextView = new TextView(myGdxGame.largeWhiteFont, 256, 956, "Settings");
        blackoutImageView = new ImageView(85, 365, GameResources.BLACKOUT_MIDDLE_IMG_PATH);
        musicSettingView = new TextView(myGdxGame.commonWhiteFont, 173, 717, "music: " + "ON");
        soundSettingView = new TextView(myGdxGame.commonWhiteFont, 173, 658, "sound: " + "ON");
        clearSettingView = new TextView(myGdxGame.commonWhiteFont, 173, 599, "clear records");


        returnButton = new ButtonView(
                280, 300,
                160, 70,
                myGdxGame.commonBlackFont,
                GameResources.BUTTON_SHORT_BG_IMG_PATH,
                "return"
        );


        easySettingView = new TextView(myGdxGame.commonWhiteFont, 173, 540, "Easy");
        mediumSettingView = new TextView(myGdxGame.commonWhiteFont, 173, 480, "Medium");
        hardSettingView = new TextView(myGdxGame.commonWhiteFont, 173, 420, "Hard");


        updateDifficultyTexts();
    }

    @Override
    public void show() {

        updateDifficultyTexts();
        updateAudioTexts();
    }

    private void updateDifficultyTexts() {
        Difficulty current = MemoryManager.loadDifficulty();
        easySettingView.setText(current == Difficulty.EASY ? "> Easy <" : "Easy");
        mediumSettingView.setText(current == Difficulty.MEDIUM ? "> Medium <" : "Medium");
        hardSettingView.setText(current == Difficulty.HARD ? "> Hard <" : "Hard");
    }

    private void updateAudioTexts() {
        musicSettingView.setText("music: " + translateStateToText(MemoryManager.loadIsMusicOn()));
        soundSettingView.setText("sound: " + translateStateToText(MemoryManager.loadIsSoundOn()));
    }

    @Override
    public void render(float delta) {
        myGdxGame.camera.update();
        myGdxGame.batch.setProjectionMatrix(myGdxGame.camera.combined);
        ScreenUtils.clear(Color.CLEAR);

        myGdxGame.batch.begin();

        backgroundView.draw(myGdxGame.batch);
        titleTextView.draw(myGdxGame.batch);
        blackoutImageView.draw(myGdxGame.batch);
        returnButton.draw(myGdxGame.batch);
        musicSettingView.draw(myGdxGame.batch);
        soundSettingView.draw(myGdxGame.batch);
        clearSettingView.draw(myGdxGame.batch);
        easySettingView.draw(myGdxGame.batch);
        mediumSettingView.draw(myGdxGame.batch);
        hardSettingView.draw(myGdxGame.batch);

        myGdxGame.batch.end();

        handleInput();
    }

    private void handleInput() {
        if (Gdx.input.justTouched()) {
            myGdxGame.touch = myGdxGame.camera.unproject(new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0));

            if (returnButton.isHit(myGdxGame.touch.x, myGdxGame.touch.y)) {
                myGdxGame.setScreen(myGdxGame.menuScreen);
            }

            if (clearSettingView.isHit(myGdxGame.touch.x, myGdxGame.touch.y)) {
                clearSettingView.setText("clear records (cleared)");
                MemoryManager.saveTableOfRecords(new ArrayList<Integer>());
            }

            if (musicSettingView.isHit(myGdxGame.touch.x, myGdxGame.touch.y)) {
                MemoryManager.saveMusicSettings(!MemoryManager.loadIsMusicOn());
                musicSettingView.setText("music: " + translateStateToText(MemoryManager.loadIsMusicOn()));
                myGdxGame.audioManager.updateMusicFlag();
            }

            if (soundSettingView.isHit(myGdxGame.touch.x, myGdxGame.touch.y)) {
                MemoryManager.saveSoundSettings(!MemoryManager.loadIsSoundOn());
                soundSettingView.setText("sound: " + translateStateToText(MemoryManager.loadIsSoundOn()));
                myGdxGame.audioManager.updateSoundFlag();
            }


            if (easySettingView.isHit(myGdxGame.touch.x, myGdxGame.touch.y)) {
                MemoryManager.saveDifficulty(Difficulty.EASY);
                updateDifficultyTexts();
            }
            if (mediumSettingView.isHit(myGdxGame.touch.x, myGdxGame.touch.y)) {
                MemoryManager.saveDifficulty(Difficulty.MEDIUM);
                updateDifficultyTexts();
            }
            if (hardSettingView.isHit(myGdxGame.touch.x, myGdxGame.touch.y)) {
                MemoryManager.saveDifficulty(Difficulty.HARD);
                updateDifficultyTexts();
            }
        }
    }

    private String translateStateToText(boolean state) {
        return state ? "ON" : "OFF";
    }

    @Override
    public void dispose() {

    }
}