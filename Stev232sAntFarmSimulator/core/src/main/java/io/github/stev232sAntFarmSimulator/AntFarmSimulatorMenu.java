package io.github.stev232sAntFarmSimulator;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener.ChangeEvent;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

/**
 * {@link com.badlogic.gdx.ApplicationListener} implementation shared by all
 * platforms.
 */
public class AntFarmSimulatorMenu implements Screen {

    final AntFarmSimulator game;

    public ScreenViewport viewport;

    private Stage stage;
    static final int WORLD_WIDTH = 100 - 4;
    static final int WORLD_HEIGHT = 100 - 4;
    private float timeSeconds = 0f;
    private float period = 1f;

    private float w = Gdx.graphics.getWidth();
    private float h = Gdx.graphics.getHeight();
    private int x = 50;
    private int y = 96;
    private int movementX;
    private int movementY;
    private int direction;

    private OrthographicCamera cam = new OrthographicCamera(30, 30 * (h / w));
    private SpriteBatch batch;
    private boolean[][] path = new boolean[100][100];
    private Sprite mapSprite;
    private Sprite antSprite;
    private Sprite pathLight;
    private Sprite pathDark;
    private TextButton antFarm;
    private TextButton antsOnMission;
    private TextButton quitButton;

    public AntFarmSimulatorMenu(final AntFarmSimulator game) {
        this.game = game;
    }

    public void buildMenu() {
        stage = new Stage(new ScreenViewport());
        Skin skin = new Skin(Gdx.files.internal("uiskin.json"));
        Label nameLabel = new Label("Stev232's Ant Farm Simulator!", skin);
        antFarm = new TextButton("Ant Farm Simulator", skin);
        antsOnMission = new TextButton("Ant On A Mission", skin);
        quitButton = new TextButton("EXIT!", skin);

        nameLabel.setFontScale(3);
        Table table = new Table();
        table.add(nameLabel).colspan(2).pad(40);
        table.row().pad(5);
        table.add(antFarm).size(195,25);
        table.row().pad(5);
        table.add(antsOnMission).size(195,25);
        table.row().pad(5);
        table.add(quitButton).size(195,25);

        antFarm.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.setScreen(new AntFarmSimulatorBasic(game));
            }
        });

        antsOnMission.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.setScreen(new AntsOnAMission(game));
            }
        });

        quitButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                Gdx.app.exit();
            }
        });

        mapSprite = new Sprite(new Texture(Gdx.files.internal("Background.png")));
        antSprite = new Sprite(new Texture(Gdx.files.internal("AntSprite.png")));
        pathDark = new Sprite(new Texture(Gdx.files.internal("DarkBrownPixel.png")));
        pathLight = new Sprite(new Texture(Gdx.files.internal("BrownPixel.png")));

        mapSprite.setPosition(2, 2);
        mapSprite.setSize(WORLD_WIDTH, WORLD_HEIGHT);

        // Constructs a new OrthographicCamera, using the given viewport width and height
        // Height is multiplied by aspect ratio.
        cam.position.set(50, 75, 0);
        cam.zoom += 2;
        cam.update();

        antSprite.setPosition(x, y);
        path[x][y] = true;
        antSprite.setSize(1f, 1f);
        pathDark.setSize(1f, 1f);

        table.setFillParent(true);
        table.top();

        stage.addActor(table);

        Gdx.input.setInputProcessor(stage);

        batch = new SpriteBatch();
    }

    @Override
    public void show() {
        buildMenu();
    }

    @Override
    public void render(float delta) {
        cam.update();
        batch.setProjectionMatrix(cam.combined);

        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        batch.begin();
        mapSprite.draw(batch);
        timeSeconds += Gdx.graphics.getRawDeltaTime();
        if (timeSeconds > period) {
            timeSeconds -= period;
            handleMovement();
        }
        for (int x = 0; x < 99; x++) {
            for (int y = 0; y < 99; y++) {
                if (path[x][y]) {
                    batch.draw(pathDark, x, y);
                }
            }
        }
        antSprite.setOriginCenter();
        antSprite.setPosition(x, y);
        antSprite.draw(batch);
        batch.end();
        stage.act();
        stage.draw();
    }

    private void handleMovement() {
        direction = MathUtils.random.nextInt(2);
        if (direction == 0) {
            movementX = MathUtils.random.nextInt(2);
            if (movementX == 0) {
                if (x != 97) {
                    x++;
                }
            } else {
                if (x != 2) {
                    x--;
                }
            }
        } else {
            movementY = MathUtils.random.nextInt(2);
            if (movementY == 0) {
                if (y != 97) {
                    y++;
                }
            } else {
                if (y != 2) {
                    y--;
                }
            }
        }
        path[x][y] = true;
        if (direction == 0) {
            if (movementX == 0) {
                antSprite.setRotation(270f);
            } else {
                antSprite.setRotation(90f);
            }
        } else {
            if (movementY == 0) {
                antSprite.setRotation(0f);
            } else {
                antSprite.setRotation(180f);
            }
        }
    }

    @Override
    public void resize(int width, int height) {
        cam.viewportWidth = 30f;
        cam.viewportHeight = 30f * height / width;
        cam.update();
    }

    @Override
    public void hide() {

    }

    @Override
    public void resume() {
    }

    @Override
    public void dispose() {
        mapSprite.getTexture().dispose();
        batch.dispose();
    }

    @Override
    public void pause() {
    }
}
