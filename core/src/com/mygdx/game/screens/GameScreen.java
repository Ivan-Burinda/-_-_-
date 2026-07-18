package com.mygdx.game.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.ScreenUtils;
import com.mygdx.game.ButtonView;
import com.mygdx.game.ContactManager;
import com.mygdx.game.Difficulty;
import com.mygdx.game.GameSession;
import com.mygdx.game.GameState;
import com.mygdx.game.LiveView;
import com.mygdx.game.MovingBackgroundView;
import com.mygdx.game.MyGdxGame;
import com.mygdx.game.GameSettings;
import com.mygdx.game.GameResources;
import com.mygdx.game.ImageView;
import com.mygdx.game.TextView;
import com.mygdx.game.RecordsListView;
import com.mygdx.game.managers.MemoryManager;
import com.mygdx.game.objects.ShipObject;
import com.mygdx.game.objects.TrashObject;
import com.mygdx.game.objects.BulletObject;
import java.util.ArrayList;

public class GameScreen extends ScreenAdapter {

    MyGdxGame game;
    SpriteBatch batch;
    ShipObject shipObject;
    OrthographicCamera camera;
    LiveView liveView;
    TextView scoreTextView;

    private GameSession gameSession;
    private ArrayList<TrashObject> trashArray;
    private ArrayList<BulletObject> bulletArray;
    private ContactManager contactManager;
    private MovingBackgroundView backgroundView;
    private ImageView topBlackoutView;
    private ButtonView pauseButton;


    private ImageView fullBlackoutView;
    private TextView pauseTextView;
    private ButtonView homeButton;
    private ButtonView continueButton;


    private TextView recordsTextView;
    private RecordsListView recordsListView;
    private ButtonView homeButton2;

    private Difficulty difficulty;

    public GameScreen(MyGdxGame game) {
        this.game = game;

        this.gameSession = new GameSession(Difficulty.MEDIUM);
        this.trashArray = new ArrayList<>();
        this.bulletArray = new ArrayList<>();
        this.contactManager = new ContactManager(game.world);
        this.backgroundView = new MovingBackgroundView(GameResources.BACKGROUND_IMG_PATH);
        this.topBlackoutView = new ImageView(0, 1180, GameResources.BLACKOUT_TOP_IMG_PATH);
        this.liveView = new LiveView(305, 1215);
        this.scoreTextView = new TextView(game.commonWhiteFont, 50, 1215);
        this.pauseButton = new ButtonView(605, 1200, 46, 54, GameResources.PAUSE_IMG_PATH);


        this.fullBlackoutView = new ImageView(0, 0, GameResources.FULL_BLACKOUT_IMG_PATH);
        this.pauseTextView = new TextView(game.commonWhiteFont, 280, 700, "Pause");
        this.homeButton = new ButtonView(200, 550, 100, 50, game.commonWhiteFont, GameResources.HOME_BUTTON_PATH, "Home");
        this.continueButton = new ButtonView(350, 550, 150, 50, game.commonWhiteFont, GameResources.CONTINUE_BUTTON_PATH, "Continue");


        this.recordsListView = new RecordsListView(game.commonWhiteFont, 690);
        this.recordsTextView = new TextView(game.largeWhiteFont, 206, 842, "Last records");
        this.homeButton2 = new ButtonView(
                280, 365,
                160, 70,
                game.commonBlackFont,
                GameResources.BUTTON_SHORT_BG_IMG_PATH,
                "Home"
        );
    }

    @Override
    public void show() {
        difficulty = MemoryManager.loadDifficulty();


        for (TrashObject trash : trashArray) {
            game.world.destroyBody(trash.body);
        }
        trashArray.clear();

        for (BulletObject bullet : bulletArray) {
            game.world.destroyBody(bullet.body);
        }
        bulletArray.clear();

        if (shipObject != null) {
            game.world.destroyBody(shipObject.body);
        }


        gameSession = new GameSession(difficulty);
        gameSession.startGame();


        shipObject = new ShipObject(
                GameSettings.SCREEN_WIDTH / 2, 150,
                GameSettings.SHIP_WIDTH, GameSettings.SHIP_HEIGHT,
                GameResources.SHIP_IMG_PATH,
                game.world,
                difficulty.getLives()
        );

        batch = new SpriteBatch();
        camera = new OrthographicCamera();
        camera.setToOrtho(false, GameSettings.SCREEN_WIDTH, GameSettings.SCREEN_HEIGHT);


        liveView.setLeftLives(shipObject.getLivesLeft());
    }

    @Override
    public void render(float delta) {
        handleInput();

        if (gameSession.state == GameState.PLAYING) {
            updatePhysics();

            if (gameSession.shouldSpawnTrash()) {
                TrashObject trashObject = new TrashObject(
                        GameSettings.TRASH_WIDTH, GameSettings.TRASH_HEIGHT,
                        GameResources.TRASH_IMG_PATH,
                        game.world,
                        difficulty.getTrashSpeed()
                );
                trashArray.add(trashObject);
            }

            if (shipObject.needToShoot()) {
                BulletObject laserBullet = new BulletObject(
                        shipObject.getX(), shipObject.getY() + shipObject.height / 2,
                        GameSettings.BULLET_WIDTH, GameSettings.BULLET_HEIGHT,
                        GameResources.BULLET_IMG_PATH,
                        game.world
                );
                bulletArray.add(laserBullet);
                if (game.audioManager.isSoundOn) game.audioManager.shootSound.play();
            }

            if (!shipObject.isAlive()) {
                gameSession.endGame();
                recordsListView.setRecords(MemoryManager.loadRecordsTable());
            }

            updateTrash();
            updateBullets();
            backgroundView.move();

            gameSession.updateScore();
            scoreTextView.setText("Score: " + gameSession.getScore());

            liveView.setLeftLives(shipObject.getLivesLeft());

            game.world.step(GameSettings.STEP_TIME, GameSettings.VELOCITY_ITERATIONS, GameSettings.POSITION_ITERATIONS);
        }

        draw();
    }

    private void updateBullets() {
        for (int i = 0; i < bulletArray.size(); i++) {
            if (bulletArray.get(i).hasToBeDestroyed()) {
                game.world.destroyBody(bulletArray.get(i).body);
                bulletArray.remove(i--);
            }
        }
    }

    private void updateTrash() {
        for (int i = 0; i < trashArray.size(); i++) {
            boolean hasToBeDestroyed = !trashArray.get(i).isAlive() || !trashArray.get(i).isInFrame();

            if (!trashArray.get(i).isAlive()) {
                gameSession.destructionRegistration();
                if (game.audioManager.isSoundOn) game.audioManager.explosionSound.play(0.2f);
            }

            if (hasToBeDestroyed) {
                game.world.destroyBody(trashArray.get(i).body);
                trashArray.remove(i--);
            }
        }
    }

    private void updatePhysics() {
        game.world.step(GameSettings.STEP_TIME, GameSettings.VELOCITY_ITERATIONS, GameSettings.POSITION_ITERATIONS);
    }

    private void handleInput() {
        if (Gdx.input.isTouched()) {
            game.touch = camera.unproject(new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0));

            switch (gameSession.state) {
                case PLAYING:
                    if (pauseButton.isHit(game.touch.x, game.touch.y)) {
                        gameSession.pauseGame();
                    }
                    shipObject.move(game.touch);
                    break;

                case PAUSED:
                    if (continueButton.isHit(game.touch.x, game.touch.y)) {
                        gameSession.resumeGame();
                    }
                    if (homeButton.isHit(game.touch.x, game.touch.y)) {
                        restartGame();
                        game.setScreen(game.menuScreen);
                    }
                    break;

                case ENDED:
                    if (homeButton2.isHit(game.touch.x, game.touch.y)) {
                        game.setScreen(game.menuScreen);
                    }
                    break;
            }
        }
    }

    private void restartGame() {
        for (int i = 0; i < trashArray.size(); i++) {
            game.world.destroyBody(trashArray.get(i).body);
            trashArray.remove(i--);
        }

        if (shipObject != null) {
            game.world.destroyBody(shipObject.body);
        }


        shipObject = new ShipObject(
                GameSettings.SCREEN_WIDTH / 2, 150,
                GameSettings.SHIP_WIDTH, GameSettings.SHIP_HEIGHT,
                GameResources.SHIP_IMG_PATH,
                game.world,
                difficulty.getLives()
        );

        bulletArray.clear();
        gameSession.startGame();
    }

    private void draw() {
        camera.update();
        batch.setProjectionMatrix(camera.combined);
        ScreenUtils.clear(Color.CLEAR);

        batch.begin();

        backgroundView.draw(batch);
        shipObject.draw(batch);

        for (TrashObject trash : trashArray) {
            trash.draw(batch);
        }

        for (BulletObject bullet : bulletArray) {
            bullet.draw(batch);
        }

        topBlackoutView.draw(batch);
        scoreTextView.draw(batch);
        liveView.draw(batch);
        pauseButton.draw(batch);

        if (gameSession.state == GameState.PAUSED) {
            fullBlackoutView.draw(batch);
            pauseTextView.draw(batch);
            homeButton.draw(batch);
            continueButton.draw(batch);
        } else if (gameSession.state == GameState.ENDED) {
            fullBlackoutView.draw(batch);
            recordsTextView.draw(batch);
            recordsListView.draw(batch);
            homeButton2.draw(batch);
        }

        batch.end();
    }

    @Override
    public void dispose() {
        batch.dispose();
        shipObject.dispose();

        for (TrashObject trash : trashArray) {
            trash.dispose();
        }
        trashArray.clear();

        for (BulletObject bullet : bulletArray) {
            bullet.dispose();
        }
        bulletArray.clear();
    }
}